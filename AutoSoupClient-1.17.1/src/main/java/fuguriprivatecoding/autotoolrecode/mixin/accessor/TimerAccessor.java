package fuguriprivatecoding.autotoolrecode.mixin.accessor;

import fuguriprivatecoding.autotoolrecode.mixin.MixinTimer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;

/**
 * Utility for changing the game tick speed by mutating
 * {@code Minecraft.timer.msPerTick} via the {@link MixinTimer} accessor mixin.
 * <p>Default {@code msPerTick} is {@code 50f} (= 20 TPS); halving it doubles tick rate.
 */
public final class TimerAccessor {

    private static final float DEFAULT_MS_PER_TICK = 50.0f;
    private static float timerSpeed = 1.0f;

    private TimerAccessor() {}

    /** Sets the game timer multiplier (1.0 = default, 2.0 = twice as fast). */
    public static void setTimerSpeed(float speed) {
        timerSpeed = Math.max(0.01f, speed);
        applyToGame();
    }

    public static float getTimerSpeed() {
        return timerSpeed;
    }

    /** Applies the current speed to the running Minecraft Timer instance, if available. */
    public static void applyToGame() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null) return;
            Timer timer = ((MinecraftAccessor) (Object) mc).getTimer();
            if (timer != null) {
                ((MixinTimer) (Object) timer).setMsPerTick(DEFAULT_MS_PER_TICK / timerSpeed);
            }
        } catch (Throwable ignored) {
            // Mixin not yet applied or running outside game context.
        }
    }
}
