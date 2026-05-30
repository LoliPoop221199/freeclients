package fuguriprivatecoding.autotoolrecode.utils.rotation;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import lombok.Getter;
import lombok.Setter;

/**
 * Хранит текущие «серверные» углы обзора — те, которые отправляются на сервер,
 * без изменения реального вида камеры.
 */
@Getter @Setter
public class CameraRot implements Imports {
    public static final CameraRot INST = new CameraRot();

    private float yaw;
    private float pitch;
    private Rot prevRot = new Rot();
    private boolean unlocked = false;
    private boolean willChange = false;

    private CameraRot() {}

    public void setWillChange(boolean v) { willChange = v; }
    public void setUnlocked(boolean v) { unlocked = v; }

    public Rot getRotation() { return new Rot(yaw, pitch); }

    public Rot getPrevRot() { return prevRot; }

    public void updatePrev() {
        prevRot = new Rot(yaw, pitch);
    }
}
