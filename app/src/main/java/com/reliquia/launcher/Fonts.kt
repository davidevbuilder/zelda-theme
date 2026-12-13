package com.reliquia.launcher

import android.content.Context
import android.graphics.Typeface

enum class FontChoice(val label: String) {
    ANTIGA("Antiga (inscrições)"), PERGAMINHO("Pergaminho"), SISTEMA("Do celular");

    companion object {
        fun from(name: String?): FontChoice = entries.firstOrNull { it.name == name } ?: ANTIGA
    }
}

/** Fontes do launcher. A Cinzel é distribuída sob a SIL Open Font License (ver assets). */
object Fonts {
    fun title(context: Context): Typeface = when (Prefs(context).font) {
        FontChoice.ANTIGA -> context.resources.getFont(R.font.cinzel_bold)
        FontChoice.PERGAMINHO -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
        FontChoice.SISTEMA -> Typeface.DEFAULT_BOLD
    }

    fun text(context: Context): Typeface = when (Prefs(context).font) {
        FontChoice.ANTIGA -> context.resources.getFont(R.font.cinzel_regular)
        FontChoice.PERGAMINHO -> Typeface.SERIF
        FontChoice.SISTEMA -> Typeface.DEFAULT
    }
}
