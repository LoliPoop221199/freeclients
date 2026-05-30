package fuguriprivatecoding.autotoolrecode.utils.time;

import lombok.Getter;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DeltaTracker {
    private long prevMilli;
    private long prevNano;
    @Getter private long milli;
    @Getter private long nano;
    @Getter private int deltaScroll;

    public void startFrame() {
        prevMilli = System.currentTimeMillis();
        prevNano = System.nanoTime();
    }

    public void update() {
        milli = System.currentTimeMillis() - prevMilli;
        nano = System.nanoTime() - prevNano;
    }

    /** Вызывать из GLFW scroll callback */
    public void setDeltaScroll(int value) {
        deltaScroll = value;
    }

    public void clearScroll() {
        deltaScroll = 0;
    }
}
