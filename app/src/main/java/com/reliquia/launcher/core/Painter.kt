package com.reliquia.launcher.core

/** Superfície de desenho independente do Android. Cores em ARGB, medidas em pixels. */
interface Painter {
    fun gradientRect(x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int)
    fun roundRect(x: Float, y: Float, w: Float, h: Float, radius: Float, color: Int)
    fun circle(cx: Float, cy: Float, r: Float, color: Int)
    fun ring(cx: Float, cy: Float, r: Float, stroke: Float, color: Int)
    fun arc(cx: Float, cy: Float, r: Float, stroke: Float, startDeg: Float, sweepDeg: Float, color: Int)
    fun polygon(points: FloatArray, color: Int)
    fun polyline(points: FloatArray, stroke: Float, color: Int, closed: Boolean)
    fun glow(cx: Float, cy: Float, r: Float, color: Int)
    /** Texto centralizado em cx, com a linha de base em y. */
    fun text(value: String, cx: Float, y: Float, size: Float, color: Int, bold: Boolean)
}
