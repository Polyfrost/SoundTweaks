package org.polyfrost.soundtweaks;

import java.util.ArrayDeque;
import java.util.Iterator;

/**
 * Place sounds the client already played, so the server's copy of the same sound is not played again.
 */
public final class SoundPredictor {
    static final long ECHO_WINDOW_MS = 2000;
    private static final double RADIUS_SQ = 0.5 * 0.5;

    private static final SoundPredictor INSTANCE = new SoundPredictor();

    private final ArrayDeque<Prediction> pending = new ArrayDeque<>();

    public static void predict(String sound, double x, double y, double z, double clickedX, double clickedY, double clickedZ, float volume, float pitch) {
        INSTANCE.predict(sound, x, y, z, clickedX, clickedY, clickedZ, volume, pitch, System.currentTimeMillis());
    }

    public static boolean consumeEcho(String sound, double x, double y, double z, float volume, float pitch) {
        return INSTANCE.consume(sound, x, y, z, volume, pitch, System.currentTimeMillis());
    }

    synchronized void predict(String sound, double x, double y, double z, double clickedX, double clickedY, double clickedZ, float volume, float pitch, long now) {
        expire(now);
        pending.add(new Prediction(sound, x, y, z, clickedX, clickedY, clickedZ, volume, pitch, now));
    }

    synchronized boolean consume(String sound, double x, double y, double z, float volume, float pitch, long now) {
        expire(now);
        for (Iterator<Prediction> it = pending.iterator(); it.hasNext(); ) {
            Prediction p = it.next();
            if (p.sound.equals(sound) && p.volume == volume && p.packetPitch == Math.round(pitch * 63)
                && (near(p.x - x, p.y - y, p.z - z) || near(p.clickedX - x, p.clickedY - y, p.clickedZ - z))) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    private static boolean near(double dx, double dy, double dz) {
        return dx * dx + dy * dy + dz * dz <= RADIUS_SQ;
    }

    private void expire(long now) {
        while (!pending.isEmpty() && now - pending.peek().time > ECHO_WINDOW_MS) {
            pending.poll();
        }
    }

    private static final class Prediction {
        final String sound;
        final double x, y, z;
        final double clickedX, clickedY, clickedZ;
        final float volume;
        final int packetPitch;
        final long time;

        Prediction(String sound, double x, double y, double z, double clickedX, double clickedY, double clickedZ, float volume, float pitch, long time) {
            this.sound = sound;
            this.x = x;
            this.y = y;
            this.z = z;
            this.clickedX = clickedX;
            this.clickedY = clickedY;
            this.clickedZ = clickedZ;
            this.volume = volume;
            this.packetPitch = (int) (pitch * 63);
            this.time = time;
        }
    }
}
