package fuguriprivatecoding.autotoolrecode.utils.player.distance;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.world.entity.Entity;

public class DistanceUtils implements Imports {
    public static double getDistance(Entity entity) {
        if (mc.player == null || entity == null) return Double.MAX_VALUE;
        return mc.player.distanceTo(entity);
    }
}
