package de.wendepunkt.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import org.json.JSONObject

/** Zentraler App-Zustand (Compose-States). */
class AppState(private val c: Context) {
    val ctx: Context get() = c
    var catalog by mutableStateOf(Store.loadCatalog(c))
        private set
    var foodId by mutableStateOf(Store.getString(c, "sel_food", "steak"))
    var catId by mutableStateOf(Store.getString(c, "sel_cat", "rind"))
    var thick by mutableIntStateOf(Store.getFloat(c, "sel_thick", 25f).toInt())
    var method by mutableStateOf(Method.of(Store.getString(c, "sel_method", "pan")) ?: Method.PAN)
    var done by mutableIntStateOf(Store.getFloat(c, "sel_done", 1f).toInt())
    var plan by mutableStateOf(FlipPlan.AUTO)
    var tempOverride by mutableIntStateOf(0)
    var timer by mutableStateOf(loadTimer())
        private set
    var screen by mutableStateOf("home")

    /** Kalibrierung: Pixel pro mm (0 = aus Displaydaten) und Abstand Displayunterkante–Gehäuseunterkante. */
    var ppmOverride by mutableStateOf(Store.getFloat(c, "cal_ppm", 0f))
    var offsetMm by mutableStateOf(Store.getFloat(c, "cal_off", 3f))

    init {
        if (catalog.foods.none { it.id == foodId }) { foodId = catalog.foods.first().id }
        catId = food().cat
        if (method !in food().methods.keys) method = food().methods.keys.first()
    }

    fun ppm(): Float {
        if (ppmOverride > 0f) return ppmOverride
        val dm = c.resources.displayMetrics
        return (if (dm.ydpi > 50f) dm.ydpi else dm.densityDpi.toFloat()) / 25.4f
    }

    fun food(): Food = catalog.foods.firstOrNull { it.id == foodId } ?: catalog.foods.first()
    fun isFixed(): Boolean = food().methods[method]?.isFixed == true

    fun selectFood(f: Food) {
        foodId = f.id; catId = f.cat
        if (f.thick > 0) thick = f.thick
        done = f.defDone.coerceIn(0, f.done.size - 1)
        tempOverride = 0; plan = FlipPlan.AUTO
        if (method !in f.methods.keys) method = f.methods.keys.firstOrNull() ?: Method.PAN
        persist()
    }

    fun selectCat(id: String) {
        catId = id
        catalog.foodsIn(id).firstOrNull()?.let { if (food().cat != id) selectFood(it) }
    }

    fun persist() {
        Store.putString(c, "sel_food", foodId); Store.putString(c, "sel_cat", catId)
        Store.putFloat(c, "sel_thick", thick.toFloat()); Store.putString(c, "sel_method", method.key)
        Store.putFloat(c, "sel_done", done.toFloat())
    }

    fun effectiveFood(): Food {
        val f = food()
        if (tempOverride <= 0) return f
        val cfg = f.methods[method] ?: return f
        return f.copy(methods = f.methods + (method to cfg.copy(temp = tempOverride)))
    }

    fun result(): CookResult = Cook.calc(catalog, effectiveFood(), method, thick, done, plan)

    /* ---- Katalog ---- */
    fun updateCatalog(newCat: Catalog, push: Boolean = true) {
        val stamped = if (push) newCat.copy(updatedAt = System.currentTimeMillis()) else newCat
        catalog = stamped
        Store.saveCatalog(c, stamped)
        if (catalog.foods.none { it.id == foodId }) catalog.foods.firstOrNull()?.let { selectFood(it) }
        if (push) Sync.pushCatalog(stamped)
    }

    /* ---- Timer ---- */
    private fun loadTimer(): TimerState? {
        val raw = Store.getString(c, "timer", "")
        if (raw.isBlank()) return null
        return runCatching { TimerState.fromJson(JSONObject(raw)) }.getOrNull()?.takeIf { it.active }
    }

    fun setTimer(t: TimerState?, push: Boolean = true) {
        timer = t
        if (t == null) Store.remove(c, "timer") else Store.putString(c, "timer", t.toJson().toString())
        Alarms.schedule(c, t)
        if (push) {
            Sync.pushTimer(t ?: TimerState("", listOf(Phase("", "", 0)), 0, 0, active = false))
        }
    }

    fun startTimer() {
        val r = result()
        val now = System.currentTimeMillis()
        setTimer(TimerState(r.summary, r.phases, 0, now + r.phases[0].sec * 1000L, updatedAt = now))
        screen = "timer"
    }

    fun startSync() {
        Sync.start(c, { catalog }, { timer },
            applyCatalog = { updateCatalog(it, push = false) },
            applyTimer = { t -> setTimer(t, push = false); if (t != null && t.active) screen = "timer" })
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(0x00000000), navigationBarStyle = SystemBarStyle.dark(0x00000000))
        IoBrokerLogin.init(this)
        Alarms.channel(this)
        GithubUpdates.forgetOldSignIn(this)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        setContent { WendepunktTheme { AppRoot(this) } }
    }

    fun keepScreenOn(on: Boolean) {
        if (on) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    fun immersive(on: Boolean) {
        val ctl = WindowCompat.getInsetsController(window, window.decorView)
        if (on) {
            ctl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctl.hide(WindowInsetsCompat.Type.systemBars())
        } else ctl.show(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
fun AppRoot(activity: MainActivity) {
    val ctx = LocalContext.current
    val app = remember { AppState(ctx.applicationContext) }

    LaunchedEffect(Unit) { app.startSync(); if (app.timer != null) app.screen = "timer" }
    DisposableEffect(Unit) { onDispose { Sync.stop() } }

    val timerActive = app.timer != null
    LaunchedEffect(timerActive) { activity.keepScreenOn(timerActive) }
    val measuring = app.screen == "measure" || app.screen == "calib2"
    LaunchedEffect(measuring) { activity.immersive(measuring) }

    BackHandler(enabled = app.screen != "home") {
        app.screen = when {
            app.screen.startsWith("food:") -> "editor"
            app.screen == "editor" -> "settings"
            app.screen == "calib2" -> "settings"
            else -> "home"
        }
    }

    when {
        app.screen == "timer" && app.timer != null -> TimerScreen(app)
        app.screen == "measure" -> MeasureScreen(app, calibrate = false)
        app.screen == "calib" -> CalibrateScreen(app)
        app.screen == "calib2" -> MeasureScreen(app, calibrate = true)
        app.screen == "settings" -> SettingsScreen(app)
        app.screen == "editor" -> EditorScreen(app)
        app.screen.startsWith("food:") -> FoodEditorScreen(app, app.screen.removePrefix("food:"))
        else -> HomeScreen(app)
    }

    StartupUpdateCheck(BuildConfig.VERSION_NAME) { app.screen = "settings" }
}

@Composable
private fun StartupUpdateCheck(appVersion: String, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    var availableVersion by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (!StartupUpdateSetting.enabled(context)) return@LaunchedEffect
        try {
            val release = GithubUpdates.latestRelease(context)
            val installed = appVersion.split(".").map { it.toIntOrNull() ?: 0 }
            val latest = release.version.split(".").map { it.toIntOrNull() ?: 0 }
            var comparison = 0
            for (i in 0 until maxOf(installed.size, latest.size)) {
                val delta = latest.getOrElse(i) { 0 }.compareTo(installed.getOrElse(i) { 0 })
                if (delta != 0) { comparison = delta; break }
            }
            if (comparison > 0) availableVersion = release.version
        } catch (_: Exception) {
            // Ohne Verbindung kein Hinweis.
        }
    }

    availableVersion?.let { version ->
        WpDialog(
            onDismiss = { availableVersion = null },
            title = "Wendepunkt-Update verfügbar",
            text = "Version $version ist verfügbar. Du kannst das Update in den Einstellungen herunterladen.",
            confirm = { TextButton(onClick = { availableVersion = null; onOpenSettings() }) { Text("Zu Einstellungen", color = Ember) } },
            dismiss = { TextButton(onClick = { availableVersion = null }) { Text("Später", color = Mute) } }
        )
    }
}
