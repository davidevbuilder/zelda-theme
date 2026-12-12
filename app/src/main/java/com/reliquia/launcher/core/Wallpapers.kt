package com.reliquia.launcher.core

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Paisagens originais geradas por código, nítidas em qualquer resolução. */
enum class Wallpaper(val label: String) {
    PICOS("Alvorada nos Picos"),
    FLORESTA("Floresta dos Sussurros"),
    RUINAS("Ruínas ao Crepúsculo"),
    NOITE("Noite das Runas"),
    DUNAS("Dunas Esquecidas");

    companion object {
        fun from(name: String?): Wallpaper = entries.firstOrNull { it.name == name } ?: NOITE
    }

    fun draw(p: Painter, w: Float, h: Float, accent: Int) {
        val rnd = Random(ordinal * 97 + 11)
        when (this) {
            PICOS -> {
                p.gradientRect(0f, 0f, w, h, Colors.rgb(0x274B7A), Colors.rgb(0xF6C58E))
                p.glow(w * .68f, h * .42f, w * .55f, Colors.argb(200, 255, 225, 160))
                p.circle(w * .68f, h * .42f, w * .09f, Colors.rgb(0xFFF1CC))
                ridge(p, rnd, w, h, .54f, .13f, 7, Colors.rgb(0x8A8FB0))
                ridge(p, rnd, w, h, .64f, .11f, 8, Colors.rgb(0x5A6488))
                ridge(p, rnd, w, h, .75f, .09f, 9, Colors.rgb(0x33405C))
                ridge(p, rnd, w, h, .87f, .05f, 10, Colors.rgb(0x1B2536))
            }
            FLORESTA -> {
                p.gradientRect(0f, 0f, w, h, Colors.rgb(0x0E2F33), Colors.rgb(0x6FAE7A))
                p.glow(w * .5f, h * .38f, w * .7f, Colors.argb(120, 220, 255, 190))
                trees(p, rnd, w, h, .60f, .14f, Colors.rgb(0x2F6B52))
                trees(p, rnd, w, h, .74f, .18f, Colors.rgb(0x1D4A3A))
                trees(p, rnd, w, h, .92f, .24f, Colors.rgb(0x0C2620))
                p.gradientRect(0f, h * .92f, w, h * .08f, Colors.rgb(0x0C2620), Colors.rgb(0x07150F))
                repeat(45) {
                    val x = rnd.nextFloat() * w
                    val y = h * (.35f + rnd.nextFloat() * .6f)
                    p.glow(x, y, w * .018f, Colors.argb(220, 240, 255, 140))
                }
            }
            RUINAS -> {
                p.gradientRect(0f, 0f, w, h, Colors.rgb(0x2B1B4A), Colors.rgb(0xE8805A))
                p.glow(w * .3f, h * .6f, w * .7f, Colors.argb(150, 255, 170, 90))
                ridge(p, rnd, w, h, .68f, .06f, 8, Colors.rgb(0x5B3453))
                val stone = Colors.rgb(0x2A1A30)
                for ((i, x) in floatArrayOf(.08f, .27f, .62f, .84f).withIndex()) {
                    val top = h * floatArrayOf(.52f, .46f, .58f, .50f)[i]
                    p.roundRect(w * x, top, w * .09f, h * .84f - top, w * .008f, stone)
                    p.roundRect(w * (x - .015f), top, w * .12f, h * .018f, w * .006f, stone)
                }
                p.arc(w * .225f, h * .52f, w * .11f, w * .045f, 180f, 180f, stone)
                ridge(p, rnd, w, h, .84f, .035f, 11, Colors.rgb(0x190F20))
            }
            NOITE -> {
                p.gradientRect(0f, 0f, w, h, Colors.rgb(0x050914), Colors.rgb(0x143047))
                repeat(170) {
                    p.circle(rnd.nextFloat() * w, rnd.nextFloat() * h * .7f, w * (.0012f + rnd.nextFloat() * .0028f),
                        Colors.argb(90 + rnd.nextInt(160), 220, 235, 255))
                }
                val cx = w * .5f
                val cy = h * .44f
                p.glow(cx, cy, w * .62f, Colors.alpha(accent, 85))
                p.ring(cx, cy, w * .33f, w * .006f, Colors.alpha(accent, 170))
                p.ring(cx, cy, w * .27f, w * .002f, Colors.alpha(accent, 110))
                for (i in 0 until 24) {
                    val a = 2 * PI * i / 24
                    val r1 = w * .345f
                    val r2 = w * if (i % 3 == 0) .39f else .365f
                    p.polyline(floatArrayOf(cx + (r1 * cos(a)).toFloat(), cy + (r1 * sin(a)).toFloat(),
                        cx + (r2 * cos(a)).toFloat(), cy + (r2 * sin(a)).toFloat()), w * .005f, Colors.alpha(accent, 150), false)
                }
                p.polygon(floatArrayOf(cx, cy - w * .2f, cx + w * .09f, cy, cx, cy + w * .24f, cx - w * .09f, cy), Colors.rgb(0x0B1C2B))
                p.polyline(floatArrayOf(cx, cy - w * .2f, cx + w * .09f, cy, cx, cy + w * .24f, cx - w * .09f, cy), w * .007f, accent, true)
                p.polyline(floatArrayOf(cx, cy - w * .2f, cx, cy + w * .24f), w * .003f, Colors.alpha(accent, 140), false)
                ridge(p, rnd, w, h, .80f, .08f, 8, Colors.rgb(0x0D2030))
                ridge(p, rnd, w, h, .90f, .04f, 10, Colors.rgb(0x060F18))
            }
            DUNAS -> {
                p.gradientRect(0f, 0f, w, h, Colors.rgb(0x3E7CA6), Colors.rgb(0xFBE3B0))
                p.circle(w * .25f, h * .2f, w * .11f, Colors.rgb(0xFFF6DA))
                p.polygon(floatArrayOf(w * .66f, h * .34f, w * .72f, h * .39f, w * .76f, h * .68f, w * .60f, h * .68f), Colors.rgb(0x7A5A48))
                p.glow(w * .68f, h * .43f, w * .08f, Colors.alpha(accent, 220))
                dune(p, w, h, .62f, .05f, 0f, Colors.rgb(0xD9A866))
                dune(p, w, h, .73f, .06f, 2.2f, Colors.rgb(0xC08A4E))
                dune(p, w, h, .85f, .05f, 4.1f, Colors.rgb(0x8F5F37))
            }
        }
    }

    private fun ridge(p: Painter, rnd: Random, w: Float, h: Float, base: Float, amp: Float, peaks: Int, color: Int) {
        val pts = FloatArray((peaks + 1) * 2 + 4)
        for (i in 0..peaks) {
            pts[i * 2] = w * i / peaks
            val offset = if (i % 2 == 0) rnd.nextFloat() * .35f else -(.4f + rnd.nextFloat() * .6f)
            pts[i * 2 + 1] = h * (base + amp * offset)
        }
        val n = (peaks + 1) * 2
        pts[n] = w; pts[n + 1] = h; pts[n + 2] = 0f; pts[n + 3] = h
        p.polygon(pts, color)
    }

    private fun trees(p: Painter, rnd: Random, w: Float, h: Float, base: Float, height: Float, color: Int) {
        var x = -w * .05f
        while (x < w * 1.05f) {
            val th = h * height * (.65f + rnd.nextFloat() * .55f)
            val tw = w * (.11f + rnd.nextFloat() * .08f)
            val foot = h * base
            for (tier in 0 until 3) {
                val bottom = foot - th * tier * .25f
                val half = tw * (.5f - tier * .11f)
                p.polygon(floatArrayOf(x - half, bottom, x, bottom - th * .5f, x + half, bottom), color)
            }
            x += tw * .55f
        }
        p.gradientRect(0f, h * base - 1f, w, h * (1f - base) + 1f, color, color)
    }

    private fun dune(p: Painter, w: Float, h: Float, base: Float, amp: Float, phase: Float, color: Int) {
        val steps = 24
        val pts = FloatArray((steps + 1) * 2 + 4)
        for (i in 0..steps) {
            pts[i * 2] = w * i / steps
            pts[i * 2 + 1] = h * (base + amp * sin(i * .32f + phase))
        }
        val n = (steps + 1) * 2
        pts[n] = w; pts[n + 1] = h; pts[n + 2] = 0f; pts[n + 3] = h
        p.polygon(pts, color)
    }
}
