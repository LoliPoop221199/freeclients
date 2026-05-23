package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations;

public final class Timing {
    private static long lastFrameNanos = -1;
    private static float deltaSeconds = 1f / 60f;

    public static void onFrameStart() {
        long now = System.nanoTime();
        if (lastFrameNanos > 0 && now - lastFrameNanos < 1_000_000L) {
            return;
        }
        if (lastFrameNanos >= 0) {
            float ds = (now - lastFrameNanos) / 1_000_000_000.0f;
            deltaSeconds = Math.clamp(ds, 0.001f, 0.05f);
        }
        lastFrameNanos = now;
    }

    public static float delta() {
        return deltaSeconds;
    }

    public static void reset() {
        lastFrameNanos = -1;
        deltaSeconds = 1f / 60f;
    }
}
