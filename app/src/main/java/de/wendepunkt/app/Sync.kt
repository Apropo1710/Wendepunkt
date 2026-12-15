package de.wendepunkt.app

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject

/**
 * Abgleich zwischen Handys über ioBroker (WebSocket-Adapter ws.0, wie bei HomePilot und KlimaPilot).
 * Lebensmittel/Zeiten und der laufende Timer liegen als JSON in je einem Datenpunkt.
 * Bei Konflikten gewinnt der neuere Stand (updatedAt).
 */
object Sync {
    const val ROOT = "0_userdata.0.Wendepunkt"
    const val CATALOG_ID = "$ROOT.catalog"
    const val TIMER_ID = "$ROOT.timer"
    const val DEFAULT_URL = "ws://192.168.178.54:8084"

    var status by mutableStateOf("Aus")
        private set
    var connected by mutableStateOf(false)
        private set

    private val main = Handler(Looper.getMainLooper())
    private var socket: IoBrokerSocket? = null
    private var onCatalog: (Catalog) -> Unit = {}
    private var onTimer: (TimerState?) -> Unit = {}
    private var localCatalog: () -> Catalog = { Defaults.catalog() }
    private var localTimer: () -> TimerState? = { null }

    fun enabled(c: Context) = Store.getBool(c, "sync_on", false)
    fun url(c: Context) = Store.getString(c, "iobroker_url", DEFAULT_URL)

    /** Macht aus `192.168.178.54`, `host:8084` oder `ws://host:8084` eine ws-URL. */
    fun normalize(input: String): String {
        var v = input.trim()
        if (v.isEmpty()) return ""
        if (v.startsWith("http://")) v = "ws://" + v.removePrefix("http://")
        if (v.startsWith("https://")) v = "wss://" + v.removePrefix("https://")
        if (!v.startsWith("ws://") && !v.startsWith("wss://")) v = "ws://$v"
        val hostPart = v.substringAfter("://").substringBefore("/")
        if (!hostPart.contains(":")) v = v.replaceFirst(hostPart, "$hostPart:8084")
        return v.trimEnd('/')
    }

    fun start(
        c: Context,
        catalog: () -> Catalog,
        timer: () -> TimerState?,
        applyCatalog: (Catalog) -> Unit,
        applyTimer: (TimerState?) -> Unit
    ) {
        stop()
        localCatalog = catalog; localTimer = timer; onCatalog = applyCatalog; onTimer = applyTimer
        if (!enabled(c)) { status = "Aus"; return }
        val url = url(c)
        if (!url.startsWith("ws://") && !url.startsWith("wss://")) { status = "Keine ioBroker-Adresse hinterlegt"; return }
        status = "Verbinde mit $url …"
        val s = IoBrokerSocket(url, username = Store.getString(c, "iobroker_user"), password = Store.getString(c, "iobroker_pass"))
        socket = s
        s.on("connect") { main.post { onConnected() } }
        s.on("disconnect") { main.post { connected = false; status = "Verbindung getrennt, versuche erneut …" } }
        s.on("connect_error") { a -> main.post { connected = false; status = "Keine Verbindung: " + (a.firstOrNull()?.toString() ?: "unbekannt") } }
        s.on("stateChange") { a ->
            val id = a.getOrNull(0) as? String ?: return@on
            val st = a.getOrNull(1) as? JSONObject ?: return@on
            val json = parse(st.opt("val")) ?: return@on
            main.post { incoming(id, json) }
        }
        s.connect()
    }

    fun stop() {
        socket?.disconnect(); socket = null; connected = false
    }

    private fun parse(raw: Any?): JSONObject? = when (raw) {
        is JSONObject -> raw
        is String -> runCatching { JSONObject(raw) }.getOrNull()
        else -> null
    }

    private fun incoming(id: String, json: JSONObject) {
        when (id) {
            CATALOG_ID -> {
                val remote = runCatching { CatalogJson.fromJson(json) }.getOrNull() ?: return
                if (remote.cats.isNotEmpty() && remote.updatedAt > localCatalog().updatedAt) onCatalog(remote)
            }
            TIMER_ID -> {
                val remote = TimerState.fromJson(json) ?: return
                val local = localTimer()
                if (local == null || remote.updatedAt > local.updatedAt) onTimer(if (remote.active) remote else null)
            }
        }
    }

    private fun onConnected() {
        connected = true
        status = "Verbunden, gleiche ab …"
        ensure(CATALOG_ID, "Wendepunkt: Lebensmittel und Zeiten") { remote ->
            val local = localCatalog()
            val r = remote?.let { runCatching { CatalogJson.fromJson(it) }.getOrNull() }
            when {
                r == null || r.cats.isEmpty() -> pushCatalog(local)
                r.updatedAt > local.updatedAt -> onCatalog(r)
                r.updatedAt < local.updatedAt -> pushCatalog(local)
            }
            ensure(TIMER_ID, "Wendepunkt: laufender Timer") { rt ->
                val remoteTimer = rt?.let { TimerState.fromJson(it) }
                val lt = localTimer()
                if (remoteTimer != null && (lt == null || remoteTimer.updatedAt > lt.updatedAt)) onTimer(if (remoteTimer.active) remoteTimer else null)
                else if (lt != null) pushTimer(lt)
                socket?.emit("subscribe", CATALOG_ID)
                socket?.emit("subscribe", TIMER_ID)
                status = "Verbunden und synchron"
            }
        }
    }

    /** Liest den Datenpunkt; legt ihn an, falls es ihn noch nicht gibt. */
    private fun ensure(id: String, name: String, done: (JSONObject?) -> Unit) {
        val s = socket ?: return
        s.emit("getObject", id, IoBrokerAck { a ->
            val obj = a.getOrNull(1) as? JSONObject
            if (obj != null) {
                s.emit("getState", id, IoBrokerAck { b ->
                    val st = b.getOrNull(1) as? JSONObject
                    main.post { done(parse(st?.opt("val"))) }
                })
            } else {
                val def = JSONObject().put("type", "state")
                    .put("common", JSONObject().put("name", name).put("type", "string").put("role", "json").put("read", true).put("write", true))
                    .put("native", JSONObject())
                s.emit("setObject", id, def, IoBrokerAck { b ->
                    val err = b.firstOrNull()
                    main.post {
                        if (err != null && err != JSONObject.NULL) status = "Datenpunkt $id konnte nicht angelegt werden: $err"
                        done(null)
                    }
                })
            }
        })
    }

    private fun write(id: String, json: JSONObject) {
        val s = socket ?: return
        if (!s.connected()) return
        s.emit("setState", id, JSONObject().put("val", json.toString()).put("ack", true), IoBrokerAck { a ->
            val err = a.firstOrNull()
            if (err != null && err != JSONObject.NULL) main.post { status = "Schreiben fehlgeschlagen: $err" }
        })
    }

    fun pushCatalog(c: Catalog) = write(CATALOG_ID, CatalogJson.toJson(c))
    fun pushTimer(t: TimerState) = write(TIMER_ID, t.toJson())
}
