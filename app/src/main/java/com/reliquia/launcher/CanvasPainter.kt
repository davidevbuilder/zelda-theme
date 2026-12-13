package com.reliquia.launcher

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.reliquia.launcher.core.Painter

class CanvasPainter(private val canvas: Canvas, private val fontContext: android.content.Context? = null) : Painter {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun fill(color: Int): Paint = paint.apply {
        shader = null
        style = Paint.Style.FILL
        this.color = color
    }

    private fun line(color: Int, width: Float): Paint = paint.apply {
        shader = null
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeCap = Paint.Cap.BUTT
        strokeJoin = Paint.Join.ROUND
        this.color = color
    }

    override fun gradientRect(x: Float, y: Float, w: Float, h: Float, top: Int, bottom: Int) {
        val p = fill(-1)
        p.shader = LinearGradient(x, y, x, y + h, top, bottom, Shader.TileMode.CLAMP)
        canvas.drawRect(x, y, x + w, y + h, p)
    }

    override fun roundRect(x: Float, y: Float, w: Float, h: Float, radius: Float, color: Int) {
        canvas.drawRoundRect(RectF(x, y, x + w, y + h), radius, radius, fill(color))
    }

    override fun circle(cx: Float, cy: Float, r: Float, color: Int) {
        canvas.drawCircle(cx, cy, r, fill(color))
    }

    override fun ring(cx: Float, cy: Float, r: Float, stroke: Float, color: Int) {
        canvas.drawCircle(cx, cy, r, line(color, stroke))
    }

    override fun arc(cx: Float, cy: Float, r: Float, stroke: Float, startDeg: Float, sweepDeg: Float, color: Int) {
        canvas.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), startDeg, sweepDeg, false, line(color, stroke))
    }

    private fun path(points: FloatArray, closed: Boolean): Path {
        val path = Path()
        path.moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) path.lineTo(points[i], points[i + 1])
        if (closed) path.close()
        return path
    }

    override fun polygon(points: FloatArray, color: Int) {
        canvas.drawPath(path(points, true), fill(color))
    }

    override fun polyline(points: FloatArray, stroke: Float, color: Int, closed: Boolean) {
        val p = line(color, stroke)
        p.strokeCap = Paint.Cap.ROUND
        canvas.drawPath(path(points, closed), p)
    }

    override fun glow(cx: Float, cy: Float, r: Float, color: Int) {
        if (r <= 0f) return
        val p = fill(-1)
        p.shader = RadialGradient(cx, cy, r, color, color and 0x00FFFFFF, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r, p)
    }

    override fun text(value: String, cx: Float, y: Float, size: Float, color: Int, bold: Boolean) {
        val p = fill(color)
        p.textSize = size
        p.textAlign = Paint.Align.CENTER
        val context = fontContext
        p.typeface = when {
            context == null -> if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            bold -> Fonts.title(context)
            else -> Fonts.text(context)
        }
        canvas.drawText(value, cx, y, p)
    }
}
