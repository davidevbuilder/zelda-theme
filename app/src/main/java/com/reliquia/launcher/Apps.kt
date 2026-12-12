package com.reliquia.launcher

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import android.os.UserManager
import android.provider.Settings
import android.view.View
import android.widget.Toast
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.Glyph
import com.reliquia.launcher.core.IconArt
import com.reliquia.launcher.core.IconStyle
import java.text.Collator
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

data class AppEntry(
    val key: String,
    val label: String,
    val component: ComponentName,
    val user: UserHandle,
    val info: LauncherActivityInfo
)

/** Lista os aplicativos instalados e gera os ícones temáticos (com cache). */
class AppRepository(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val users = context.getSystemService(UserManager::class.java)
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val icons = ConcurrentHashMap<String, Bitmap>()
    val listeners = mutableListOf<() -> Unit>()

    @Volatile var apps: List<AppEntry> = emptyList()
        private set
    @Volatile private var byKey: Map<String, AppEntry> = emptyMap()

    init {
        launcherApps.registerCallback(object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) = reload()
            override fun onPackageAdded(packageName: String, user: UserHandle) = reload()
            override fun onPackageChanged(packageName: String, user: UserHandle) = reload()
            override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = reload()
            override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = reload()
        }, main)
        reload()
    }

    fun find(key: String): AppEntry? = byKey[key]

    fun reload() {
        worker.execute {
            val collator = Collator.getInstance()
            val list = ArrayList<AppEntry>()
            for (user in users.userProfiles) {
                val serial = users.getSerialNumberForUser(user)
                for (info in launcherApps.getActivityList(null, user)) {
                    if (info.componentName.packageName == context.packageName) continue
                    val key = info.componentName.flattenToString() + "#" + serial
                    list.add(AppEntry(key, info.label.toString(), info.componentName, user, info))
                }
            }
            list.sortWith { a, b -> collator.compare(a.label, b.label) }
            icons.clear()
            apps = list
            byKey = list.associateBy { it.key }
            main.post { listeners.toList().forEach { it() } }
        }
    }

    fun clearIcons() = icons.clear()

    fun icon(app: AppEntry, sizePx: Int): Bitmap {
        val prefs = Prefs(context)
        val accent = prefs.accent
        val override = prefs.iconOverride(app.key)
        val style = if (override?.startsWith("style:") == true)
            IconStyle.from(override.removePrefix("style:")) else prefs.iconStyle
        val glyph = if (override?.startsWith("glyph:") == true)
            Glyph.from(override.removePrefix("glyph:")) else null
        val cacheKey = "${app.key}|$override|$style|$accent|$sizePx"
        return icons.getOrPut(cacheKey) { render(app.info.getIcon(0), style, glyph, accent, sizePx) }
    }

    fun render(source: Drawable, style: IconStyle, glyph: Glyph?, accent: Int, size: Int): Bitmap {
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val painter = CanvasPainter(canvas)
        if (glyph != null) {
            val frame = if (style == IconStyle.ORIGINAL) IconStyle.RUNA else style
            IconArt.drawBase(painter, frame, size.toFloat(), accent)
            val color = if (frame == IconStyle.PEDRA) Colors.rgb(0x2E2B25) else accent
            val back = if (frame == IconStyle.PEDRA) Colors.rgb(0x8D877A) else Colors.rgb(0x0E1B24)
            glyph.draw(painter, size.toFloat(), color, back)
            return out
        }
        IconArt.drawBase(painter, style, size.toFloat(), accent)
        val inner = (size * IconArt.contentScale(style)).toInt().coerceAtLeast(1)
        // O ícone é desenhado em uma camada própria para o filtro de cor valer para qualquer tipo de Drawable.
        val layer = Bitmap.createBitmap(inner, inner, Bitmap.Config.ARGB_8888)
        val drawable = source.constantState?.newDrawable()?.mutate() ?: source
        drawable.setBounds(0, 0, inner, inner)
        drawable.draw(Canvas(layer))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        IconArt.tint(style, accent)?.let { paint.colorFilter = ColorMatrixColorFilter(ColorMatrix(it)) }
        val offset = (size - inner) / 2f
        canvas.drawBitmap(layer, offset, offset, paint)
        layer.recycle()
        return out
    }

    fun launch(app: AppEntry, from: View, animate: Boolean) {
        try {
            val options = if (animate)
                android.app.ActivityOptions.makeClipRevealAnimation(from, 0, 0, from.width, from.height).toBundle()
            else null
            launcherApps.startMainActivity(app.component, app.user, null, options)
        } catch (e: Exception) {
            Toast.makeText(context, "Não foi possível abrir ${app.label}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openInfo(app: AppEntry) {
        launcherApps.startAppDetailsActivity(app.component, app.user, null, null)
    }

    fun uninstall(activity: Context, app: AppEntry) {
        val intent = Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.component.packageName}"))
            .putExtra(Intent.EXTRA_USER, app.user)
        try {
            activity.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            activity.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS))
        }
    }

    /** Preenche a barra inferior com telefone, mensagens, navegador e câmera. */
    fun defaultDock(): List<String> {
        val pm = context.packageManager
        val intents = listOf(
            Intent(Intent.ACTION_DIAL),
            Intent(Intent.ACTION_VIEW, Uri.parse("sms:")),
            Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")),
            Intent("android.media.action.STILL_IMAGE_CAMERA")
        )
        return intents.mapNotNull { intent ->
            val pkg = pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
            apps.firstOrNull { it.component.packageName == pkg }?.key
        }.distinct()
    }
}
