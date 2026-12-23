package de.wendepunkt.app

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/** Garart. Reihenfolge = Anzeige-Reihenfolge. */
enum class Method(val key: String, val label: String, val icon: String) {
    PAN("pan", "Pfanne", "🍳"),
    GRILL("grill", "Grill", "🔥"),
    OVEN("oven", "Ofen", "♨️"),
    POT("pot", "Topf", "🍲"),
    AIRFRYER("af", "Airfryer", "🌀");

    companion object {
        fun of(key: String): Method? = entries.firstOrNull { it.key == key }
    }
}

/** Wie gewendet wird. */
enum class FlipPlan(val key: String, val label: String) {
    AUTO("auto", "Automatisch"),
    ONCE("once", "1× wenden"),
    OFTEN("often", "Mehrmals wenden"),
    SEAR_OVEN("sear", "Anbraten + Ofen");

    companion object {
        fun of(key: String): FlipPlan = entries.firstOrNull { it.key == key } ?: AUTO
    }
}

data class Doneness(val name: String, val core: Int)

/**
 * Einstellungen eines Lebensmittels für eine Garart.
 * [corr] Korrektur der berechneten Zeit in Prozent (100 = unverändert).
 * [temp] Gerätetemperatur (Ofen/Airfryer) bzw. Wassertemperatur (Topf); 0 = Standard.
 * [fixedMin] > 0: feste Garzeit in Minuten statt Berechnung aus der Dicke.
 * [stages]: mehrere feste Stufen hintereinander, zwischen den Stufen gibt es ein Signal.
 */
data class MethodCfg(
    val corr: Int = 100, val temp: Int = 0, val fixedMin: Double = 0.0, val flip: Boolean = true,
    val tip: String = "",                       // Tipp nur für diese Garart
    val stages: List<Stage> = emptyList()       // mehrstufiges festes Programm (ersetzt fixedMin)
) {
    val isFixed: Boolean get() = fixedMin > 0 || stages.isNotEmpty()
}

/** Eine Stufe eines festen Programms, z. B. „Air Fry“ 6 Min. bei 200 °C. [temp] 0 = keine Angabe (z. B. Max Crisp). */
data class Stage(val label: String, val min: Double, val temp: Int = 0)

data class Food(
    val id: String,
    val cat: String,
    val name: String,
    val thick: Int = 25,
    val methods: Map<Method, MethodCfg>,
    val done: List<Doneness>,
    val defDone: Int = 0,
    val rest: Int = 0,          // Ruhezeit in Sekunden
    val fish: Boolean = false,
    val bone: Double = 1.0,     // Faktor für Knochen/Form
    val skin: Double = 0.0,     // Anteil der ersten Seite (Hautseite), 0 = gleichmäßig
    val minSide: Int = 0,       // Mindestzeit pro Seite in Sekunden (Bräunung)
    val turns: Int = 2,         // 4 = Vierteldrehungen (Wurst)
    val safe: Boolean = false,  // keine Nachgar-Reserve (Geflügel, Hack)
    val heat: String = "",
    val tip: String = ""
)

data class Category(val id: String, val name: String, val icon: String)

data class Catalog(val cats: List<Category>, val foods: List<Food>, val startTemp: Int = 6, val thickLimit: Int = 35, val updatedAt: Long = 0L) {
    fun foodsIn(cat: String) = foods.filter { it.cat == cat }
}

data class Phase(val label: String, val sub: String, val sec: Int, val rest: Boolean = false, val alarm: String = "")

data class CookResult(
    val phases: List<Phase>,
    val total: Int,
    val heat: String,
    val target: Int,
    val pull: Int,
    val plan: FlipPlan,
    val summary: String
)

object Cook {
    private fun deviceTemp(f: Food, m: Method): Int {
        val t = f.methods[m]?.temp ?: 0
        if (t > 0) return t
        return when (m) {
            Method.OVEN -> 180
            Method.AIRFRYER -> 200
            Method.POT -> if (f.fish) 80 else 90
            else -> 0
        }
    }

    private fun surface(m: Method, t: Int): Double = when (m) {
        Method.PAN -> 100.0
        Method.GRILL -> 104.0
        Method.OVEN -> 0.5 * t + 30
        Method.POT -> t.toDouble()
        Method.AIRFRYER -> 0.5 * t + 40
    }

    private fun factor(m: Method) = when (m) {
        Method.PAN -> 1.0; Method.GRILL -> 0.9; Method.OVEN -> 2.67; Method.POT -> 1.2; Method.AIRFRYER -> 2.3
    }

    /** Sekunden, bis der Kern [pull] °C erreicht (Wärmeleitung, Dicke^1,5). */
    private fun seconds(f: Food, m: Method, mm: Int, pull: Int, t: Int, start: Int, corr: Int): Double {
        val ts = surface(m, t)
        val base = 312.0 * (mm / 20.0).pow(1.5) / (if (f.fish) 1.08 else 1.0) * f.bone
        val term = ln(1.273 * (ts - start) / max(4.0, ts - pull))
        return max(30.0, base * term * factor(m) * corr / 100.0)
    }

    fun effectivePlan(f: Food, m: Method, mm: Int, wanted: FlipPlan, limit: Int): FlipPlan {
        if (m != Method.PAN && m != Method.GRILL) return FlipPlan.ONCE
        if (f.turns > 2) return FlipPlan.ONCE
        if (wanted != FlipPlan.AUTO) return wanted
        return if (mm >= limit) FlipPlan.OFTEN else FlipPlan.ONCE
    }

    private fun r5(s: Double) = max(5, ((s / 5.0).roundToInt()) * 5)

    /** Ergänzt hinter der Hitze-Angabe die Herdstufe (Herd mit 9 Stufen), z. B. „Mittlere Hitze (Stufe 6 von 9)“. */
    fun withStove(heat: String): String {
        if (heat.contains("Stufe", ignoreCase = true)) return heat
        val head = heat.substringBefore(",").trim().lowercase()
        val level = when {
            head.startsWith("sehr hohe") -> 9
            head.startsWith("mittlere bis hohe") -> 7
            head.startsWith("hohe") -> 8
            head.startsWith("mittlere") -> 6
            head.startsWith("niedrige") || head.startsWith("sanfte") -> 3
            else -> return heat
        }
        val cut = heat.indexOf(',').let { if (it < 0) heat.length else it }
        return heat.substring(0, cut) + " (Stufe $level von 9)" + heat.substring(cut)
    }

    fun heatText(f: Food, m: Method, t: Int): String = when (m) {
        Method.PAN -> withStove(f.heat.ifBlank { "Mittlere bis hohe Hitze" })
        Method.GRILL -> if (f.bone > 1.1 || f.cat == "fisch" && f.thick >= 35) "Indirekte Hitze, ca. 200 °C, Deckel zu" else "Direkte Hitze, ca. 220–250 °C"
        Method.OVEN -> "$t °C Umluft, mittlere Schiene, vorgeheizt"
        Method.POT -> "Wasser bei ca. $t °C, nur leise simmern lassen"
        Method.AIRFRYER -> "Ninja „Air Fry“ $t °C, ca. 3 Min. vorheizen"
    }

    fun calc(cat: Catalog, f: Food, m: Method, mm: Int, doneIdx: Int, wanted: FlipPlan): CookResult {
        val cfg = f.methods[m] ?: MethodCfg()
        val dn = f.done.getOrElse(doneIdx) { f.done.firstOrNull() ?: Doneness("Durch", 72) }
        val carry = if (f.safe) 0 else if (f.rest >= 180) (if (mm >= 20) 3 else 2) else if (f.rest >= 60) 1 else 0
        val pull = dn.core - carry
        val t = deviceTemp(f, m)
        val heat = if (cfg.stages.isNotEmpty()) cfg.stages.joinToString(" → ") { it.label + if (it.temp > 0) " ${it.temp} °C" else "" } else heatText(f, m, t)
        val phases = mutableListOf<Phase>()
        val plan = effectivePlan(f, m, mm, wanted, cat.thickLimit)

        if (cfg.stages.isNotEmpty()) {
            val n = cfg.stages.size
            cfg.stages.forEachIndexed { i, s ->
                val device = if (m == Method.AIRFRYER) "Ninja „${s.label}“" else s.label
                val sub = device + (if (s.temp > 0) " ${s.temp} °C" else "") + (if (i == 0 && m == Method.AIRFRYER) ", ca. 3 Min. vorheizen" else "")
                val next = cfg.stages.getOrNull(i + 1)
                val alarm = when {
                    next == null -> "Fertig!"
                    m == Method.AIRFRYER -> "Korb schütteln! Weiter mit „${next.label}“"
                    else -> "Weiter mit „${next.label}“"
                }
                phases += Phase(if (n > 1) "${s.label} ${i + 1}/$n" else s.label, sub, r5(s.min * 60 * cfg.corr / 100.0), alarm = alarm)
            }
        } else if (cfg.fixedMin > 0) {
            val total = r5(cfg.fixedMin * 60 * cfg.corr / 100.0)
            if (cfg.flip) {
                phases += Phase("Erste Hälfte", heat, total / 2, alarm = "Jetzt wenden oder schütteln!")
                phases += Phase("Zweite Hälfte", "Gewendet. Weiter geht's.", total - total / 2, alarm = "Fertig!")
            } else phases += Phase("Garen", heat, total, alarm = "Fertig!")
        } else when {
            m == Method.OVEN || m == Method.POT -> {
                val s = r5(seconds(f, m, mm, pull, t, cat.startTemp, cfg.corr))
                phases += Phase(if (m == Method.POT) "Ziehen lassen" else "Im Ofen", heat, s, alarm = "Fertig gegart!")
            }
            plan == FlipPlan.SEAR_OVEN -> {
                val sear = max(60, f.minSide)
                phases += Phase("Anbraten, Seite 1", "Sehr hohe Hitze, Ofen auf 140 °C vorheizen", sear, alarm = "Wenden!")
                phases += Phase("Anbraten, Seite 2", "Gleich ab in den Ofen", sear, alarm = "Ab in den Ofen!")
                val ovenSec = r5(seconds(f, Method.OVEN, mm, pull, 140, cat.startTemp + 12, cfg.corr))
                phases += Phase("Im Ofen bei 140 °C", "Umluft, mittlere Schiene, nicht wenden", ovenSec, alarm = "Fertig gegart!")
            }
            else -> {
                val total = seconds(f, m, mm, pull, t, cat.startTemp, cfg.corr)
                val n: Int
                val sides: List<Double>
                if (m == Method.AIRFRYER) {
                    n = 2; sides = listOf(total / 2, total / 2)
                } else if (f.turns > 2) {
                    n = f.turns; sides = List(n) { max(total / n, f.minSide * 0.6) }
                } else if (plan == FlipPlan.OFTEN) {
                    // Häufiges Wenden gart gleichmäßiger und etwas schneller.
                    val tot = total * 0.88
                    n = max(4, (tot / 105.0).roundToInt())
                    sides = List(n) { tot / n }
                } else if (f.skin > 0) {
                    n = 2; sides = listOf(max(total * f.skin, f.minSide.toDouble()), max(total * (1 - f.skin), f.minSide * 0.7))
                } else {
                    n = 2; sides = listOf(max(total / 2, f.minSide.toDouble()), max(total / 2, f.minSide.toDouble()))
                }
                sides.forEachIndexed { i, s ->
                    val last = i == n - 1
                    val label = when {
                        f.turns > 2 && m != Method.AIRFRYER -> "Drehung ${i + 1} von $n"
                        n > 2 -> "Seite ${if (i % 2 == 0) "A" else "B"} · ${i + 1} von $n"
                        i == 0 -> if (f.skin > 0 && m != Method.AIRFRYER) "Hautseite" else "Erste Seite"
                        else -> "Zweite Seite"
                    }
                    val sub = if (i == 0) heat else if (f.turns > 2) "Eine Vierteldrehung weiter" else "Gewendet"
                    phases += Phase(label, sub, r5(s), alarm = if (last) "Fertig gegart!" else if (f.turns > 2) "Weiterdrehen!" else "Jetzt wenden!")
                }
            }
        }
        if (f.rest > 0) phases += Phase("Ruhen lassen", "Locker abdecken, Kern erreicht ${dn.core} °C", f.rest, rest = true, alarm = "Guten Appetit!")
        val total = phases.filter { !it.rest }.sumOf { it.sec }
        val summary = "${f.name} · $mm mm · ${m.label} · ${dn.name}"
        return CookResult(phases, total, heat, dn.core, pull, plan, summary)
    }
}

fun fmt(sec: Int): String { val s = max(0, sec); return "${s / 60}:${(s % 60).toString().padStart(2, '0')}" }
fun fmtLong(sec: Int): String { val m = sec / 60; val s = sec % 60; return if (m == 0) "$s s" else if (s == 0) "$m Min." else "$m Min. $s s" }

/* ---------------- JSON ---------------- */

object CatalogJson {
    fun toJson(c: Catalog): JSONObject = JSONObject()
        .put("v", 1).put("updatedAt", c.updatedAt).put("startTemp", c.startTemp).put("thickLimit", c.thickLimit)
        .put("cats", JSONArray().apply { c.cats.forEach { put(JSONObject().put("id", it.id).put("name", it.name).put("icon", it.icon)) } })
        .put("foods", JSONArray().apply { c.foods.forEach { put(food(it)) } })

    private fun food(f: Food) = JSONObject()
        .put("id", f.id).put("cat", f.cat).put("name", f.name).put("thick", f.thick)
        .put("methods", JSONObject().apply { f.methods.forEach { (m, c) -> put(m.key, JSONObject().put("corr", c.corr).put("temp", c.temp).put("fixedMin", c.fixedMin).put("flip", c.flip).put("tip", c.tip)
            .put("stages", JSONArray().apply { c.stages.forEach { put(JSONObject().put("l", it.label).put("m", it.min).put("t", it.temp)) } }))) } })
        .put("done", JSONArray().apply { f.done.forEach { put(JSONObject().put("name", it.name).put("core", it.core)) } })
        .put("defDone", f.defDone).put("rest", f.rest).put("fish", f.fish).put("bone", f.bone).put("skin", f.skin)
        .put("minSide", f.minSide).put("turns", f.turns).put("safe", f.safe).put("heat", f.heat).put("tip", f.tip)

    fun fromJson(o: JSONObject): Catalog {
        val cats = mutableListOf<Category>()
        val ca = o.optJSONArray("cats") ?: JSONArray()
        for (i in 0 until ca.length()) { val x = ca.getJSONObject(i); cats += Category(x.getString("id"), x.optString("name"), x.optString("icon", "🍽️")) }
        val foods = mutableListOf<Food>()
        val fa = o.optJSONArray("foods") ?: JSONArray()
        for (i in 0 until fa.length()) {
            val x = fa.getJSONObject(i)
            val ms = mutableMapOf<Method, MethodCfg>()
            val mo = x.optJSONObject("methods") ?: JSONObject()
            Method.entries.forEach { m ->
                mo.optJSONObject(m.key)?.let { c -> 
                    val sa = c.optJSONArray("stages") ?: JSONArray()
                    val st = (0 until sa.length()).map { k -> sa.getJSONObject(k) }.map { Stage(it.optString("l"), it.optDouble("m", 0.0), it.optInt("t", 0)) }.filter { it.min > 0 }
                    ms[m] = MethodCfg(c.optInt("corr", 100), c.optInt("temp", 0), c.optDouble("fixedMin", 0.0), c.optBoolean("flip", true), c.optString("tip"), st)
                }
            }
            val dl = mutableListOf<Doneness>()
            val da = x.optJSONArray("done") ?: JSONArray()
            for (j in 0 until da.length()) { val d = da.getJSONObject(j); dl += Doneness(d.optString("name"), d.optInt("core", 72)) }
            if (dl.isEmpty()) dl += Doneness("Durch", 72)
            foods += Food(
                id = x.getString("id"), cat = x.optString("cat"), name = x.optString("name"), thick = x.optInt("thick", 25),
                methods = ms, done = dl, defDone = x.optInt("defDone", 0), rest = x.optInt("rest", 0), fish = x.optBoolean("fish"),
                bone = x.optDouble("bone", 1.0), skin = x.optDouble("skin", 0.0), minSide = x.optInt("minSide", 0),
                turns = x.optInt("turns", 2), safe = x.optBoolean("safe"), heat = x.optString("heat"), tip = x.optString("tip")
            )
        }
        return Catalog(cats, foods, o.optInt("startTemp", 6), o.optInt("thickLimit", 35), o.optLong("updatedAt", 0L))
    }
}
