package com.movtery.zalithlauncher.gsg

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GsgCoreTest {
    @Test fun hasAtLeast24UniqueThemes() {
        val t = GsgThemes.builtIn
        assertTrue(t.size >= 24)
        assertEquals(t.size, t.map { it.id }.toSet().size)
    }

    @Test fun jsonRoundTrip() {
        GsgThemes.builtIn.forEach {
            val back = GsgThemeJson.parseAll(GsgThemeJson.toJsonString(it)).single()
            assertEquals(it, back.copy(builtIn = true))
        }
    }

    @Test fun badJsonNeverThrows() {
        assertTrue(GsgThemeJson.parseAll("garbage{").isEmpty())
        assertTrue(GsgThemeJson.parseAll("[1,2]").isEmpty())
        assertTrue(GsgThemeJson.parseAll("""{"id":"x","seed":"zzz"}""").isEmpty())
    }

    @Test fun minimalImportFallsBackColors() {
        val t = GsgThemeJson.parseAll("""{"id":"My Theme!","seed":"#336699"}""").single()
        assertEquals("my_theme_", t.id)
        assertEquals(0xFF336699L, t.accent2)
    }

    @Test fun autoGlassHasHysteresis() {
        val hi = GsgDeviceProfile(12_000, 512, 36, false, 8)
        val lo = GsgDeviceProfile(3_000, 192, 28, true, 4)
        assertEquals(GsgGlassMode.FULL, GsgGlassResolver.resolveAuto(hi, null))
        assertEquals(GsgGlassMode.LITE, GsgGlassResolver.resolveAuto(lo, null))
        assertEquals(GsgGlassMode.LITE, GsgGlassResolver.effective(GsgGlassMode.AUTO, GsgGlassMode.FULL, true))
        assertEquals(GsgGlassMode.FULL, GsgGlassResolver.effective(GsgGlassMode.FULL, GsgGlassMode.LITE, true))
        assertEquals(8, GsgGlassResolver.effectiveBlur(30, GsgGlassMode.LITE))
        assertEquals(30, GsgGlassResolver.effectiveBlur(30, GsgGlassMode.FULL))
    }
}
