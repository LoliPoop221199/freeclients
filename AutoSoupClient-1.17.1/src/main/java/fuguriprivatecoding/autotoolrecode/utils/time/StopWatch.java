package fuguriprivatecoding.autotoolrecode.utils.time;

public class StopWatch {
    private long lastMS = System.currentTimeMillis();

    public boolean reachedMS(long ms) {
        return System.currentTimeMillis() - lastMS >= ms;
    }

    public void reset() {
        lastMS = System.currentTimeMillis();
    }

    public long getElapsed() {
        return System.currentTimeMillis() - lastMS;
    }
}
