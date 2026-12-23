package de.wendepunkt.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(app: AppState) {
    val cat = app.catalog
    val food = app.food()
    Column(Modifier.fillMaxSize().background(Bg)) {
        // Kopf
        Box(Modifier.fillMaxWidth().background(HeaderBrush).statusBarsPadding().padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Wendepunkt", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Ink)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (Sync.enabled(androidx.compose.ui.platform.LocalContext.current)) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(if (Sync.connected) Color(0xFF4CD07D) else Mute))
                            Spacer(Modifier.width(6.dp))
                            Text(if (Sync.connected) "Synchron" else "Nicht verbunden", fontSize = 12.sp, color = Mute)
                        } else Text("Messen · Berechnen · Wenden", fontSize = 12.sp, color = Mute)
                    }
                }
                if (app.timer != null) SmallBtn("⏱ Timer", primary = true) { app.screen = "timer" }
                Box(Modifier.size(44.dp).clip(CircleShape).clickable { app.screen = "settings" }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Settings, "Einstellungen", tint = Ink)
                }
            }
        }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {
            // Kategorien
            VSpace(6)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end = 8.dp)) {
                items(cat.cats, key = { it.id }) { c ->
                    val sel = c.id == app.catId
                    Column(
                        Modifier.width(74.dp).clip(RoundedCornerShape(16.dp))
                            .then(if (sel) Modifier.background(EmberBrush) else Modifier.background(Surface1).border(1.dp, Line, RoundedCornerShape(16.dp)))
                            .clickable { app.selectCat(c.id) }.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(c.icon, fontSize = 24.sp)
                        Text(c.name, fontSize = 11.sp, color = if (sel) Color.White else Ink, maxLines = 2, lineHeight = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
            // Sorten der Kategorie
            VSpace(10)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                cat.foodsIn(app.catId).forEach { f -> Pill(f.name, f.id == food.id) { app.selectFood(f) } }
            }

            // Garart
            Section("Garart") {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Method.entries.forEach { m ->
                        val ok = m in food.methods.keys
                        val sel = m == app.method
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                .then(if (sel) Modifier.background(EmberBrush) else Modifier.background(Surface1).border(1.dp, Line, RoundedCornerShape(12.dp)))
                                .clickable(enabled = ok) { app.method = m; app.tempOverride = 0; app.persist() }.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(m.icon, fontSize = 17.sp, modifier = Modifier.alpha(if (ok) 1f else 0.3f))
                            Text(m.label, fontSize = 11.sp, color = if (!ok) Mute.copy(alpha = 0.35f) else if (sel) Color.White else Ink, maxLines = 1)
                        }
                    }
                }
            }

            // Dicke
            if (!app.isFixed()) {
                Section("Dicke") {
                    Panel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoundBtn("−") { app.thick = (app.thick - 1).coerceAtLeast(3); app.persist() }
                            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                                Text("${app.thick}", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Ink, lineHeight = 40.sp)
                                Text(" mm", fontSize = 16.sp, color = Mute, modifier = Modifier.padding(bottom = 6.dp))
                            }
                            RoundBtn("+") { app.thick = (app.thick + 1).coerceAtMost(120); app.persist() }
                            Spacer(Modifier.width(10.dp))
                            Row(
                                Modifier.clip(RoundedCornerShape(12.dp)).background(EmberBrush).clickable { app.screen = "measure" }.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Straighten, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Messen", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Slider(
                            value = app.thick.toFloat(), onValueChange = { app.thick = it.roundToInt() }, onValueChangeFinished = { app.persist() },
                            valueRange = 3f..80f, colors = SliderDefaults.colors(thumbColor = Ember, activeTrackColor = Ember, inactiveTrackColor = Surface2),
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }
            }

            // Temperatur bei Ofen/Airfryer/Topf
            if (app.method == Method.OVEN || app.method == Method.AIRFRYER || app.method == Method.POT) {
                val cfgT = app.effectiveFood().methods[app.method]?.temp ?: 0
                val shown = if (cfgT > 0) cfgT else when (app.method) { Method.OVEN -> 180; Method.AIRFRYER -> 200; else -> if (food.fish) 80 else 90 }
                val range = when (app.method) { Method.AIRFRYER -> 80..240; Method.OVEN -> 100..250; else -> 60..100 }
                VSpace(8)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (app.method == Method.AIRFRYER) "Ninja Air Fry" else if (app.method == Method.OVEN) "Umluft" else "Wasser", fontSize = 13.sp, color = Mute, modifier = Modifier.weight(1f))
                    RoundBtn("−") { app.tempOverride = (shown - if (app.method == Method.POT) 5 else 10).coerceIn(range) }
                    Text("$shown °C", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.padding(horizontal = 12.dp))
                    RoundBtn("+") { app.tempOverride = (shown + if (app.method == Method.POT) 5 else 10).coerceIn(range) }
                }
            }

            // Garpunkt
            if (food.done.size > 1 || (food.done.firstOrNull()?.core ?: 0) > 0) {
                Section("Garpunkt") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        food.done.forEachIndexed { i, d ->
                            Pill(d.name, i == app.done.coerceIn(0, food.done.size - 1), dot = donenessColor(d.core), sub = if (d.core > 0) "${d.core} °C Kern" else null) {
                                app.done = i; app.persist()
                            }
                        }
                    }
                }
            }

            // Wenden
            val canPlan = !app.isFixed() && (app.method == Method.PAN || app.method == Method.GRILL) && food.turns <= 2
            if (canPlan) {
                Section("Wenden") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FlipPlan.entries.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pair.forEach { p ->
                                    Pill(p.label, p == app.plan, modifier = Modifier.weight(1f)) { app.plan = p }
                                }
                            }
                        }
                    }
                    if (app.plan == FlipPlan.AUTO && app.thick >= cat.thickLimit) {
                        Text("Ab ${cat.thickLimit} mm wird automatisch mehrmals gewendet, damit die Kruste nicht verbrennt.", fontSize = 12.sp, color = Gold, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }

            ResultCard(app)
            VSpace(24)
        }
    }
}

@Composable
private fun ResultCard(app: AppState) {
    val r = app.result()
    val food = app.food()
    val cook = r.phases.filter { !it.rest }
    val rest = r.phases.firstOrNull { it.rest }
    VSpace(18)
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(EmberBrush).padding(18.dp)) {
        Text(r.summary, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 2)
        VSpace(6)
        val same = cook.size > 3 && cook.all { it.sec == cook[0].sec }
        when {
            cook.size == 1 -> BigTime(fmt(cook[0].sec), cook[0].label)
            same -> BigTime("${cook.size} × ${fmt(cook[0].sec)}", if (food.turns > 2) "jeweils eine Vierteldrehung" else "alle ${fmt(cook[0].sec)} wenden")
            cook.size <= 3 -> Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { cook.forEach { BigTime(fmt(it.sec), it.label, Modifier.weight(1f), small = cook.size == 3) } }
            else -> Column { cook.forEach { Text("${fmt(it.sec)}  ${it.label}", fontSize = 16.sp, color = Color.White) } }
        }
        VSpace(12)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.25f)))
        VSpace(10)
        Row { Fact("Hitze", r.heat, Modifier.weight(1f)); Fact("Kern", if (r.target <= 0) "–" else if (r.pull < r.target) "Raus bei ${r.pull} °C, nach Ruhen ${r.target} °C" else "${r.target} °C", Modifier.weight(1f)) }
        VSpace(8)
        Row { Fact("Gesamt", fmtLong(r.total), Modifier.weight(1f)); Fact("Ruhen", rest?.let { fmtLong(it.sec) } ?: "nicht nötig", Modifier.weight(1f)) }
        val tips = listOfNotNull(food.tip.takeIf { it.isNotBlank() }, food.methods[app.method]?.tip?.takeIf { it.isNotBlank() })
        tips.forEachIndexed { i, t -> VSpace(if (i == 0) 10 else 6); Text(t, fontSize = 13.sp, color = Color.White.copy(alpha = 0.92f)) }
        if (app.method == Method.AIRFRYER) {
            // Hinweis passend zu den tatsächlichen Signalen: eines zwischen je zwei Garphasen.
            val signals = cook.size - 1
            val hint = when {
                signals <= 0 -> "Mehrere Stücke mit Abstand legen."
                signals == 1 -> "Zur Hälfte gibt es ein Signal: dann wenden oder schütteln. Mehrere Stücke mit Abstand legen."
                else -> "Bei jedem Signal wenden oder schütteln. Mehrere Stücke mit Abstand legen."
            }
            VSpace(6); Text(hint, fontSize = 13.sp, color = Color.White.copy(alpha = 0.92f))
        }
        VSpace(14)
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF1B0F0C)).clickable { app.startTimer() }.padding(vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) { Text("Timer starten", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White) }
    }
}

@Composable
private fun BigTime(time: String, label: String, modifier: Modifier = Modifier, small: Boolean = false) {
    Column(modifier) {
        Text(time, fontSize = if (small) 32.sp else 46.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = if (small) 34.sp else 48.sp)
        Text(label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
    }
}

@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(end = 8.dp)) {
        Text(label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
        Text(value, fontSize = 13.sp, color = Color.White, lineHeight = 16.sp)
    }
}
