package fuguriprivatecoding.autotoolrecode.utils.time;

import lombok.Getter;

public class StopWatch {

    @Getter
    long lastMS, lastNS;

    public StopWatch() {
        reset();
    }

    public long reachedMS() {
        return System.currentTimeMillis() - lastMS;
    }

    public long reachedNS() {
        return System.nanoTime() - lastNS;
    }

    public boolean reachedMS(long time) {
        return reachedMS() >= time;
    }

    public boolean reachedNS(long time) {
        return reachedNS() >= time;
    }

    public void reset() {
        lastNS = System.nanoTime();
        lastMS = System.currentTimeMillis();
    }

    public long getElapsed() {
        return reachedMS();
    }
}
