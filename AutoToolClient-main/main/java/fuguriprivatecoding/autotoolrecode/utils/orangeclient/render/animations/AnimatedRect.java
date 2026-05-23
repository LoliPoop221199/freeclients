package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations;

public class AnimatedRect {
    public float left, top, right, bottom;
    public boolean initialized;

    public void snapTo(float left, float top, float right, float bottom) {
        this.left = left; this.top = top;
        this.right = right; this.bottom = bottom;
        this.initialized = true;
    }

    public void animateTo(float tLeft, float tTop, float tRight, float tBottom, float speed) {
        if (!initialized) { snapTo(tLeft, tTop, tRight, tBottom); return; }
        left = AnimationUtils.animateExp(left, tLeft, speed);
        top = AnimationUtils.animateExp(top, tTop, speed);
        right = AnimationUtils.animateExp(right, tRight, speed);
        bottom = AnimationUtils.animateExp(bottom, tBottom, speed);
    }

    public void reset() { initialized = false; }
}
