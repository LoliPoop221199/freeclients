package fuguriprivatecoding.autotoolrecode.utils.rotation;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class Rot implements Imports {
    private float yaw, pitch;

    public Rot() { this(0, 0); }
    public Rot(float yaw, float pitch) { this.yaw = yaw; this.pitch = pitch; }

    public Rot copy() { return new Rot(yaw, pitch); }

    public Rot deltaTo(Rot other) {
        float dy = other.yaw - yaw;
        float dp = other.pitch - pitch;
        // wrap yaw delta
        while (dy > 180) dy -= 360;
        while (dy < -180) dy += 360;
        return new Rot(dy, dp);
    }

    public Rot plus(float dy, float dp) { yaw += dy; pitch += dp; return this; }
    public Rot plus(Rot other) { return plus(other.yaw, other.pitch); }

    public Rot multiple(float factor) { return new Rot(yaw * factor, pitch * factor); }
    public Rot divine(float fy, float fp) { yaw /= fy; pitch /= fp; return this; }

    public Rot lerp(Rot other, float ty, float tp) {
        return new Rot(yaw + (other.yaw - yaw) * ty, pitch + (other.pitch - pitch) * tp);
    }

    public void limit(Rot speed) {
        if (Math.abs(yaw) > speed.yaw) yaw = Math.signum(yaw) * speed.yaw;
        if (Math.abs(pitch) > speed.pitch) pitch = Math.signum(pitch) * speed.pitch;
    }

    public void fix() {
        while (yaw > 180) yaw -= 360;
        while (yaw < -180) yaw += 360;
        pitch = Math.max(-90, Math.min(90, pitch));
    }
}
