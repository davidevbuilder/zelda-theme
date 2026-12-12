package com.reliquia.launcher.core

object Colors {
    fun argb(a: Int, r: Int, g: Int, b: Int): Int = (a shl 24) or (r shl 16) or (g shl 8) or b
    fun rgb(hex: Long): Int = (0xFF000000L or hex).toInt()
    fun alpha(color: Int, a: Int): Int = (color and 0x00FFFFFF) or (a.coerceIn(0, 255) shl 24)
    fun red(c: Int) = (c shr 16) and 0xFF
    fun green(c: Int) = (c shr 8) and 0xFF
    fun blue(c: Int) = c and 0xFF

    fun mix(a: Int, b: Int, t: Float): Int {
        val k = t.coerceIn(0f, 1f)
        fun lerp(x: Int, y: Int) = (x + (y - x) * k).toInt()
        return argb(255, lerp(red(a), red(b)), lerp(green(a), green(b)), lerp(blue(a), blue(b)))
    }

    /** Matriz 4x5 que converte a luminância de um ícone em um degradê entre duas cores. */
    fun duotone(dark: Int, light: Int): FloatArray {
        val m = FloatArray(20)
        val d = intArrayOf(red(dark), green(dark), blue(dark))
        val l = intArrayOf(red(light), green(light), blue(light))
        for (row in 0..2) {
            val span = (l[row] - d[row]) / 255f
            m[row * 5] = 0.299f * span
            m[row * 5 + 1] = 0.587f * span
            m[row * 5 + 2] = 0.114f * span
            m[row * 5 + 4] = d[row].toFloat()
        }
        m[18] = 1f
        return m
    }

    val accents = listOf(
        "Turquesa rúnico" to rgb(0x45E0E8),
        "Âmbar" to rgb(0xFFB547),
        "Musgo" to rgb(0x8BD66B),
        "Carmim" to rgb(0xFF6B6B),
        "Ametista" to rgb(0xB794FF),
        "Ouro antigo" to rgb(0xE3C770)
    )
}
