package de.wendepunkt.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/* ======================= Timer ======================= */

@Composable
fun TimerScreen(app: AppState) {
    val ctx = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var flashUntil by remember { mutableLongStateOf(0L) }
    var lastIndex by remember { mutableStateOf(-1) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(200) } }

    val raw = app.timer ?: return
    val t = raw.normalized(now)
    val done = t.finished(now)
    LaunchedEffect(t.index, done) {
        if (lastIndex >= 0 && (t.index != lastIndex || done)) {
            Alarms.ring(ctx, done || t.phases[t.index].rest)
            flashUntil = System.currentTimeMillis() + 2500
        }
        lastIndex = t.index
    }
    val phase = t.phases[t.index]
    val next = t.phases.getOrNull(t.index + 1)
    val left = t.leftMs(now)
    val flash = now < flashUntil || done
    val bg = if (flash) Ember2 else Bg

    Column(
        Modifier.fillMaxSize().background(bg).statusBarsPadding().navigationBarsPadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(t.title, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f), textAlign = TextAlign.Center)
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (done) "Fertig!" else phase.label, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center)
                Text(if (done) "Guten Appetit." else if (t.waiting) (t.phases[t.index - 1].alarm.ifBlank { "Weiter!" } + " Dann Start drücken.") else phase.sub, fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                Box(Modifier.padding(vertical = 24.dp).size(270.dp), contentAlignment = Alignment.Center) {
                    val frac = if (phase.sec > 0) (left / 1000f / phase.sec).coerceIn(0f, 1f) else 0f
                    Canvas(Modifier.fillMaxSize()) {
                        val sw = 16.dp.toPx()
                        val inset = sw / 2
                        val sz = Size(size.width - sw, size.height - sw)
                        drawArc(Color.White.copy(alpha = 0.12f), 0f, 360f, false, Offset(inset, inset), sz, style = Stroke(sw))
                        drawArc(if (flash) Color.White else Ember, -90f, 360f * frac, false, Offset(inset, inset), sz, style = Stroke(sw, cap = StrokeCap.Round))
                    }
                    Text(fmt(((left + 999) / 1000).toInt()), fontSize = 64.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    t.phases.forEachIndexed { i, p ->
                        Box(Modifier.width(if (t.phases.size > 8) 14.dp else 26.dp).height(6.dp).clip(RoundedCornerShape(3.dp))
                            .background(when { i < t.index || done -> Color.White; i == t.index -> Gold; else -> Color.White.copy(alpha = 0.25f) }))
                    }
                }
                if (next != null && !done) Text("Danach: ${next.label} · ${fmt(next.sec)}", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(top = 12.dp))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallBtn("Beenden", Modifier.weight(1f)) { app.setTimer(null); app.screen = "home" }
            if (!done) {
                if (t.waiting) SmallBtn("Start", Modifier.weight(2f), primary = true) {
                    val n = System.currentTimeMillis()
                    val cur = t.normalized(n)
                    app.setTimer(cur.copy(paused = false, waiting = false, phaseEnd = n + cur.remaining, updatedAt = n))
                } else {
                SmallBtn(if (t.paused) "Weiter" else "Pause", Modifier.weight(1f)) {
                    val n = System.currentTimeMillis()
                    val cur = t.normalized(n)
                    app.setTimer(if (cur.paused) cur.copy(paused = false, waiting = false, phaseEnd = n + cur.remaining, updatedAt = n)
                    else cur.copy(paused = true, remaining = cur.leftMs(n), updatedAt = n))
                }
                SmallBtn("+30 s", Modifier.weight(1f)) {
                    val n = System.currentTimeMillis()
                    val cur = t.normalized(n)
                    val ph = cur.phases.toMutableList().also { it[cur.index] = it[cur.index].copy(sec = it[cur.index].sec + 30) }
                    app.setTimer(if (cur.paused) cur.copy(phases = ph, remaining = cur.remaining + 30_000, updatedAt = n) else cur.copy(phases = ph, phaseEnd = cur.phaseEnd + 30_000, updatedAt = n))
                }
                SmallBtn(if (next == null) "Fertig" else if (next.rest) "Fertig" else "Gewendet", Modifier.weight(1f), primary = true) {
                    val n = System.currentTimeMillis()
                    val cur = t.normalized(n)
                    if (cur.index >= cur.phases.size - 1) { app.setTimer(null); app.screen = "home" }
                    else {
                        val i = cur.index + 1
                        app.setTimer(cur.copy(index = i, phaseEnd = n + cur.phases[i].sec * 1000L, paused = false, waiting = false, updatedAt = n))
                    }
                }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center) {
            Text("Zurück zur Übersicht", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).pointerInput(Unit) { detectTapGestures { app.screen = "home" } }.padding(8.dp))
        }
    }
}

/* ======================= Messen ======================= */

@Composable
fun MeasureScreen(app: AppState, calibrate: Boolean) {
    val ppm = app.ppm()
    val off = app.offsetMm
    val refMm = 85.6f
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF0E0A09))) {
        val hPx = with(LocalDensity.current) { maxHeight.toPx() }
        var y by remember { mutableFloatStateOf(hPx - ((if (calibrate) refMm else app.thick.toFloat()) - off) * ppm) }
        val topLimit = with(LocalDensity.current) { 150.dp.toPx() }
        fun mm() = (hPx - y) / ppm + off
        Canvas(
            Modifier.fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { p -> y = p.y.coerceIn(topLimit, hPx) } }
                .pointerInput(Unit) { detectDragGestures { ch, _ -> y = ch.position.y.coerceIn(topLimit, hPx) } }
        ) {
            drawRect(Ember.copy(alpha = 0.16f), Offset(0f, y), Size(size.width, size.height - y))
            var m = kotlin.math.ceil(off.toDouble()).toInt()
            while (true) {
                val yy = size.height - (m - off) * ppm
                if (yy < topLimit) break
                val long = m % 10 == 0
                val w = if (long) 44.dp.toPx() else if (m % 5 == 0) 30.dp.toPx() else 16.dp.toPx()
                drawLine(if (long) Color.White else Color(0xFF8A7C76), Offset(0f, yy), Offset(w, yy), if (long) 2.dp.toPx() else 1.dp.toPx())
                m++
            }
            drawLine(Ember, Offset(0f, y), Offset(size.width, y), 3.dp.toPx())
            drawCircle(Ember, 20.dp.toPx(), Offset(size.width - 40.dp.toPx(), y))
            drawCircle(Ember.copy(alpha = 0.3f), 28.dp.toPx(), Offset(size.width - 40.dp.toPx(), y))
        }
        // cm-Beschriftung
        val density = LocalDensity.current
        var cm = 1
        while (true) {
            val yy = hPx - (cm * 10 - off) * ppm
            if (yy < topLimit) break
            Text("$cm cm", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 50.dp, top = with(density) { (yy - 8.dp.toPx()).coerceAtLeast(0f).toDp() }))
            cm++
        }
        Column(Modifier.fillMaxWidth().background(Color(0xFF0E0A09)).statusBarsPadding().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallBtn("Abbrechen") { app.screen = if (calibrate) "settings" else "home" }
                Text(if (calibrate) String.format("%.1f mm", mm()) else "${mm().roundToInt()} mm", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                SmallBtn(if (calibrate) "Sichern" else "OK", primary = true) {
                    if (calibrate) {
                        val o = (refMm - (hPx - y) / ppm).coerceIn(0f, 30f)
                        app.offsetMm = o; Store.putFloat(app.ctx, "cal_off", o); app.screen = "settings"
                    } else { app.thick = mm().roundToInt().coerceIn(3, 120); app.persist(); app.screen = "home" }
                }
            }
            Text(
                if (calibrate) "Schritt 2: Bankkarte hochkant neben das stehende Handy stellen und die Linie auf die Oberkante der Karte ziehen."
                else "Handy hochkant neben das Stück stellen, Unterkante aufs Brett. Linie auf die Oberkante ziehen.",
                fontSize = 13.sp, color = Mute, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )
        }
    }
}

/* ======================= Kalibrieren ======================= */

@Composable
fun CalibrateScreen(app: AppState) {
    var ppm by remember { mutableFloatStateOf(app.ppm()) }
    val density = LocalDensity.current
    Column(Modifier.fillMaxSize().background(Bg).statusBarsPadding().navigationBarsPadding().padding(18.dp)) {
        Text("Kalibrieren, Schritt 1 von 2", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Leg eine Bank- oder Kreditkarte quer auf den Bildschirm. Stell den Regler so ein, dass das Feld genau so breit ist wie die kurze Seite der Karte (54 mm).",
            fontSize = 14.sp, color = Mute, modifier = Modifier.padding(vertical = 10.dp))
        Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.width(with(density) { (53.98f * ppm).toDp() }).height(140.dp).clip(RoundedCornerShape(10.dp)).background(EmberBrush))
        }
        Slider(value = ppm, onValueChange = { ppm = it }, valueRange = 8f..40f,
            colors = SliderDefaults.colors(thumbColor = Ember, activeTrackColor = Ember, inactiveTrackColor = Surface2))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallBtn("− fein", Modifier.weight(1f)) { ppm -= 0.05f }
            SmallBtn("+ fein", Modifier.weight(1f)) { ppm += 0.05f }
        }
        Text(String.format("%.2f Pixel pro mm", ppm), fontSize = 12.sp, color = Mute, modifier = Modifier.padding(top = 8.dp))
        Box(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallBtn("Abbrechen", Modifier.weight(1f)) { app.screen = "settings" }
            SmallBtn("Weiter", Modifier.weight(1f), primary = true) {
                app.ppmOverride = ppm; Store.putFloat(app.ctx, "cal_ppm", ppm); app.screen = "calib2"
            }
        }
    }
}
