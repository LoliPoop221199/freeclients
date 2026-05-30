package fuguriprivatecoding.autotoolrecode.utils.player;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.world.entity.LivingEntity;

public class PlayerUtils implements Imports {

    public static double getHealth() {
        return mc.player == null ? 0 : mc.player.getHealth();
    }

    public static boolean isAlive() {
        return mc.player != null && mc.player.isAlive();
    }

    public static boolean isMoving() {
        if (mc.player == null) return false;
        return mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
            || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
    }
}
