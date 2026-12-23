package de.wendepunkt.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EditorScreen(app: AppState) {
    var newCat by remember { mutableStateOf(false) }
    var catName by remember { mutableStateOf("") }
    var catIcon by remember { mutableStateOf("🍽️") }
    Column(Modifier.fillMaxSize().background(Bg)) {
        TopBar("Lebensmittel bearbeiten") { app.screen = "settings" }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {
            app.catalog.cats.forEach { c ->
                val foods = app.catalog.foodsIn(c.id)
                Section("${c.icon}  ${c.name}") {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface1)) {
                        foods.forEach { f ->
                            Row(Modifier.fillMaxWidth().clickable { app.screen = "food:${f.id}" }.padding(horizontal = 14.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(f.name, fontSize = 15.sp, color = Ink)
                                    Text(f.methods.keys.joinToString(" · ") { it.label } + if (f.methods.values.any { it.isFixed }) " · feste Zeit" else "", fontSize = 12.sp, color = Mute)
                                }
                                Text("›", fontSize = 20.sp, color = Mute)
                            }
                        }
                        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SmallBtn("+ Neu in ${c.name}", Modifier.weight(1f)) { app.screen = "food:new:${c.id}" }
                            if (foods.isEmpty()) SmallBtn("Kategorie löschen") { app.updateCatalog(app.catalog.copy(cats = app.catalog.cats.filter { it.id != c.id })) }
                        }
                    }
                }
            }
            VSpace(14)
            SmallBtn("+ Neue Kategorie", Modifier.fillMaxWidth(), primary = true) { newCat = true }
            VSpace(30)
        }
    }
    if (newCat) {
        AlertDialog(
            onDismissRequest = { newCat = false },
            containerColor = Surface1,
            title = { Text("Neue Kategorie", color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Field("Name", catName) { catName = it }
                    Field("Symbol (Emoji)", catIcon) { catIcon = it }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (catName.isNotBlank()) {
                        val id = "c" + System.currentTimeMillis()
                        app.updateCatalog(app.catalog.copy(cats = app.catalog.cats + Category(id, catName.trim(), catIcon.ifBlank { "🍽️" })))
                    }
                    newCat = false; catName = ""
                }) { Text("Anlegen", color = Ember) }
            },
            dismissButton = { TextButton(onClick = { newCat = false }) { Text("Abbrechen", color = Mute) } }
        )
    }
}

private class MethodDraft(on: Boolean, corr: String, temp: String, fixed: String, flip: Boolean, tip: String, stages: String) {
    var on by mutableStateOf(on); var corr by mutableStateOf(corr); var temp by mutableStateOf(temp)
    var fixed by mutableStateOf(fixed); var flip by mutableStateOf(flip)
    var tip by mutableStateOf(tip); var stages by mutableStateOf(stages)
}

private class DoneDraft(name: String, core: String) {
    var name by mutableStateOf(name); var core by mutableStateOf(core)
}

/** Zeilen der Form „Name; Minuten; °C“ (°C optional) in Stufen umwandeln; ungültige Zeilen werden übersprungen. */
private fun parseStages(text: String): List<Stage> = text.lines().mapNotNull { line ->
    val p = line.split(';').map { it.trim() }
    val min = p.getOrNull(1)?.replace(',', '.')?.toDoubleOrNull()
    if (p[0].isBlank() || min == null || min <= 0) null else Stage(p[0], min, p.getOrNull(2)?.toIntOrNull() ?: 0)
}

private fun num(d: Double) = if (d == d.toLong().toDouble()) d.toLong().toString() else d.toString()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodEditorScreen(app: AppState, key: String) {
    val isNew = key.startsWith("new:")
    val orig = if (isNew) null else app.catalog.foods.firstOrNull { it.id == key }
    val base = orig ?: Food("f" + System.currentTimeMillis(), key.removePrefix("new:"), "", 20, mapOf(Method.PAN to MethodCfg()), listOf(Doneness("Durch", 72)))

    var name by remember(key) { mutableStateOf(base.name) }
    var cat by remember(key) { mutableStateOf(base.cat) }
    var thick by remember(key) { mutableStateOf(base.thick.toString()) }
    var rest by remember(key) { mutableStateOf((base.rest / 60.0).let { num(it) }) }
    var heat by remember(key) { mutableStateOf(base.heat) }
    var tip by remember(key) { mutableStateOf(base.tip) }
    var minSide by remember(key) { mutableStateOf(base.minSide.toString()) }
    var fish by remember(key) { mutableStateOf(base.fish) }
    var safe by remember(key) { mutableStateOf(base.safe) }
    var quarter by remember(key) { mutableStateOf(base.turns > 2) }
    var skin by remember(key) { mutableStateOf(base.skin > 0) }
    var defDone by remember(key) { mutableStateOf(base.defDone) }
    var confirmDelete by remember { mutableStateOf(false) }
    val methods = remember(key) {
        Method.entries.associateWith { m ->
            val c = base.methods[m]
            MethodDraft(c != null, (c?.corr ?: 100).toString(), (c?.temp ?: 0).let { if (it == 0) "" else it.toString() }, c?.fixedMin?.takeIf { it > 0 }?.let { num(it) } ?: "", c?.flip ?: true, c?.tip ?: "", c?.stages?.joinToString("\n") { "${it.label}; ${num(it.min)}; ${if (it.temp > 0) it.temp.toString() else ""}".trimEnd(' ', ';') } ?: "")
        }
    }
    val dones = remember(key) { mutableStateListOf<DoneDraft>().apply { base.done.forEach { add(DoneDraft(it.name, it.core.toString())) } } }

    fun build(): Food = base.copy(
        name = name.trim().ifBlank { "Ohne Namen" }, cat = cat, thick = thick.toIntOrNull()?.coerceIn(0, 150) ?: base.thick,
        rest = ((rest.replace(',', '.').toDoubleOrNull() ?: 0.0) * 60).toInt().coerceIn(0, 3600),
        heat = heat.trim(), tip = tip.trim(), minSide = minSide.toIntOrNull()?.coerceIn(0, 900) ?: 0,
        fish = fish, safe = safe, turns = if (quarter) 4 else 2, skin = if (skin) (if (base.skin > 0) base.skin else 0.6) else 0.0,
        done = dones.filter { it.name.isNotBlank() }.map { Doneness(it.name.trim(), it.core.toIntOrNull() ?: 0) }.ifEmpty { listOf(Doneness("Durch", 72)) },
        defDone = defDone.coerceIn(0, (dones.size - 1).coerceAtLeast(0)),
        methods = methods.filter { it.value.on }.mapValues { (_, d) ->
            val st = parseStages(d.stages)
            MethodCfg(d.corr.toIntOrNull()?.coerceIn(20, 400) ?: 100, d.temp.toIntOrNull() ?: 0,
                if (st.isNotEmpty()) st.sumOf { it.min } else d.fixed.replace(',', '.').toDoubleOrNull() ?: 0.0, d.flip, d.tip.trim(), st)
        }.ifEmpty { mapOf(Method.PAN to MethodCfg()) }
    )

    Column(Modifier.fillMaxSize().background(Bg)) {
        TopBar(if (isNew) "Neues Lebensmittel" else "Bearbeiten") { app.screen = "editor" }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {
            Section("Allgemein") {
                Panel {
                    Field("Name", name, multiline = true) { name = it }
                    Text("Kategorie", fontSize = 12.sp, color = Mute)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        app.catalog.cats.forEach { c -> Pill("${c.icon} ${c.name}", c.id == cat) { cat = c.id } }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Field("Standarddicke mm", thick, Modifier.weight(1f), number = true) { thick = it }
                        Field("Ruhezeit Min.", rest, Modifier.weight(1f), number = true) { rest = it }
                    }
                    Field("Hitze-Hinweis Pfanne (z. B. Mittlere Hitze)", heat, multiline = true) { heat = it }
                    Field("Tipp (für alle Gararten)", tip, multiline = true) { tip = it }
                    Field("Mindestzeit pro Seite (Sek., Bräunung)", minSide, number = true) { minSide = it }
                    Toggle("Fisch / Meeresfrüchte (gart schneller)", fish) { fish = it }
                    Toggle("Hautseite zuerst und länger", skin) { skin = it }
                    Toggle("Vierteldrehungen statt Wenden (Wurst)", quarter) { quarter = it }
                    Toggle("Immer durchgaren, keine Nachgar-Reserve", safe) { safe = it }
                }
            }

            Section("Garpunkte (Kerntemperatur)") {
                Panel {
                    dones.forEachIndexed { i, d ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Field("Name", d.name, Modifier.weight(1.4f)) { d.name = it }
                            Field("°C", d.core, Modifier.weight(0.7f), number = true) { d.core = it }
                            Pill("Standard", i == defDone) { defDone = i }
                            if (dones.size > 1) Text("✕", color = Mute, fontSize = 18.sp, modifier = Modifier.clickable { dones.removeAt(i); if (defDone >= dones.size) defDone = 0 }.padding(6.dp))
                        }
                    }
                    SmallBtn("+ Garpunkt") { dones.add(DoneDraft("", "")) }
                }
            }

            Section("Garten und Zeiten") {
                Text("Korrektur in %: 100 = berechnete Zeit, 120 = 20 % länger. Feste Zeit in Minuten ersetzt die Berechnung aus der Dicke. Temperatur leer = Standard.",
                    fontSize = 12.sp, color = Mute, modifier = Modifier.padding(bottom = 8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Method.entries.forEach { m ->
                        val d = methods.getValue(m)
                        Panel {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${m.icon}  ${m.label}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.weight(1f))
                                Switch(d.on, { d.on = it }, colors = blueSwitchColors())
                            }
                            if (d.on) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Field("Korrektur %", d.corr, Modifier.weight(1f), number = true) { d.corr = it }
                                    if (m == Method.OVEN || m == Method.AIRFRYER || m == Method.POT) Field("°C", d.temp, Modifier.weight(0.8f), number = true) { d.temp = it }
                                    Field("Feste Min.", d.fixed, Modifier.weight(1f), number = true) { d.fixed = it }
                                }
                                if (d.stages.isBlank() && d.fixed.isNotBlank()) Toggle("Nach der Hälfte wenden/schütteln", d.flip) { d.flip = it }
                                Field("Stufen, je Zeile: Name; Minuten; °C (ersetzt feste Zeit)", d.stages, multiline = true) { d.stages = it }
                                Field("Tipp nur für ${m.label}", d.tip, multiline = true) { d.tip = it }
                                val preview = runCatching {
                                    val f = build()
                                    if (m in f.methods) Cook.calc(app.catalog, f, m, f.thick.coerceAtLeast(5), f.defDone, FlipPlan.AUTO) else null
                                }.getOrNull()
                                if (preview != null) Text("Ergebnis bei ${build().thick.coerceAtLeast(5)} mm: " + preview.phases.filter { !it.rest }.joinToString(" + ") { fmt(it.sec) },
                                    fontSize = 12.sp, color = Gold)
                            }
                        }
                    }
                }
            }

            VSpace(16)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isNew) SmallBtn("Löschen", Modifier.weight(1f)) { confirmDelete = true }
                SmallBtn("Speichern", Modifier.weight(1f), primary = true) {
                    val f = build()
                    val list = if (isNew) app.catalog.foods + f else app.catalog.foods.map { if (it.id == f.id) f else it }
                    app.updateCatalog(app.catalog.copy(foods = list))
                    app.screen = "editor"
                }
            }
            VSpace(30)
        }
    }

    if (confirmDelete && orig != null) {
        WpDialog(
            onDismiss = { confirmDelete = false },
            title = "„${orig.name}“ löschen?",
            text = "Das Lebensmittel wird auf allen synchronisierten Handys entfernt.",
            confirm = {
                TextButton(onClick = {
                    confirmDelete = false
                    if (app.catalog.foods.size > 1) app.updateCatalog(app.catalog.copy(foods = app.catalog.foods.filter { it.id != orig.id }))
                    app.screen = "editor"
                }) { Text("Löschen", color = Ember) }
            },
            dismiss = { TextButton(onClick = { confirmDelete = false }) { Text("Abbrechen", color = Mute) } }
        )
    }
}

@Composable
private fun Toggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = Ink, modifier = Modifier.weight(1f))
        Switch(value, onChange, colors = blueSwitchColors())
    }
}

