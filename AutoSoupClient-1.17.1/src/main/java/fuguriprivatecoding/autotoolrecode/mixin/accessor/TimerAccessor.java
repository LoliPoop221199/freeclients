package fuguriprivatecoding.autotoolrecode.mixin.accessor;

/**
 * Утилита для изменения скорости таймера через MixinTimer.
 */
public class TimerAccessor {
    public static float timerSpeed = 1.0f;

    public static void setTimerSpeed(float speed) {
        timerSpeed = speed;
    }

    public static float getTimerSpeed() {
        return timerSpeed;
    }
}
