package fuguriprivatecoding.autotoolrecode.utils.value;

import fuguriprivatecoding.autotoolrecode.utils.rotation.Rot;
import lombok.experimental.UtilityClass;
import net.minecraft.world.phys.Vec3;

@UtilityClass
public class Constants {
    public final Vec3 VEC3_ZERO = new Vec3(0, 0, 0);
    public final Rot ROT_ZERO = new Rot(0, 0);
    public final Rot ROT_MAX = new Rot(180, 180);
}
