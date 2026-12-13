package com.reliquia.launcher

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.GridView
import android.widget.LinearLayout
import com.reliquia.launcher.core.Colors
import java.text.Normalizer

/** Gaveta com todos os aplicativos e busca. */
class AppDrawer(
    context: Context,
    private val repository: AppRepository,
    private val onClick: (AppEntry, View) -> Unit,
    private val onLongClick: (AppEntry) -> Unit,
    onClose: () -> Unit
) : LinearLayout(context) {
    private val search = EditText(context)
    private val grid = GridView(context)
    private var shown: List<AppEntry> = emptyList()

    private val adapter = object : BaseAdapter() {
        override fun getCount() = shown.size
        override fun getItem(position: Int) = shown[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val app = shown[position]
            val prefs = Prefs(context)
            val tile = context.appTile(repository.icon(app, context.dp(prefs.iconDp)), app.label, prefs.iconDp)
            tile.setPadding(0, context.dp(10), 0, context.dp(6))
            return tile
        }
    }

    init {
        orientation = VERTICAL
        isClickable = true
        setBackgroundColor(Colors.argb(242, 7, 18, 27))

        val close = context.label("▼", 18f, Colors.rgb(0x9FC3CC))
        close.gravity = Gravity.CENTER
        close.contentDescription = "Fechar aplicativos"
        close.setOnClickListener { onClose() }
        addView(close, LinearLayout.LayoutParams(-1, context.dp(32)))

        search.hint = "Procurar aplicativo…"
        search.setSingleLine()
        search.setTextColor(Colors.rgb(0xEAF6F8))
        search.setHintTextColor(Colors.rgb(0x6F8F99))
        search.setPadding(context.dp(16), context.dp(10), context.dp(16), context.dp(10))
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = filter()
        })
        val searchParams = LinearLayout.LayoutParams(-1, -2)
        searchParams.setMargins(context.dp(16), 0, context.dp(16), context.dp(6))
        addView(search, searchParams)

        grid.adapter = adapter
        grid.stretchMode = GridView.STRETCH_COLUMN_WIDTH
        grid.setOnItemClickListener { _, view, position, _ -> onClick(shown[position], view) }
        grid.setOnItemLongClickListener { _, _, position, _ -> onLongClick(shown[position]); true }
        addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))
    }

    fun refresh() {
        val prefs = Prefs(context)
        grid.numColumns = prefs.columns
        search.typeface = Fonts.text(context)
        search.background = context.panel(Colors.rgb(0x0E2330), prefs.accent, 24)
        filter()
    }

    fun reset() {
        search.setText("")
        search.clearFocus()
        grid.setSelection(0)
        context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(windowToken, 0)
    }

    private fun plain(text: String) =
        Normalizer.normalize(text, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()

    private fun filter() {
        val query = plain(search.text.toString().trim())
        shown = repository.apps.filter { query.isEmpty() || plain(it.label).contains(query) }
        adapter.notifyDataSetChanged()
    }
}
