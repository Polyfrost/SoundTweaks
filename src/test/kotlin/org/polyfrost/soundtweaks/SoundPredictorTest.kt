package org.polyfrost.soundtweaks

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SoundPredictorTest {
    private val predictor = SoundPredictor()

    private fun place(z: Double, clickedZ: Double = z - 1, now: Long = 0) =
        predictor.predict("dig.cloth", 0.5, 64.5, z, 0.5, 64.5, clickedZ, 1f, 0.8f, now)

    private fun echo(
        z: Double,
        sound: String = "dig.cloth",
        x: Double = 0.5,
        volume: Float = 1f,
        pitch: Float = 50 / 63f,
        now: Long = 100,
    ) = predictor.consume(sound, x, 64.5, z, volume, pitch, now)

    @Test
    fun `echo at the placed block is dropped once`() {
        place(1.5)
        assertTrue(echo(1.5))
        assertFalse(echo(1.5))
    }

    @Test
    fun `echo at the clicked block is dropped once`() {
        place(1.5)
        assertTrue(echo(0.5))
        assertFalse(echo(0.5))
    }

    @Test
    fun `bridging drops every echo at the clicked blocks`() {
        for (i in 1..4) place(i + 0.5)
        for (i in 0..3) assertTrue(echo(i + 0.5))
        assertFalse(echo(4.5))
    }

    @Test
    fun `bridging drops every echo at the placed blocks`() {
        for (i in 1..4) place(i + 0.5)
        for (i in 1..4) assertTrue(echo(i + 0.5))
    }

    @Test
    fun `nearby player's sounds still play`() {
        place(1.5)
        assertFalse(echo(1.5, sound = "step.cloth", volume = 0.15f, pitch = 1f))
        assertFalse(echo(1.5, sound = "step.cloth"))
        assertFalse(echo(1.5, sound = "dig.wood"))
        assertFalse(echo(2.5))
        assertFalse(echo(1.5, x = 1.5))
        assertFalse(echo(0.5, x = -0.5))
        assertTrue(echo(0.5))
    }

    @Test
    fun `different volume or pitch still plays`() {
        place(1.5)
        assertFalse(echo(1.5, volume = 0.5f))
        assertFalse(echo(1.5, pitch = 49 / 63f))
        assertFalse(echo(1.5, pitch = 51 / 63f))
    }

    @Test
    fun `sound off the block centre still plays`() {
        place(-3.5)
        assertFalse(echo(-3.5 + 0.125))
        assertFalse(echo(-4.5 + 0.125))
        assertTrue(echo(-3.5))
    }

    @Test
    fun `echo after the window plays normally`() {
        place(1.5)
        assertFalse(echo(1.5, now = SoundPredictor.ECHO_WINDOW_MS + 1))
    }
}
