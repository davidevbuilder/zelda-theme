package com.reliquia.launcher.core

/** Posições dos atalhos na tela inicial. O índice é linear: página * itensPorPágina + posição. */
class HomeModel(initial: Map<Int, String> = emptyMap()) {
    private val slots = java.util.TreeMap(initial)

    operator fun get(index: Int): String? = slots[index]
    fun contains(key: String) = slots.containsValue(key)

    fun add(key: String): Int {
        var i = 0
        while (slots.containsKey(i)) i++
        slots[i] = key
        return i
    }

    fun removeAt(index: Int) { slots.remove(index) }

    /** Move para outra posição; se estiver ocupada, os dois trocam de lugar. */
    fun move(from: Int, to: Int) {
        if (from == to || to < 0) return
        val a = slots[from] ?: return
        val b = slots[to]
        slots[to] = a
        if (b == null) slots.remove(from) else slots[from] = b
    }

    /** Sempre sobra pelo menos um espaço livre para permitir mover itens para uma página nova. */
    fun pageCount(perPage: Int): Int {
        val last = if (slots.isEmpty()) -1 else slots.lastKey()
        return last / perPage + 1 + if (last >= 0 && (last + 1) % perPage == 0) 1 else 0
    }

    fun encode(): String = slots.entries.joinToString("\n") { "${it.key}=${it.value}" }

    companion object {
        fun decode(text: String?): HomeModel {
            val map = HashMap<Int, String>()
            text?.lineSequence()?.forEach { line ->
                val cut = line.indexOf('=')
                if (cut > 0) {
                    val index = line.substring(0, cut).toIntOrNull()
                    if (index != null && index >= 0) map[index] = line.substring(cut + 1)
                }
            }
            return HomeModel(map)
        }
    }
}
