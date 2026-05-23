package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations;

public final class AnimationUtils {

    private AnimationUtils() {
    }

    public static float animateExp(float current, float target, float speed) {
        if (speed <= 0.0001f) return target;
        float diff = target - current;
        if (Math.abs(diff) < 0.0005f) return target;
        float factor = 1.0f - (float) Math.exp(-speed * Timing.delta());
        float result = current + diff * factor;
        if (diff > 0) result = Math.min(result, target);
        else result = Math.max(result, target);
        return result;
    }

    public static float lerp(float from, float to, float progress) {
        return from + (to - from) * Math.clamp(progress, 0f, 1f);
    }

    public static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    public static float tuneReveal(float progress) {
        return (float) Math.pow(clamp(progress, 0.0f, 1.0f), 1.0f / Math.max(0.05f, 1.0f));
    }

    public static float getStaggeredProgress(float progress, int index, float delayStep) {
        float start = Math.min(0.85f, index * delayStep);
        return clamp((progress - start) / Math.max(0.0001f, 1.0f - start), 0.0f, 1.0f);
    }

    public static float clampScroll(float scroll, float viewHeight, float contentHeight) {
        float minScroll = Math.min(0.0f, viewHeight - contentHeight);
        if (scroll < minScroll) return minScroll;
        if (scroll > 0.0f) return 0.0f;
        return scroll;
    }

    public static boolean isHovered(int mouseX, int mouseY, float x1, float y1, float x2, float y2) {
        return mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
    }
}
