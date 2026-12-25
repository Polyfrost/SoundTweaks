package org.polyfrost.soundtweaks

import kotlin.math.roundToInt

/**
 * Place sounds the client already played, so the server's copy of the same sound is not played again.
 */
class SoundPredictor {
    private val pending = ArrayDeque<Prediction>()

    fun predict(
        sound: String, x: Double, y: Double, z: Double,
        clickedX: Double, clickedY: Double, clickedZ: Double,
        volume: Float, pitch: Float, now: Long,
    ) {
        expire(now)
        val spots = setOf(Triple(x, y, z), Triple(clickedX, clickedY, clickedZ))
        pending += Prediction(sound, spots, volume, (pitch * 63).toInt(), now)
    }

    fun consume(sound: String, x: Double, y: Double, z: Double, volume: Float, pitch: Float, now: Long): Boolean {
        expire(now)
        val spot = Triple(x, y, z)
        val echo = pending.firstOrNull {
            it.sound == sound && it.volume == volume && it.packetPitch == (pitch * 63).roundToInt() && spot in it.spots
        }
        return pending.remove(echo)
    }

    private fun expire(now: Long) {
        while (pending.isNotEmpty() && now - pending.first().time > ECHO_WINDOW_MS) pending.removeFirst()
    }

    private class Prediction(
        val sound: String,
        val spots: Set<Triple<Double, Double, Double>>,
        val volume: Float,
        val packetPitch: Int,
        val time: Long,
    )

    companion object {
        const val ECHO_WINDOW_MS = 2000L
        private val INSTANCE = SoundPredictor()

        @JvmStatic
        fun predict(
            sound: String, x: Double, y: Double, z: Double,
            clickedX: Double, clickedY: Double, clickedZ: Double,
            volume: Float, pitch: Float,
        ) = INSTANCE.predict(sound, x, y, z, clickedX, clickedY, clickedZ, volume, pitch, System.nanoTime() / 1_000_000)

        @JvmStatic
        fun consumeEcho(sound: String, x: Double, y: Double, z: Double, volume: Float, pitch: Float) =
            INSTANCE.consume(sound, x, y, z, volume, pitch, System.nanoTime() / 1_000_000)
    }
}
