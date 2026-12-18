package org.polyfrost.soundtweaks

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SoundPredictorTest {
    @Test
    fun `echo of a predicted sound is dropped once`() {
        val p = SoundPredictor()
        p.predict("dig.stone", 0.5, 64.5, 0.5, 0)
        assertTrue(p.consume("dig.stone", 0.5, 64.5, 0.5, 300))
        assertFalse(p.consume("dig.stone", 0.5, 64.5, 0.5, 310))
    }

    @Test
    fun `other sounds and far positions pass through`() {
        val p = SoundPredictor()
        p.predict("dig.stone", 0.5, 64.5, 0.5, 0)
        assertFalse(p.consume("dig.wood", 0.5, 64.5, 0.5, 100))
        assertFalse(p.consume("dig.stone", 3.5, 64.5, 0.5, 100))
    }

    @Test
    fun `packet position rounding still matches`() {
        val p = SoundPredictor()
        p.predict("dig.stone", 10.5, 64.5, -3.5, 0)
        assertTrue(p.consume("dig.stone", 10.5, 64.5, -3.5 + 0.0625, 50))
    }

    @Test
    fun `echo after the window plays normally`() {
        val p = SoundPredictor()
        p.predict("dig.stone", 0.5, 64.5, 0.5, 0)
        assertFalse(p.consume("dig.stone", 0.5, 64.5, 0.5, SoundPredictor.ECHO_WINDOW_MS + 1))
    }
}
