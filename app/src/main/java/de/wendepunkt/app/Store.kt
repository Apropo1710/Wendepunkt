package de.wendepunkt.app

import android.content.Context
import org.json.JSONObject

/** Lokale Ablage auf dem Handy (SharedPreferences). */
object Store {
    private const val PREFS = "wendepunkt"
    private fun p(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun loadCatalog(c: Context): Catalog {
        val raw = p(c).getString("catalog", null) ?: return Defaults.catalog()
        return runCatching { CatalogJson.fromJson(JSONObject(raw)) }.getOrNull()?.takeIf { it.cats.isNotEmpty() } ?: Defaults.catalog()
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
