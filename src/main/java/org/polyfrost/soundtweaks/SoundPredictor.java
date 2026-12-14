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

    public static void predict(String sound, double x, double y, double z) {
        INSTANCE.predict(sound, x, y, z, System.currentTimeMillis());
    }

    public static boolean consumeEcho(String sound, double x, double y, double z) {
        return INSTANCE.consume(sound, x, y, z, System.currentTimeMillis());
    }

    synchronized void predict(String sound, double x, double y, double z, long now) {
        expire(now);
        pending.add(new Prediction(sound, x, y, z, now));
    }

    synchronized boolean consume(String sound, double x, double y, double z, long now) {
        expire(now);
        for (Iterator<Prediction> it = pending.iterator(); it.hasNext(); ) {
            Prediction p = it.next();
            double dx = p.x - x, dy = p.y - y, dz = p.z - z;
            if (p.sound.equals(sound) && dx * dx + dy * dy + dz * dz <= RADIUS_SQ) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    private void expire(long now) {
        while (!pending.isEmpty() && now - pending.peek().time > ECHO_WINDOW_MS) {
            pending.poll();
        }
    }

    private static final class Prediction {
        final String sound;
        final double x, y, z;
        final long time;

        Prediction(String sound, double x, double y, double z, long time) {
            this.sound = sound;
            this.x = x;
            this.y = y;
            this.z = z;
            this.time = time;
        }
    }
}
