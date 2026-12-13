package com.reliquia.launcher

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.Toast
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.Glyph
import com.reliquia.launcher.core.IconArt
import com.reliquia.launcher.core.IconStyle

/** Menu "Tábua Rúnica": atalhos do launcher e do sistema em uma grade luminosa. */
class RuneMenu(
    context: Context,
    private val onApps: () -> Unit,
    private val onSection: (String) -> Unit,
    private val onClose: () -> Unit
) : FrameLayout(context) {
    private val camera = context.getSystemService(CameraManager::class.java)
    private var torchId: String? = null
    private var torchOn = false
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchId) torchOn = enabled
        }
    }

    init {
        isClickable = true
        torchId = try {
            camera.cameraIdList.firstOrNull {
                camera.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        camera.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
    }

    override fun onDetachedFromWindow() {
        camera.unregisterTorchCallback(torchCallback)
        super.onDetachedFromWindow()
    }

    fun open(accent: Int, animated: Boolean, topInset: Int, bottomInset: Int) {
        removeAllViews()
        setBackgroundColor(Colors.argb(238, 5, 14, 22))
        setPadding(context.dp(20), topInset + context.dp(16), context.dp(20), bottomInset + context.dp(12))

        val column = LinearLayout(context)
        column.orientation = LinearLayout.VERTICAL
        column.gravity = Gravity.CENTER_HORIZONTAL

        val title = context.label("TÁBUA RÚNICA", 22f, accent)
        title.letterSpacing = 0.2f
        column.addView(title)
        val clock = TextClock(context)
        clock.typeface = Fonts.text(context)
        clock.format24Hour = "EEE, d MMM • HH:mm"
        clock.format12Hour = "EEE, d MMM • h:mm a"
        clock.setTextColor(Colors.rgb(0x9FC3CC))
        column.addView(clock, LinearLayout.LayoutParams(-2, -2))
        val battery = BatteryState.current(context)
        column.addView(context.label("Energia ${battery.level}%" + if (battery.charging) " • carregando" else "", 13f, Colors.rgb(0x9FC3CC)))

        val grid = GridLayout(context)
        grid.columnCount = 3
        val items = listOf<Triple<String, Glyph, () -> Unit>>(
            Triple("Aplicativos", Glyph.CRISTAL) { onApps() },
            Triple("Paisagens", Glyph.MONTANHA) { onSection("wallpaper") },
            Triple("Ícones", Glyph.ESTRELA) { onSection("icons") },
            Triple("Cores", Glyph.GOTA) { onSection("colors") },
            Triple("Ajustes do launcher", Glyph.SOL) { onSection("home") },
            Triple("Lanterna", Glyph.CHAMA) { toggleTorch() },
            Triple("Wi-Fi", Glyph.FOLHA) { system(Settings.ACTION_WIFI_SETTINGS) },
            Triple("Bluetooth", Glyph.LUA) { system(Settings.ACTION_BLUETOOTH_SETTINGS) },
            Triple("Android", Glyph.CRISTAL) { system(Settings.ACTION_SETTINGS) }
        )
        items.forEachIndexed { index, (name, glyph, action) ->
            val art = ArtView(context) { painter, w, _ ->
                IconArt.drawBase(painter, IconStyle.RUNA, w, accent)
                glyph.draw(painter, w, accent, Colors.rgb(0x0E1B24))
            }
            val cell = LinearLayout(context)
            cell.orientation = LinearLayout.VERTICAL
            cell.gravity = Gravity.CENTER_HORIZONTAL
            cell.addView(art, LinearLayout.LayoutParams(context.dp(68), context.dp(68)))
            val text = context.label(name, 12f)
            text.gravity = Gravity.CENTER
            cell.addView(text, LinearLayout.LayoutParams(context.dp(96), -2))
            cell.setOnClickListener { action() }
            cell.pressEffect(animated)
            val params = GridLayout.LayoutParams()
            params.setMargins(context.dp(6), context.dp(9), context.dp(6), context.dp(9))
            grid.addView(cell, params)
            if (animated) {
                cell.alpha = 0f
                cell.scaleX = 0.4f
                cell.scaleY = 0.4f
                cell.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(index * 35L).setDuration(220).start()
            }
        }
        val gridParams = LinearLayout.LayoutParams(-2, -2)
        gridParams.topMargin = context.dp(18)
        column.addView(grid, gridParams)

        val close = context.label("▼  Fechar", 15f, accent)
        close.setPadding(context.dp(24), context.dp(12), context.dp(24), context.dp(12))
        close.background = context.panel(0, accent, 24)
        close.setOnClickListener { onClose() }
        val closeParams = LinearLayout.LayoutParams(-2, -2)
        closeParams.topMargin = context.dp(20)
        column.addView(close, closeParams)

        val scroll = android.widget.ScrollView(context)
        scroll.addView(column, ViewGroup.LayoutParams(-1, -2))
        addView(scroll, FrameLayout.LayoutParams(-1, -1))
        visibility = View.VISIBLE
        if (animated) {
            alpha = 0f
            animate().alpha(1f).setDuration(200).start()
        } else alpha = 1f
    }

    private fun system(action: String) {
        try {
            context.startActivity(Intent(action))
        } catch (e: Exception) {
            Toast.makeText(context, "Indisponível neste aparelho", Toast.LENGTH_SHORT).show()
        }
    }

    private fun toggleTorch() {
        val id = torchId ?: return
        try {
            camera.setTorchMode(id, !torchOn)
        } catch (e: Exception) {
            Toast.makeText(context, "A câmera está em uso", Toast.LENGTH_SHORT).show()
        }
    }
}
