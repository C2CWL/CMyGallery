package com.dot.gallery.feature_node.presentation.settings.subsettings

import kotlin.random.Random
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RandomPaletteTest {
    @Test
    fun returnsDifferentValidSeedForLegacyAndCurrentSelections() {
        val random = Random(42)
        val seeds = presetPalettes.map { it.hexKey }.toSet()

        for (current in seeds + setOf("system", "neutral", "ff1673e1", "FF000000")) {
            repeat(32) {
                val selected = nextRandomPaletteSeed(current, random)
                assertTrue(selected in seeds)
                assertFalse(selected.equals(current, ignoreCase = true))
            }
        }
    }
}
