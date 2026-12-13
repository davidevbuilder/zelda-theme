package com.reliquia.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.Painter

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

fun Context.label(text: String, sp: Float, color: Int = Colors.rgb(0xEAF6F8)): TextView {
    val view = TextView(this)
    view.text = text
    view.textSize = sp
    view.typeface = if (sp >= 18f) Fonts.title(this) else Fonts.text(this)
    view.setTextColor(color)
    return view
}

fun Context.panel(fill: Int, stroke: Int, radiusDp: Int): GradientDrawable {
    val d = GradientDrawable()
    d.setColor(fill)
    d.cornerRadius = dp(radiusDp).toFloat()
    d.setStroke(dp(1), stroke)
    return d
}

/** View que desenha a arte do núcleo (widgets, miniaturas). */
class ArtView(context: Context, private val art: (Painter, Float, Float) -> Unit) : View(context) {
    override fun onDraw(canvas: Canvas) {
        art(CanvasPainter(canvas, context), width.toFloat(), height.toFloat())
    }
}

/** Encolhe levemente ao toque. */
fun View.pressEffect(enabled: Boolean) {
    if (!enabled) return
    setOnTouchListener { v, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).start()
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
        }
        false
    }
}

fun Context.appTile(bitmap: Bitmap?, title: String?, iconDp: Int): LinearLayout {
    val tile = LinearLayout(this)
    tile.orientation = LinearLayout.VERTICAL
    tile.gravity = Gravity.CENTER
    val image = ImageView(this)
    image.setImageBitmap(bitmap)
    tile.addView(image, LinearLayout.LayoutParams(dp(iconDp), dp(iconDp)))
    if (title != null) {
        val text = label(title, 11f)
        text.maxLines = 1
        text.ellipsize = android.text.TextUtils.TruncateAt.END
        text.gravity = Gravity.CENTER
        text.setShadowLayer(4f, 0f, 1f, Colors.rgb(0x000000))
        tile.addView(text, LinearLayout.LayoutParams(-1, -2))
    }
    return tile
}

object Scenery {
    fun render(context: Context, width: Int, height: Int): Bitmap {
        val prefs = Prefs(context)
        val uri = prefs.photoUri
        val chosen = if (uri != null) photo(context, Uri.parse(uri), width, height) else null
        if (chosen != null) return chosen
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        prefs.wallpaper.draw(CanvasPainter(Canvas(bitmap)), width.toFloat(), height.toFloat(), prefs.accent)
        return bitmap
    }

    /** Carrega uma foto reduzida e recortada no centro. null se não estiver mais acessível. */
    private fun photo(context: Context, uri: Uri, width: Int, height: Int): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= width && bounds.outHeight / (sample * 2) >= height) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val source = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        if (source == null) null else {
            val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val scale = maxOf(width.toFloat() / source.width, height.toFloat() / source.height)
            val matrix = android.graphics.Matrix()
            matrix.setScale(scale, scale)
            matrix.postTranslate((width - source.width * scale) / 2f, (height - source.height * scale) / 2f)
            Canvas(out).drawBitmap(source, matrix, android.graphics.Paint(android.graphics.Paint.FILTER_BITMAP_FLAG))
            out
        }
    } catch (e: Exception) {
        null
    }
}
