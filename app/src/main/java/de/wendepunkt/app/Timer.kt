package de.wendepunkt.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import org.json.JSONArray
import org.json.JSONObject

/**
 * Laufender Timer. Der aktuelle Abschnitt ergibt sich aus [index] und [phaseEnd]; so zeigen alle
 * synchronisierten Handys denselben Stand, ohne dass jeder Wechsel übertragen werden muss.
 */
data class TimerState(
    val title: String,
    val phases: List<Phase>,
    val index: Int,
    val phaseEnd: Long,
    val paused: Boolean = false,
    val remaining: Long = 0L,
    val active: Boolean = true,
    val waiting: Boolean = false,   // Abschnitt ist zu Ende, nächster wartet auf „Start“ (nach dem Wenden)
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Rechnet abgelaufene Abschnitte weiter. Nach einem Garabschnitt hält der Timer an und wartet auf „Start“,
     * denn die App kann nicht wissen, wann gewendet ist. Nur das Ruhen beginnt von selbst.
     */
    fun normalized(now: Long): TimerState {
        if (!active || paused) return this
        if (now < phaseEnd || index >= phases.size - 1) return this
        val next = phases[index + 1]
        return if (next.rest) copy(index = index + 1, phaseEnd = phaseEnd + next.sec * 1000L).normalized(now)
        else copy(index = index + 1, paused = true, waiting = true, remaining = next.sec * 1000L)
    }

    fun finished(now: Long) = active && !paused && index == phases.size - 1 && now >= phaseEnd
    fun leftMs(now: Long) = if (paused) remaining else (phaseEnd - now).coerceAtLeast(0)

    fun toJson(): JSONObject = JSONObject().put("title", title).put("index", index).put("phaseEnd", phaseEnd)
        .put("paused", paused).put("remaining", remaining).put("active", active).put("waiting", waiting).put("updatedAt", updatedAt)
        .put("phases", JSONArray().apply { phases.forEach { put(JSONObject().put("l", it.label).put("s", it.sub).put("sec", it.sec).put("rest", it.rest).put("a", it.alarm)) } })

    companion object {
        fun fromJson(o: JSONObject): TimerState? = runCatching {
            val pa = o.getJSONArray("phases")
            val ph = (0 until pa.length()).map { val p = pa.getJSONObject(it); Phase(p.optString("l"), p.optString("s"), p.optInt("sec"), p.optBoolean("rest"), p.optString("a")) }
            TimerState(o.optString("title"), ph, o.optInt("index"), o.optLong("phaseEnd"), o.optBoolean("paused"), o.optLong("remaining"), o.optBoolean("active"), o.optBoolean("waiting"), o.optLong("updatedAt"))
        }.getOrNull()
    }
}

object Alarms {
    const val CHANNEL = "garen"
    private const val MAX = 40

    fun channel(c: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CHANNEL, "Garzeit-Timer", NotificationManager.IMPORTANCE_HIGH)
            ch.description = "Meldet, wann du wenden musst und wann es fertig ist"
            ch.enableVibration(true)
            ch.vibrationPattern = longArrayOf(0, 400, 200, 400, 200, 600)
            c.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun intent(c: Context, i: Int, title: String = "", text: String = ""): PendingIntent {
        val it = Intent(c, AlarmReceiver::class.java).setAction("wp.alarm.$i").putExtra("title", title).putExtra("text", text).putExtra("id", i)
        return PendingIntent.getBroadcast(c, i, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun cancel(c: Context) {
        val am = c.getSystemService(AlarmManager::class.java)
        for (i in 0 until MAX) am.cancel(intent(c, i))
    }

    /** Plant für jeden noch kommenden Abschnittswechsel eine Benachrichtigung. */
    fun schedule(c: Context, t: TimerState?) {
        cancel(c)
        if (t == null || !t.active || t.paused) return
        val am = c.getSystemService(AlarmManager::class.java)
        val now = System.currentTimeMillis()
        var at = t.phaseEnd
        var n = 0
        for (i in t.index until t.phases.size) {
            if (i > t.index) at += t.phases[i].sec * 1000L
            if (at <= now) continue
            val next = t.phases.getOrNull(i + 1)
            val title = t.phases[i].alarm.ifBlank { if (next == null) "Fertig!" else "Weiter!" }
            val text = next?.let { "${it.label} · ${fmt(it.sec)}" } ?: t.title
            val pi = intent(c, n++, title, text)
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } catch (_: SecurityException) {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
            if (n >= MAX) break
            // Nach einem Garabschnitt wartet der Timer auf „Start“; nur das Ruhen schließt sich direkt an.
            if (next == null || !next.rest) break
        }
    }

    private var tone: ToneGenerator? = null

    /** Ton und Vibration, solange die App im Vordergrund ist. */
    fun ring(c: Context, final: Boolean) {
        runCatching {
            if (tone == null) tone = ToneGenerator(AudioManager.STREAM_ALARM, 90)
            tone?.startTone(if (final) ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD else ToneGenerator.TONE_PROP_BEEP2, if (final) 1600 else 900)
        }
        runCatching {
            val v = c.getSystemService(Vibrator::class.java)
            val p = if (final) longArrayOf(0, 500, 200, 500, 200, 800) else longArrayOf(0, 400, 150, 400)
            v?.vibrate(VibrationEffect.createWaveform(p, -1))
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        Alarms.channel(c)
        val open = Intent(c, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        val pi = PendingIntent.getActivity(c, 100, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(c, Alarms.CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_wendepunkt)
            .setContentTitle(i.getStringExtra("title"))
            .setContentText(i.getStringExtra("text"))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setCategory(Notification.CATEGORY_ALARM)
            .build()
        runCatching { c.getSystemService(NotificationManager::class.java).notify(200 + i.getIntExtra("id", 0), n) }
    }
}
