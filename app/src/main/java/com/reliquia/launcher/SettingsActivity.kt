package com.reliquia.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.IconArt
import com.reliquia.launcher.core.IconStyle
import com.reliquia.launcher.core.Wallpaper
import com.reliquia.launcher.widgets.Widgets

class SettingsActivity : Activity() {
    companion object {
        const val EXTRA_SECTION = "section"
        private const val PICK_PHOTO = 1
        private const val ROLE = 2
    }

    private lateinit var prefs: Prefs
    private lateinit var scroll: ScrollView
    private lateinit var column: LinearLayout
    private val anchors = HashMap<String, View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        scroll = ScrollView(this)
        scroll.setBackgroundColor(Colors.rgb(0x081721))
        scroll.fitsSystemWindows = true
        column = LinearLayout(this)
        column.orientation = LinearLayout.VERTICAL
        column.setPadding(dp(16), dp(16), dp(16), dp(32))
        scroll.addView(column)
        setContentView(scroll)
        build()
        val section = intent.getStringExtra(EXTRA_SECTION)
        scroll.post { anchors[section]?.let { scroll.scrollTo(0, it.top) } }
    }

    private fun rebuild() {
        val y = scroll.scrollY
        build()
        scroll.post { scroll.scrollTo(0, y) }
    }

    private fun heading(id: String, text: String) {
        val view = label(text, 18f, prefs.accent)
        view.setPadding(0, dp(24), 0, dp(10))
        column.addView(view)
        anchors[id] = view
    }

    private fun button(text: String, action: () -> Unit) {
        val view = Button(this)
        view.text = text
        view.isAllCaps = false
        view.typeface = Fonts.text(this)
        view.setTextColor(Colors.rgb(0xEAF6F8))
        view.background = panel(Colors.rgb(0x10293A), prefs.accent, 14)
        view.setOnClickListener { action() }
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(8)
        column.addView(view, params)
    }

    private fun toggle(text: String, value: Boolean, set: (Boolean) -> Unit) {
        val view = Switch(this)
        view.text = text
        view.isChecked = value
        view.textSize = 15f
        view.typeface = Fonts.text(this)
        view.setTextColor(Colors.rgb(0xEAF6F8))
        view.setPadding(0, dp(10), 0, dp(10))
        view.setOnCheckedChangeListener { _, checked -> set(checked) }
        column.addView(view)
    }

    private fun slider(name: String, min: Int, max: Int, value: Int, set: (Int) -> Unit) {
        val text: TextView = label("$name: $value", 14f)
        column.addView(text)
        val bar = SeekBar(this)
        bar.max = max - min
        bar.progress = value - min
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                text.text = "$name: ${progress + min}"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = set(seekBar.progress + min)
        })
        column.addView(bar, LinearLayout.LayoutParams(-1, dp(40)))
    }

    private fun strip(cards: List<View>) {
        val scroller = HorizontalScrollView(this)
        val row = LinearLayout(this)
        cards.forEach {
            val params = LinearLayout.LayoutParams(-2, -2)
            params.rightMargin = dp(10)
            row.addView(it, params)
        }
        scroller.addView(row)
        column.addView(scroller)
    }

    private fun card(art: View, w: Int, h: Int, name: String, selected: Boolean, action: () -> Unit): View {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.gravity = Gravity.CENTER_HORIZONTAL
        box.setPadding(dp(6), dp(6), dp(6), dp(6))
        box.background = panel(Colors.rgb(0x0C2130), if (selected) prefs.accent else 0, 12)
        box.addView(art, LinearLayout.LayoutParams(dp(w), dp(h)))
        val text = label(if (selected) "✓ $name" else name, 11f)
        text.gravity = Gravity.CENTER
        box.addView(text, LinearLayout.LayoutParams(dp(maxOf(w, 76)), -2))
        box.setOnClickListener { action() }
        return box
    }

    private fun build() {
        column.removeAllViews()
        anchors.clear()
        column.addView(label("Relíquia Launcher", 26f, prefs.accent))

        heading("home", "Tela inicial")
        button("Definir como launcher padrão") { requestHome() }
        slider("Colunas", 3, 5, prefs.columns) { prefs.columns = it }
        slider("Linhas", 2, 6, prefs.rows) { prefs.rows = it }
        slider("Tamanho dos ícones", 40, 68, prefs.iconDp) { prefs.iconDp = it }
        toggle("Nomes dos aplicativos", prefs.showLabels) { prefs.showLabels = it }
        toggle("Relógio, calendário e bateria na tela", prefs.showWidgets) { prefs.showWidgets = it }
        toggle("Animações e transições", prefs.animations) { prefs.animations = it }
        toggle("Vaga-lumes (gasta um pouco mais de bateria)", prefs.particles) { prefs.particles = it }

        heading("icons", "Estilo dos ícones")
        val sample = getDrawable(android.R.drawable.ic_menu_camera)
        val repository = (application as LauncherApp).repository
        strip(IconStyle.entries.map { style ->
            val app = repository.apps.firstOrNull()
            val source = app?.info?.getIcon(0) ?: sample!!
            val bitmap = repository.render(source, style, null, prefs.accent, dp(64))
            val image = android.widget.ImageView(this)
            image.setImageBitmap(bitmap)
            card(image, 64, 64, style.label, prefs.iconStyle == style) { prefs.iconStyle = style; rebuild() }
        })
        column.addView(label("Para mudar o ícone de um app específico, toque e segure nele.", 12f, Colors.rgb(0x9FC3CC)))

        heading("wallpaper", "Paisagens")
        strip(Wallpaper.entries.map { scene ->
            val art = ArtView(this) { p, w, h -> scene.draw(p, w, h, prefs.accent) }
            val selected = prefs.photoUri == null && prefs.wallpaper == scene
            card(art, 80, 178, scene.label, selected) { prefs.wallpaper = scene; rebuild() }
        })
        button("Usar uma foto da galeria") { pickPhoto() }
        button("Aplicar na tela de bloqueio") {
            applyWallpaper(WallpaperManager.FLAG_LOCK, "Aplicado na tela de bloqueio")
        }
        button("Aplicar no início e no bloqueio") {
            applyWallpaper(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK, "Papel de parede aplicado")
        }

        heading("font", "Fonte das letras")
        FontChoice.entries.forEach { choice ->
            button(if (prefs.font == choice) "✓ ${choice.label}" else choice.label) {
                prefs.font = choice
                rebuild()
            }
        }

        heading("colors", "Cor de destaque")
        strip(Colors.accents.map { (name, color) ->
            val art = ArtView(this) { p, w, h -> p.circle(w / 2, h / 2, w * .42f, color) }
            card(art, 48, 48, name, prefs.accent == color) { prefs.accent = color; rebuild() }
        })
        val hsv = FloatArray(3)
        Color.colorToHSV(prefs.accent, hsv)
        slider("Matiz personalizado", 0, 359, hsv[0].toInt()) {
            prefs.accent = Color.HSVToColor(floatArrayOf(it.toFloat(), 0.65f, 1f))
            rebuild()
        }

        heading("widgets", "Widgets do Android")
        column.addView(label("Também funcionam em outros launchers: segure um espaço vazio e escolha Widgets > Relíquia Launcher.", 13f))

        heading("reset", "Restaurar")
        button("Restaurar tudo ao padrão") {
            AlertDialog.Builder(this)
                .setMessage("Apagar atalhos, ícones escolhidos e preferências?")
                .setPositiveButton("Restaurar") { _, _ ->
                    prefs.reset()
                    repository.reload()
                    rebuild()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    override fun onPause() {
        super.onPause()
        Widgets.updateAll(this)
    }

    override fun finish() {
        super.finish()
        if (prefs.animations) {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.rune_in, R.anim.rune_out)
        }
    }

    private fun requestHome() {
        if (Build.VERSION.SDK_INT >= 29) {
            val roles = getSystemService(RoleManager::class.java)
            if (roles.isRoleHeld(RoleManager.ROLE_HOME)) {
                toast("Já é o launcher padrão")
                return
            }
            if (roles.isRoleAvailable(RoleManager.ROLE_HOME)) {
                @Suppress("DEPRECATION")
                startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), ROLE)
                return
            }
        }
        openHomeSettings()
    }

    private fun openHomeSettings() {
        try {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun pickPhoto() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("image/*")
        @Suppress("DEPRECATION")
        startActivityForResult(intent, PICK_PHOTO)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ROLE && resultCode != RESULT_OK) openHomeSettings()
        val uri = data?.data
        if (requestCode == PICK_PHOTO && resultCode == RESULT_OK && uri != null) {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            prefs.photoUri = uri.toString()
            rebuild()
        }
    }

    private fun applyWallpaper(target: Int, success: String) {
        val bounds = windowManager.maximumWindowMetrics.bounds
        val context = applicationContext
        toast("Aplicando…")
        Thread {
            val ok = try {
                val bitmap = Scenery.render(context, bounds.width(), bounds.height())
                WallpaperManager.getInstance(context).setBitmap(
                    bitmap, null, true, target)
                true
            } catch (e: Exception) {
                false
            }
            runOnUiThread { toast(if (ok) success else "O sistema não permitiu a troca") }
        }.start()
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
}
