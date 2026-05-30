package fuguriprivatecoding.autotoolrecode.utils.animation;

import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;

public class Animation2D {
    public float x, y, endX, endY;
    final StopWatch stopWatch;

    public Animation2D() {
        endX = endY = x = y = 0;
        stopWatch = new StopWatch();
    }

    public Animation2D(float x, float y, float endX, float endY) {
        this.x = x; this.y = y; this.endX = endX; this.endY = endY;
        stopWatch = new StopWatch();
    }

    public void translateEndPos(float endX, float endY) { this.endX += endX; this.endY += endY; }
    public void translatePos(float x, float y) { this.x += x; this.y += y; }
    public void setEndPos(float endX, float endY) { this.endX = endX; this.endY = endY; }
    public void setPos(float x, float y) { this.x = x; this.y = y; }

    public void update(float smooth) {
        smooth /= 1000f;
        smooth *= stopWatch.reachedMS();
        float dx = endX - x;
        float dy = endY - y;
        x += dx * Math.min(smooth, 1);
        y += dy * Math.min(smooth, 1);
        stopWatch.reset();
    }

    public float[] getDelta() {
        return new float[]{ endX - x, endY - y };
    }

    public void reset() { stopWatch.reset(); }
}
