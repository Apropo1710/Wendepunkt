package de.wendepunkt.app

import android.content.Context
import org.json.JSONObject

/** Lokale Ablage auf dem Handy (SharedPreferences). */
object Store {
    private const val PREFS = "wendepunkt"
    private fun p(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun loadCatalog(c: Context): Catalog {
        val raw = p(c).getString("catalog", null) ?: return Defaults.catalog()
        return runCatching { CatalogJson.fromJson(JSONObject(raw)) }.getOrNull()?.takeIf { it.cats.isNotEmpty() }?.let { migratePute(migrate(it)) } ?: Defaults.catalog()
    }

    /** 1.0.2: Pommes im Airfryer als dreistufiges Programm, sofern der Eintrag noch unverändert die alte Vorgabe ist. */
    private fun migrate(cat: Catalog): Catalog {
        val old = cat.foods.firstOrNull { it.id == "pommes" } ?: return cat
        val af = old.methods[Method.AIRFRYER] ?: return cat
        if (af.stages.isNotEmpty() || af.fixedMin != 17.0 || af.temp != 200 || af.corr != 100) return cat
        val oldTip = "Im Airfryer bei jedem Signal schütteln, Korb höchstens halb voll."
        if (old.tip != oldTip && old.tip.isNotBlank()) return cat
        val fixed = old.copy(tip = "", methods = old.methods + (Method.AIRFRYER to Defaults.pommesAirfryer))
        return cat.copy(foods = cat.foods.map { if (it.id == "pommes") fixed else it })
    }

    /** 1.0.3: Putenschnitzel in der Pfanne braucht Stufe 7 und 2:00 Min. pro Seite (Test von Andreas), sofern noch unverändert. */
    private fun migratePute(cat: Catalog): Catalog {
        val p = cat.foods.firstOrNull { it.id == "pute" } ?: return cat
        if (p.minSide != 90 || p.heat != "Mittlere Hitze") return cat
        return cat.copy(foods = cat.foods.map { if (it.id == "pute") it.copy(minSide = 120, heat = "Mittlere Hitze (Stufe 7 von 9)") else it })
    }

    fun saveCatalog(c: Context, cat: Catalog) {
        p(c).edit().putString("catalog", CatalogJson.toJson(cat).toString()).apply()
    }

    fun getString(c: Context, key: String, def: String = ""): String = p(c).getString(key, def) ?: def
    fun putString(c: Context, key: String, v: String) = p(c).edit().putString(key, v).apply()
    fun getFloat(c: Context, key: String, def: Float): Float = p(c).getFloat(key, def)
    fun putFloat(c: Context, key: String, v: Float) = p(c).edit().putFloat(key, v).apply()
    fun remove(c: Context, key: String) = p(c).edit().remove(key).apply()
    fun getBool(c: Context, key: String, def: Boolean): Boolean = p(c).getBoolean(key, def)
    fun putBool(c: Context, key: String, v: Boolean) = p(c).edit().putBoolean(key, v).apply()
}
