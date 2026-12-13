package com.reliquia.launcher

import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.Wallpaper

/** Consulta e pede o papel de launcher principal. */
object DefaultHome {
    const val REQUEST = 40

    fun isDefault(context: Context): Boolean =
        context.getSystemService(RoleManager::class.java).isRoleHeld(RoleManager.ROLE_HOME)

    fun request(activity: Activity) {
        val roles = activity.getSystemService(RoleManager::class.java)
        if (!roles.isRoleAvailable(RoleManager.ROLE_HOME)) {
            openSettings(activity)
            return
        }
        @Suppress("DEPRECATION")
        activity.startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), REQUEST)
    }

    /** Alternativa para quando o sistema não mostra ou recusa o pedido. */
    fun openSettings(activity: Activity) {
        try {
            activity.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        } catch (e: Exception) {
            activity.startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }
}

/** Tela exibida antes de o launcher ser ativado como principal. */
class WelcomeView(
    context: Context,
    private val onActivate: () -> Unit,
    private val onSkip: () -> Unit
) : FrameLayout(context) {

    init {
        isClickable = true
    }

    fun show(accent: Int, animated: Boolean, topInset: Int, bottomInset: Int) {
        removeAllViews()
        addView(ArtView(context) { p, w, h -> Wallpaper.NOITE.draw(p, w, h, accent) },
            FrameLayout.LayoutParams(-1, -1))

        val column = LinearLayout(context)
        column.orientation = LinearLayout.VERTICAL
        column.gravity = Gravity.CENTER_HORIZONTAL
        column.setPadding(context.dp(28), topInset + context.dp(40), context.dp(28), bottomInset + context.dp(24))

        val title = context.label("RELÍQUIA", 40f, accent)
        title.letterSpacing = 0.25f
        title.setShadowLayer(24f, 0f, 0f, accent)
        column.addView(title, LinearLayout.LayoutParams(-2, -2))
        column.addView(context.label("A tábua rúnica despertou", 15f), LinearLayout.LayoutParams(-2, -2))

        // Espaço flexível que deixa o cristal do fundo visível.
        column.addView(android.view.View(context), LinearLayout.LayoutParams(1, 0, 1f))

        val activate = context.label("Definir como principal", 18f, Colors.rgb(0x06141C))
        activate.gravity = Gravity.CENTER
        activate.typeface = android.graphics.Typeface.DEFAULT_BOLD
        activate.background = context.panel(accent, Colors.rgb(0xFFFFFF), 30)
        activate.setOnClickListener { onActivate() }
        activate.pressEffect(animated)
        column.addView(activate, LinearLayout.LayoutParams(-1, context.dp(58)))

        val skip = context.label("Explorar antes", 15f, accent)
        skip.gravity = Gravity.CENTER
        skip.setOnClickListener { onSkip() }
        column.addView(skip, LinearLayout.LayoutParams(-1, context.dp(52)))

        addView(column, FrameLayout.LayoutParams(-1, -1))
        visibility = VISIBLE
        if (animated) {
            alpha = 0f
            animate().alpha(1f).setDuration(500).start()
        } else alpha = 1f
    }
}
