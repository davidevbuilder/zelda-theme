package com.reliquia.launcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import com.reliquia.launcher.core.Colors
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/** Detecta deslizes verticais sem atrapalhar toques e a paginação horizontal. */
class SwipeLayout(context: Context) : FrameLayout(context) {
    var onSwipeUp: () -> Unit = {}
    var onSwipeDown: () -> Unit = {}
    var onLongPressEmpty: () -> Unit = {}
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private val slop = ViewConfiguration.get(context).scaledTouchSlop
    private val longPress = Runnable { moved = true; onLongPressEmpty() }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> { downX = ev.x; downY = ev.y; moved = false }
            MotionEvent.ACTION_MOVE -> {
                val dy = abs(ev.y - downY)
                if (dy > slop * 3 && dy > abs(ev.x - downX) * 1.5f) return true
            }
        }
        return false
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = ev.x; downY = ev.y; moved = false
                postDelayed(longPress, ViewConfiguration.getLongPressTimeout().toLong())
            }
            MotionEvent.ACTION_MOVE ->
                if (abs(ev.x - downX) > slop || abs(ev.y - downY) > slop) removeCallbacks(longPress)
            MotionEvent.ACTION_UP -> {
                removeCallbacks(longPress)
                val dy = ev.y - downY
                if (!moved && abs(dy) > slop * 4 && abs(dy) > abs(ev.x - downX)) {
                    if (dy < 0) onSwipeUp() else onSwipeDown()
                }
            }
            MotionEvent.ACTION_CANCEL -> removeCallbacks(longPress)
        }
        return true
    }
}

/** Paginação horizontal com encaixe. */
class PagerView(context: Context) : HorizontalScrollView(context) {
    private val strip = LinearLayout(context)
    var page = 0
        private set
    var onPageChanged: (Int) -> Unit = {}
    private var downX = 0f
    private var startScroll = 0

    init {
        isHorizontalScrollBarEnabled = false
        overScrollMode = View.OVER_SCROLL_NEVER
        addView(strip, FrameLayout.LayoutParams(-2, -1))
    }

    fun setPages(pages: List<View>) {
        strip.removeAllViews()
        for (view in pages) strip.addView(view, LinearLayout.LayoutParams(width, -1))
        page = page.coerceIn(0, maxOf(0, pages.size - 1))
        onPageChanged(page)
        post { scrollTo(page * width, 0) }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) { downX = ev.x; startScroll = scrollX }
        return super.onInterceptTouchEvent(ev)
    }

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) { downX = ev.x; startScroll = scrollX }
        if (ev.actionMasked == MotionEvent.ACTION_UP || ev.actionMasked == MotionEvent.ACTION_CANCEL) {
            val cancel = MotionEvent.obtain(ev)
            cancel.action = MotionEvent.ACTION_CANCEL
            super.onTouchEvent(cancel)
            cancel.recycle()
            val w = maxOf(1, width)
            val delta = ev.x - downX
            var target = (startScroll + w / 2) / w
            if (delta < -w * 0.18f) target++ else if (delta > w * 0.18f) target--
            page = target.coerceIn(0, maxOf(0, strip.childCount - 1))
            smoothScrollTo(page * w, 0)
            onPageChanged(page)
            return true
        }
        return super.onTouchEvent(ev)
    }
}

/** Vaga-lumes animados; param quando a tela não está visível. */
class FirefliesView(context: Context) : View(context) {
    private val random = Random(7)
    private val seeds = Array(22) { floatArrayOf(random.nextFloat(), random.nextFloat(), random.nextFloat() * 6.28f) }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var glow: RadialGradient? = null
    var running = false
        set(value) {
            field = value
            visibility = if (value) VISIBLE else GONE
            if (value) invalidate()
        }
    var tint = Colors.rgb(0x45E0E8)
        set(value) { field = value; glow = null }

    override fun onDraw(canvas: Canvas) {
        if (!running) return
        val radius = context.dp(7).toFloat()
        val shader = glow ?: RadialGradient(0f, 0f, radius, tint, tint and 0x00FFFFFF, Shader.TileMode.CLAMP)
            .also { glow = it }
        paint.shader = shader
        val time = android.os.SystemClock.uptimeMillis() / 4000f
        for (s in seeds) {
            val x = s[0] * width + sin(time + s[2]) * context.dp(18)
            var y = (s[1] - time * 0.04f) % 1f
            if (y < 0) y += 1f
            paint.alpha = (110 + 100 * sin(time * 3 + s[2])).toInt()
            canvas.save()
            canvas.translate(x, y * height)
            canvas.drawCircle(0f, 0f, radius, paint)
            canvas.restore()
        }
        postInvalidateDelayed(40)
    }
}
