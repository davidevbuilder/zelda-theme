package com.reliquia.launcher.core

import java.util.Calendar
import java.util.GregorianCalendar

object CalendarModel {
    val monthNames = listOf("Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
        "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro")

    /** 42 posições, começando no domingo; 0 = célula vazia. month vai de 1 a 12. */
    fun grid(year: Int, month: Int): IntArray {
        val cal = GregorianCalendar(year, month - 1, 1)
        val offset = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return IntArray(42) { val d = it - offset + 1; if (d in 1..days) d else 0 }
    }
}

object WidgetArt {
    private val panel = Colors.argb(205, 10, 22, 32)
    private val ink = Colors.rgb(0xEAF6F8)

    fun calendar(p: Painter, w: Float, h: Float, accent: Int, year: Int, month: Int, today: Int) {
        p.roundRect(0f, 0f, w, h, w * .08f, panel)
        p.text("${CalendarModel.monthNames[month - 1]} $year", w / 2f, h * .13f, h * .09f, accent, true)
        val cw = w * .92f / 7f
        val left = w * .04f
        "DSTQQSS".forEachIndexed { i, ch ->
            p.text(ch.toString(), left + cw * (i + .5f), h * .25f, h * .065f, Colors.alpha(ink, 150), true)
        }
        val grid = CalendarModel.grid(year, month)
        for (i in 0 until 42) {
            val day = grid[i]
            if (day == 0) continue
            val x = left + cw * (i % 7 + .5f)
            val y = h * (.36f + (i / 7) * .115f)
            if (day == today) p.circle(x, y - h * .025f, h * .052f, accent)
            p.text(day.toString(), x, y, h * .07f, if (day == today) Colors.rgb(0x06141C) else ink, day == today)
        }
    }

    fun battery(p: Painter, size: Float, accent: Int, level: Int, charging: Boolean) {
        val c = size / 2f
        val color = if (level <= 15 && !charging) Colors.rgb(0xFF5A5A) else accent
        p.circle(c, c, c, panel)
        p.arc(c, c, c * .8f, size * .07f, 0f, 360f, Colors.alpha(ink, 40))
        p.arc(c, c, c * .8f, size * .07f, -90f, 360f * level.coerceIn(0, 100) / 100f, color)
        p.text("$level%", c, c + size * .07f, size * .22f, ink, true)
        p.text(if (charging) "carregando" else "bateria", c, c + size * .22f, size * .072f, Colors.alpha(ink, 160), false)
    }
}
