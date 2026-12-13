package com.reliquia.launcher

import android.content.Context
import android.content.SharedPreferences
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.HomeModel
import com.reliquia.launcher.core.IconStyle
import com.reliquia.launcher.core.Wallpaper

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("reliquia", Context.MODE_PRIVATE)

    /** Muda a cada gravação; a tela inicial usa para saber se precisa se redesenhar. */
    val revision: Int get() = sp.getInt("revision", 0)

    private fun edit(block: SharedPreferences.Editor.() -> Unit) {
        val e = sp.edit()
        e.block()
        e.putInt("revision", revision + 1)
        e.apply()
    }

    var accent: Int
        get() = sp.getInt("accent", Colors.accents[0].second)
        set(v) = edit { putInt("accent", v) }
    var iconStyle: IconStyle
        get() = IconStyle.from(sp.getString("style", null))
        set(v) = edit { putString("style", v.name) }
    var wallpaper: Wallpaper
        get() = Wallpaper.from(sp.getString("wallpaper", null))
        set(v) = edit { putString("wallpaper", v.name); remove("photo") }
    var photoUri: String?
        get() = sp.getString("photo", null)
        set(v) = edit { putString("photo", v) }
    var font: FontChoice
        get() = FontChoice.from(sp.getString("font", null))
        set(v) = edit { putString("font", v.name) }
    var columns: Int
        get() = sp.getInt("columns", 4)
        set(v) = edit { putInt("columns", v) }
    var rows: Int
        get() = sp.getInt("rows", 4)
        set(v) = edit { putInt("rows", v) }
    var iconDp: Int
        get() = sp.getInt("iconDp", 54)
        set(v) = edit { putInt("iconDp", v) }
    var showLabels: Boolean
        get() = sp.getBoolean("labels", true)
        set(v) = edit { putBoolean("labels", v) }
    var animations: Boolean
        get() = sp.getBoolean("animations", true)
        set(v) = edit { putBoolean("animations", v) }
    var particles: Boolean
        get() = sp.getBoolean("particles", true)
        set(v) = edit { putBoolean("particles", v) }
    var showWidgets: Boolean
        get() = sp.getBoolean("widgets", true)
        set(v) = edit { putBoolean("widgets", v) }

    var home: HomeModel
        get() = HomeModel.decode(sp.getString("home", null))
        set(v) = edit { putString("home", v.encode()) }

    var dock: List<String>
        get() = sp.getString("dock", "").orEmpty().split('\n').filter { it.isNotEmpty() }
        set(v) = edit { putString("dock", v.joinToString("\n")) }

    var dockInitialized: Boolean
        get() = sp.getBoolean("dockInit", false)
        set(v) = edit { putBoolean("dockInit", v) }

    /** "style:NOME" ou "glyph:NOME"; null segue o estilo geral. */
    fun iconOverride(key: String): String? = sp.getString("ov_$key", null)
    fun setOverride(key: String, value: String?) = edit {
        if (value == null) remove("ov_$key") else putString("ov_$key", value)
    }

    fun reset() {
        val next = revision + 1
        sp.edit().clear().putInt("revision", next).apply()
    }
}
