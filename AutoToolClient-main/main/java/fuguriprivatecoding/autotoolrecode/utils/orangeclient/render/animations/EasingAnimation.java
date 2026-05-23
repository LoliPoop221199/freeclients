package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations;


import lombok.Getter;

public class EasingAnimation {
    @Getter
    private float value;
    private float start;
    private float end;
    private float progress;

    public EasingAnimation(float initialValue) {
        this.value = initialValue;
        this.start = initialValue;
        this.end = initialValue;
        this.progress = 1f;
    }

    public void reset() {
        this.value = end;
        this.start = end;
        this.progress = 1f;
    }

    public float getClampValue() {
        return Math.clamp(value, 0f, 1f);
    }

    public void update(float speed, Easing easingFunction) {
        if (progress < 1f) {
            progress += speed * Timing.delta();
            progress = Math.min(progress, 1f);
            float easedProgress = (float) easingFunction.get(progress);
            value = start + (end - start) * easedProgress;
        } else {
            value = end;
        }
    }

    public void update(float speed, float deltaTime, Easing easingFunction) {
        if (progress < 1f) {
            progress += speed * deltaTime;
            progress = Math.min(progress, 1f);
            float easedProgress = (float) easingFunction.get(progress);
            value = start + (end - start) * easedProgress;
        } else {
            value = end;
        }
    }

    public void setEnd(float endValue) {
        if (this.end != endValue) {
            this.start = this.value;
            this.end = endValue;
            this.progress = 0f;
        }
    }

    public void setValue(float value) {
        this.value = value;
        this.start = value;
        this.end = value;
        this.progress = 1f;
    }
}
