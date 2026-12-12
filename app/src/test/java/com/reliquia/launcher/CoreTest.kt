package com.reliquia.launcher

import com.reliquia.launcher.core.CalendarModel
import com.reliquia.launcher.core.Colors
import com.reliquia.launcher.core.HomeModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CoreTest {
    @Test fun calendarioDezembro2026() {
        val g = CalendarModel.grid(2026, 12) // 1/12/2026 é terça-feira
        assertEquals(0, g[1]); assertEquals(1, g[2]); assertEquals(31, g[32]); assertEquals(0, g[33])
    }

    @Test fun fevereiroBissexto() = assertEquals(29, CalendarModel.grid(2028, 2).max())

    @Test fun atalhos() {
        val m = HomeModel()
        m.add("a"); m.add("b"); m.move(0, 1)
        assertEquals("b", m[0]); assertEquals("a", m[1])
        m.move(1, 7); assertNull(m[1])
        assertEquals("a", HomeModel.decode(m.encode())[7])
        assertEquals(3, m.pageCount(4))
        assertEquals(1, HomeModel().pageCount(4))
    }

    @Test fun duotom() {
        val m = Colors.duotone(Colors.rgb(0x000000), Colors.rgb(0xFF0000))
        assertEquals(255f, m[0] * 255 + m[1] * 255 + m[2] * 255 + m[4], 0.5f) // branco vira a cor clara
    }
}
