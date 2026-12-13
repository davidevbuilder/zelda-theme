package com.reliquia.launcher

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.provider.AlarmClock
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView
import android.widget.Toast
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.Glyph
import com.reliquia.launcher.core.IconArt
import com.reliquia.launcher.core.IconStyle
import com.reliquia.launcher.core.WidgetArt
import java.util.Calendar

class HomeActivity : Activity() {
    private lateinit var repository: AppRepository
    private lateinit var prefs: Prefs
    private lateinit var root: SwipeLayout
    private lateinit var backdrop: ImageView
    private lateinit var fireflies: FirefliesView
    private lateinit var content: LinearLayout
    private lateinit var widgets: LinearLayout
    private lateinit var pager: PagerView
    private lateinit var dots: LinearLayout
    private lateinit var dock: LinearLayout
    private lateinit var drawer: AppDrawer
    private lateinit var menu: RuneMenu
    private lateinit var welcome: WelcomeView
    private lateinit var activateButton: TextView
    private var welcomeSkipped = false

    private var drawnRevision = -1
    private var drawnDay = -1
    private var moving = -1
    private var topInset = 0
    private var bottomInset = 0
    private var batteryView: View? = null
    private var battery = BatteryState(0, false)
    private val appsListener: () -> Unit = { onAppsChanged() }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            battery = BatteryState.from(intent)
            batteryView?.invalidate()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = (application as LauncherApp).repository
        prefs = Prefs(this)
        buildViews()
        repository.listeners.add(appsListener)
        if (repository.apps.isNotEmpty()) onAppsChanged()
    }

    private fun buildViews() {
        window.setDecorFitsSystemWindows(false)
        root = SwipeLayout(this)
        backdrop = ImageView(this)
        backdrop.scaleType = ImageView.ScaleType.CENTER_CROP
        root.addView(backdrop, FrameLayout.LayoutParams(-1, -1))
        fireflies = FirefliesView(this)
        root.addView(fireflies, FrameLayout.LayoutParams(-1, -1))

        content = LinearLayout(this)
        content.orientation = LinearLayout.VERTICAL
        activateButton = label("Definir como principal", 15f, Colors.rgb(0x06141C))
        activateButton.gravity = Gravity.CENTER
        activateButton.setOnClickListener { DefaultHome.request(this) }
        activateButton.visibility = View.GONE
        val activateParams = LinearLayout.LayoutParams(-1, dp(44))
        activateParams.setMargins(dp(24), 0, dp(24), dp(4))
        content.addView(activateButton, activateParams)
        widgets = LinearLayout(this)
        widgets.orientation = LinearLayout.VERTICAL
        content.addView(widgets, LinearLayout.LayoutParams(-1, -2))
        pager = PagerView(this)
        pager.onPageChanged = { drawDots() }
        content.addView(pager, LinearLayout.LayoutParams(-1, 0, 1f))
        dots = LinearLayout(this)
        dots.gravity = Gravity.CENTER
        content.addView(dots, LinearLayout.LayoutParams(-1, dp(18)))
        dock = LinearLayout(this)
        dock.gravity = Gravity.CENTER_VERTICAL
        content.addView(dock, LinearLayout.LayoutParams(-1, -2))
        root.addView(content, FrameLayout.LayoutParams(-1, -1))

        drawer = AppDrawer(this, repository,
            onClick = { app, view -> open(app, view); closeOverlays() },
            onLongClick = { app -> appMenu(app, -1, false) },
            onClose = { closeOverlays() })
        drawer.visibility = View.GONE
        root.addView(drawer, FrameLayout.LayoutParams(-1, -1))
        menu = RuneMenu(this,
            onApps = { closeOverlays(); openDrawer() },
            onSection = { closeOverlays(); openSettings(it) },
            onClose = { closeOverlays() })
        menu.visibility = View.GONE
        root.addView(menu, FrameLayout.LayoutParams(-1, -1))

        welcome = WelcomeView(this,
            onActivate = { DefaultHome.request(this) },
            onSkip = { welcomeSkipped = true; updateActivation() })
        welcome.visibility = View.GONE
        root.addView(welcome, FrameLayout.LayoutParams(-1, -1))

        root.onSwipeUp = { if (!overlayOpen()) openDrawer() }
        root.onSwipeDown = { if (!overlayOpen()) openMenu() }
        root.onLongPressEmpty = { if (!overlayOpen()) openSettings("home") }

        root.setOnApplyWindowInsetsListener { _, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsets.Type.ime())
            topInset = bars.top
            bottomInset = bars.bottom
            content.setPadding(dp(8), bars.top + dp(6), dp(8), bars.bottom + dp(6))
            drawer.setPadding(0, bars.top, 0, maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        setContentView(root)
        // Reconstrói as páginas quando a área muda de tamanho.
        pager.addOnLayoutChangeListener { _, l, t, r, b, ol, ot, or, ob ->
            if (r - l != or - ol || b - t != ob - ot) pager.post { drawPages() }
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onStop() {
        unregisterReceiver(batteryReceiver)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        if (prefs.revision != drawnRevision || day != drawnDay) redraw()
        updateActivation()
    }

    /** Mostra a tela de boas-vindas ou o botão enquanto o launcher não for o principal. */
    private fun updateActivation() {
        val isDefault = DefaultHome.isDefault(this)
        activateButton.background = panel(prefs.accent, Colors.rgb(0xFFFFFF), 22)
        activateButton.visibility = if (isDefault) View.GONE else View.VISIBLE
        if (isDefault || welcomeSkipped) welcome.visibility = View.GONE
        else if (welcome.visibility != View.VISIBLE) {
            // Espera o primeiro layout para conhecer as margens das barras do sistema.
            welcome.visibility = View.VISIBLE
            welcome.post { welcome.show(prefs.accent, prefs.animations, topInset, bottomInset) }
        }
        fireflies.running = prefs.particles && prefs.animations && !overlayOpen()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DefaultHome.REQUEST && resultCode != RESULT_OK) DefaultHome.openSettings(this)
    }

    override fun onPause() {
        fireflies.running = false
        super.onPause()
    }

    override fun onDestroy() {
        repository.listeners.remove(appsListener)
        super.onDestroy()
    }

    /** Botão/gesto Início com o launcher já aberto. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        moving = -1
        closeOverlays()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (welcome.visibility == View.VISIBLE) { welcomeSkipped = true; updateActivation() }
        else if (overlayOpen()) closeOverlays() else if (moving >= 0) { moving = -1; drawPages() }
    }

    private fun onAppsChanged() {
        if (!prefs.dockInitialized) {
            prefs.dock = repository.defaultDock()
            prefs.dockInitialized = true
        }
        drawer.refresh()
        drawPages()
        drawDock()
    }

    private fun redraw() {
        drawnRevision = prefs.revision
        activateButton.typeface = Fonts.title(this)
        drawnDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        repository.clearIcons()
        fireflies.tint = prefs.accent
        val metrics = windowManager.currentWindowMetrics.bounds
        backdrop.setImageBitmap(Scenery.render(this, metrics.width(), metrics.height()))
        drawWidgets()
        drawer.refresh()
        drawPages()
        drawDock()
    }

    private fun drawWidgets() {
        widgets.removeAllViews()
        batteryView = null
        if (!prefs.showWidgets) return
        val accent = prefs.accent

        val clockBox = LinearLayout(this)
        clockBox.orientation = LinearLayout.VERTICAL
        clockBox.gravity = Gravity.CENTER
        val time = TextClock(this)
        time.format24Hour = "HH:mm"
        time.format12Hour = "h:mm"
        time.textSize = 52f
        time.typeface = Fonts.title(this)
        time.setTextColor(Colors.rgb(0xFFFFFF))
        time.setShadowLayer(18f, 0f, 0f, accent)
        clockBox.addView(time, LinearLayout.LayoutParams(-2, -2))
        val date = TextClock(this)
        date.format24Hour = "EEEE, d 'de' MMMM"
        date.format12Hour = "EEEE, d 'de' MMMM"
        date.textSize = 14f
        date.typeface = Fonts.text(this)
        date.setTextColor(Colors.rgb(0xFFFFFF))
        date.setShadowLayer(6f, 0f, 1f, Colors.rgb(0x000000))
        clockBox.addView(date, LinearLayout.LayoutParams(-2, -2))
        clockBox.setOnClickListener { safeStart(Intent(AlarmClock.ACTION_SHOW_ALARMS)) }
        widgets.addView(clockBox, LinearLayout.LayoutParams(-1, -2))

        val row = LinearLayout(this)
        row.gravity = Gravity.CENTER
        val now = Calendar.getInstance()
        val calendar = ArtView(this) { p, w, h ->
            WidgetArt.calendar(p, w, h, accent, now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH))
        }
        calendar.contentDescription = "Calendário"
        calendar.setOnClickListener {
            safeStart(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR))
        }
        row.addView(calendar, LinearLayout.LayoutParams(dp(132), dp(132)))
        val gauge = ArtView(this) { p, w, _ -> WidgetArt.battery(p, w, accent, battery.level, battery.charging) }
        gauge.contentDescription = "Bateria"
        gauge.setOnClickListener { safeStart(Intent(Intent.ACTION_POWER_USAGE_SUMMARY)) }
        val gaugeParams = LinearLayout.LayoutParams(dp(112), dp(112))
        gaugeParams.leftMargin = dp(24)
        row.addView(gauge, gaugeParams)
        batteryView = gauge
        val rowParams = LinearLayout.LayoutParams(-1, -2)
        rowParams.topMargin = dp(6)
        widgets.addView(row, rowParams)
    }

    private fun drawPages() {
        if (pager.width == 0 || pager.height == 0) return
        val model = prefs.home
        val columns = prefs.columns
        val tileHeight = dp(prefs.iconDp + if (prefs.showLabels) 26 else 12)
        // Em telas com pouca altura, reduz as linhas em vez de cortar ícones.
        val rows = prefs.rows.coerceAtMost(maxOf(1, pager.height / tileHeight))
        val perPage = columns * rows
        val pages = (0 until model.pageCount(perPage)).map { page ->
            val box = LinearLayout(this)
            box.orientation = LinearLayout.VERTICAL
            for (r in 0 until rows) {
                val line = LinearLayout(this)
                for (c in 0 until columns) {
                    line.addView(slot(model[page * perPage + r * columns + c], page * perPage + r * columns + c),
                        LinearLayout.LayoutParams(0, -1, 1f))
                }
                box.addView(line, LinearLayout.LayoutParams(-1, 0, 1f))
            }
            box as View
        }
        pager.setPages(pages)
        drawDots()
    }

    private fun slot(key: String?, index: Int): View {
        val app = key?.let { repository.find(it) }
        val view: View
        if (app != null) {
            view = appTile(repository.icon(app, dp(prefs.iconDp)), if (prefs.showLabels) app.label else null, prefs.iconDp)
            view.setOnClickListener { if (moving >= 0) drop(index) else open(app, it) }
            view.setOnLongClickListener { appMenu(app, index, false); true }
            view.pressEffect(prefs.animations)
        } else {
            view = View(this)
            view.setOnLongClickListener { openSettings("home"); true }
            if (moving >= 0) {
                view.background = panel(Colors.argb(40, 255, 255, 255), prefs.accent, 16)
                view.setOnClickListener { drop(index) }
            }
        }
        if (moving == index) view.alpha = 0.45f
        return view
    }

    private fun drop(target: Int) {
        val model = prefs.home
        model.move(moving, target)
        moving = -1
        prefs.home = model
        drawnRevision = prefs.revision
        drawPages()
    }

    private fun drawDots() {
        dots.removeAllViews()
        val pageWidth = pager.width
        if (pageWidth == 0) return
        val count = (pager.getChildAt(0) as LinearLayout).childCount
        for (i in 0 until count) {
            val dot = View(this)
            dot.background = panel(if (i == pager.page) prefs.accent else Colors.argb(100, 255, 255, 255), 0, 4)
            val params = LinearLayout.LayoutParams(dp(7), dp(7))
            params.setMargins(dp(4), 0, dp(4), 0)
            dots.addView(dot, params)
        }
    }

    private fun drawDock() {
        dock.removeAllViews()
        dock.background = panel(Colors.argb(150, 8, 20, 30), Colors.alpha(prefs.accent, 120), 28)
        dock.setPadding(dp(4), dp(8), dp(4), dp(8))
        val accent = prefs.accent
        val size = 50
        val apps = prefs.dock.mapNotNull { repository.find(it) }.take(4)
        val views = apps.map { app ->
            val tile = appTile(repository.icon(app, dp(size)), null, size)
            tile.contentDescription = app.label
            tile.setOnClickListener { open(app, it) }
            tile.setOnLongClickListener { appMenu(app, -1, true); true }
            tile.pressEffect(prefs.animations)
            tile as View
        }.toMutableList()
        val rune = ArtView(this) { p, w, _ ->
            IconArt.drawBase(p, IconStyle.RUNA, w, accent)
            Glyph.CRISTAL.draw(p, w, accent, Colors.rgb(0x0E1B24))
        }
        rune.contentDescription = "Abrir Tábua Rúnica"
        rune.setOnClickListener { openMenu() }
        rune.pressEffect(prefs.animations)
        views.add(views.size / 2, rune)
        for (view in views) {
            val cell = FrameLayout(this)
            cell.addView(view, FrameLayout.LayoutParams(dp(size + 4), dp(size + 4), Gravity.CENTER))
            dock.addView(cell, LinearLayout.LayoutParams(0, dp(size + 6), 1f))
        }
    }

    private fun open(app: AppEntry, from: View) = repository.launch(app, from, prefs.animations)

    private fun overlayOpen() =
        drawer.visibility == View.VISIBLE || menu.visibility == View.VISIBLE || welcome.visibility == View.VISIBLE

    private fun openDrawer() {
        fireflies.running = false
        drawer.refresh()
        drawer.visibility = View.VISIBLE
        if (prefs.animations) {
            drawer.translationY = root.height.toFloat()
            drawer.animate().translationY(0f).setDuration(240).start()
        } else drawer.translationY = 0f
    }

    private fun openMenu() {
        fireflies.running = false
        menu.open(prefs.accent, prefs.animations, topInset, bottomInset)
    }

    private fun closeOverlays() {
        if (drawer.visibility == View.VISIBLE) drawer.reset()
        drawer.visibility = View.GONE
        menu.visibility = View.GONE
        fireflies.running = prefs.particles && prefs.animations
    }

    private fun openSettings(section: String) {
        startActivity(Intent(this, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_SECTION, section))
        if (prefs.animations) {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.rune_in, R.anim.rune_out)
        }
    }

    private fun safeStart(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Nenhum aplicativo disponível para isso", Toast.LENGTH_SHORT).show()
        }
    }

    private fun appMenu(app: AppEntry, index: Int, inDock: Boolean) {
        val actions = ArrayList<Pair<String, () -> Unit>>()
        if (index >= 0) {
            actions.add("Mover (toque no destino)" to { moving = index; drawPages() })
            actions.add("Remover da tela inicial" to {
                val model = prefs.home
                model.removeAt(index)
                prefs.home = model
                redraw()
            })
        } else {
            actions.add("Adicionar à tela inicial" to {
                val model = prefs.home
                if (!model.contains(app.key)) {
                    model.add(app.key)
                    prefs.home = model
                }
                redraw()
                Toast.makeText(this, "Adicionado à tela inicial", Toast.LENGTH_SHORT).show()
            })
        }
        if (inDock || app.key in prefs.dock) {
            actions.add("Remover da barra" to { prefs.dock = prefs.dock - app.key; redraw() })
        } else {
            actions.add("Adicionar à barra" to {
                val current = prefs.dock.filter { repository.find(it) != null }
                if (current.size >= 4) Toast.makeText(this, "A barra já tem 4 aplicativos", Toast.LENGTH_SHORT).show()
                else { prefs.dock = current + app.key; redraw() }
            })
        }
        actions.add("Trocar ícone" to { iconMenu(app) })
        actions.add("Informações do app" to { repository.openInfo(app) })
        actions.add("Desinstalar" to { repository.uninstall(this, app) })
        AlertDialog.Builder(this)
            .setTitle(app.label)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which -> actions[which].second() }
            .show()
    }

    private fun iconMenu(app: AppEntry) {
        val choices = ArrayList<Pair<String, String?>>()
        choices.add("Seguir o estilo geral" to null)
        IconStyle.entries.forEach { choices.add("Estilo ${it.label}" to "style:${it.name}") }
        Glyph.entries.forEach { choices.add("Símbolo ${it.label}" to "glyph:${it.name}") }
        AlertDialog.Builder(this)
            .setTitle("Ícone de ${app.label}")
            .setItems(choices.map { it.first }.toTypedArray()) { _, which ->
                prefs.setOverride(app.key, choices[which].second)
                redraw()
            }
            .show()
    }
}
