package com.reliquia.launcher.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class IconStyle(val label: String) {
    RUNA("Runa"), PEDRA("Pedra antiga"), FLORESTA("Floresta"), REAL("Dourado"), BRASA("Brasa"), ORIGINAL("Original");

    companion object {
        fun from(name: String?): IconStyle = entries.firstOrNull { it.name == name } ?: RUNA
    }
}

/** Moldura de um ícone: desenha o fundo e diz como tratar o ícone original por cima. */
object IconArt {
    fun regular(cx: Float, cy: Float, r: Float, sides: Int, rotationDeg: Float): FloatArray {
        val pts = FloatArray(sides * 2)
        for (i in 0 until sides) {
            val a = (rotationDeg + 360f * i / sides) * PI / 180.0
            pts[i * 2] = cx + (r * cos(a)).toFloat()
            pts[i * 2 + 1] = cy + (r * sin(a)).toFloat()
        }
        return pts
    }

    fun drawBase(p: Painter, style: IconStyle, size: Float, accent: Int) {
        val c = size / 2f
        val w = size / 40f
        when (style) {
            IconStyle.RUNA -> {
                p.glow(c, c, c, Colors.alpha(accent, 90))
                p.polygon(regular(c, c, c * 0.94f, 6, -90f), Colors.rgb(0x0E1B24))
                p.polyline(regular(c, c, c * 0.92f, 6, -90f), w * 1.4f, accent, true)
                p.polyline(regular(c, c, c * 0.78f, 6, -90f), w * 0.6f, Colors.alpha(accent, 90), true)
            }
            IconStyle.PEDRA -> {
                p.polygon(regular(c, c, c * 0.96f, 8, -67.5f), Colors.rgb(0x57534A))
                p.polygon(regular(c, c, c * 0.86f, 8, -67.5f), Colors.rgb(0x8D877A))
                p.polyline(regular(c, c, c * 0.72f, 8, -67.5f), w, Colors.rgb(0x6C675C), true)
                p.polyline(floatArrayOf(c * 0.35f, c * 0.3f, c * 0.55f, c * 0.55f, c * 0.45f, c * 0.75f), w * 0.7f, Colors.rgb(0x57534A), false)
            }
            IconStyle.FLORESTA -> {
                p.circle(c, c, c * 0.95f, Colors.rgb(0x4A3423))
                p.circle(c, c, c * 0.82f, Colors.rgb(0x1F4D32))
                for (i in 0 until 10) {
                    val a = 2 * PI * i / 10
                    p.circle(c + (c * 0.86f * cos(a)).toFloat(), c + (c * 0.86f * sin(a)).toFloat(), c * 0.09f,
                        if (i % 2 == 0) Colors.rgb(0x5FA04E) else Colors.rgb(0x8BC34A))
                }
            }
            IconStyle.REAL -> {
                p.polygon(regular(c, c, c * 0.98f, 4, -90f), Colors.rgb(0x9C7A2D))
                p.roundRect(size * 0.11f, size * 0.11f, size * 0.78f, size * 0.78f, size * 0.16f, Colors.rgb(0xE3C770))
                p.roundRect(size * 0.16f, size * 0.16f, size * 0.68f, size * 0.68f, size * 0.12f, Colors.rgb(0x1C2A52))
            }
            IconStyle.BRASA -> {
                p.glow(c, c, c, Colors.argb(140, 255, 120, 40))
                p.circle(c, c, c * 0.9f, Colors.rgb(0x2A1210))
                p.ring(c, c, c * 0.88f, w * 1.6f, Colors.rgb(0xFF7A33))
                p.ring(c, c, c * 0.74f, w * 0.6f, Colors.argb(110, 255, 190, 80))
            }
            IconStyle.ORIGINAL -> Unit
        }
    }

    /** Fração do tamanho total ocupada pelo ícone do aplicativo. */
    fun contentScale(style: IconStyle): Float = if (style == IconStyle.ORIGINAL) 0.92f else 0.56f

    /** null = manter as cores originais. */
    fun tint(style: IconStyle, accent: Int): FloatArray? = when (style) {
        IconStyle.RUNA -> Colors.duotone(Colors.rgb(0x10303D), Colors.mix(accent, Colors.rgb(0xFFFFFF), 0.55f))
        IconStyle.PEDRA -> Colors.duotone(Colors.rgb(0x2E2B25), Colors.rgb(0xF1EBDA))
        IconStyle.REAL -> Colors.duotone(Colors.rgb(0x3A2C08), Colors.rgb(0xFFE9A8))
        IconStyle.BRASA -> Colors.duotone(Colors.rgb(0x4A1205), Colors.rgb(0xFFD08A))
        IconStyle.FLORESTA, IconStyle.ORIGINAL -> null
    }
}

/** Símbolos próprios que podem substituir o ícone de um aplicativo específico. */
enum class Glyph(val label: String) {
    CRISTAL("Cristal"), FOLHA("Folha"), CHAMA("Chama"), GOTA("Gota"),
    MONTANHA("Montanha"), ESTRELA("Estrela"), LUA("Lua"), SOL("Sol");

    companion object {
        fun from(name: String?): Glyph? = entries.firstOrNull { it.name == name }
    }

    fun draw(p: Painter, size: Float, color: Int, background: Int) {
        val c = size / 2f
        fun pts(vararg v: Float) = FloatArray(v.size) { v[it] * size }
        when (this) {
            CRISTAL -> {
                p.polygon(pts(.5f, .2f, .68f, .4f, .5f, .8f, .32f, .4f), color)
                p.polyline(pts(.32f, .4f, .68f, .4f), size / 40f, background, false)
            }
            FOLHA -> {
                p.polygon(pts(.5f, .2f, .68f, .34f, .72f, .52f, .62f, .68f, .5f, .72f, .38f, .68f, .28f, .52f, .32f, .34f), color)
                p.polyline(pts(.5f, .3f, .5f, .82f), size / 32f, background, false)
            }
            CHAMA -> p.polygon(pts(.52f, .18f, .6f, .36f, .72f, .48f, .68f, .68f, .5f, .78f, .32f, .68f, .29f, .5f, .4f, .36f, .43f, .5f), color)
            GOTA -> {
                p.circle(c, size * .6f, size * .17f, color)
                p.polygon(pts(.5f, .2f, .66f, .56f, .34f, .56f), color)
            }
            MONTANHA -> p.polygon(pts(.18f, .72f, .4f, .34f, .5f, .5f, .62f, .26f, .84f, .72f), color)
            ESTRELA -> {
                val s = FloatArray(20)
                for (i in 0 until 10) {
                    val r = size * if (i % 2 == 0) 0.31f else 0.13f
                    val a = (-90 + i * 36) * PI / 180
                    s[i * 2] = c + (r * cos(a)).toFloat()
                    s[i * 2 + 1] = c + (r * sin(a)).toFloat()
                }
                p.polygon(s, color)
            }
            LUA -> {
                p.circle(c, c, size * .27f, color)
                p.circle(size * .62f, size * .42f, size * .23f, background)
            }
            SOL -> {
                p.circle(c, c, size * .15f, color)
                for (i in 0 until 8) {
                    val a = i * PI / 4
                    p.polyline(
                        floatArrayOf(
                            c + (size * .21f * cos(a)).toFloat(), c + (size * .21f * sin(a)).toFloat(),
                            c + (size * .31f * cos(a)).toFloat(), c + (size * .31f * sin(a)).toFloat()
                        ), size / 24f, color, false
                    )
                }
            }
        }
    }
}
