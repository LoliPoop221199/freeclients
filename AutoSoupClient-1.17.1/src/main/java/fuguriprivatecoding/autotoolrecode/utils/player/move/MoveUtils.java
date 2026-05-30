package fuguriprivatecoding.autotoolrecode.utils.player.move;

import fuguriprivatecoding.autotoolrecode.event.events.player.MoveEvent;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.world.phys.Vec3;

public class MoveUtils implements Imports {

    public static boolean isMoving() {
        if (mc.player == null) return false;
        Vec3 motion = mc.player.getDeltaMovement();
        return Math.abs(motion.x) > 0.003 || Math.abs(motion.z) > 0.003;
    }

    public static double getSpeed() {
        if (mc.player == null) return 0;
        Vec3 motion = mc.player.getDeltaMovement();
        return Math.sqrt(motion.x * motion.x + motion.z * motion.z);
    }

    public static double getDir() {
        if (mc.player == null) return 0;
        float yaw = mc.player.getYRot();
        float forward = mc.options.keyUp.isDown() ? 1 : (mc.options.keyDown.isDown() ? -1 : 0);
        float strafe  = mc.options.keyLeft.isDown() ? 1 : (mc.options.keyRight.isDown() ? -1 : 0);
        if (forward > 0) yaw += (strafe > 0 ? -45 : (strafe < 0 ? 45 : 0));
        else if (forward < 0) yaw += (strafe > 0 ? 45 : (strafe < 0 ? -45 : 180));
        else yaw += (strafe > 0 ? -90 : 90);
        return Math.toRadians(yaw);
    }

    public static void setSpeed(double speed) {
        if (mc.player == null) return;
        double angle = getDir();
        Vec3 old = mc.player.getDeltaMovement();
        mc.player.setDeltaMovement(-Math.sin(angle) * speed, old.y, Math.cos(angle) * speed);
    }

    public static void moveFix(MoveEvent event, double dir) {
        double speed = Math.sqrt(event.getX() * event.getX() + event.getZ() * event.getZ());
        event.setX(-Math.sin(dir) * speed);
        event.setZ(Math.cos(dir) * speed);
    }

    public static double getDirection(float yaw, float forward, float strafe) {
        return Math.toRadians(yaw) + Math.atan2(strafe, forward);
    }

    public static boolean canSprint() {
        if (mc.player == null) return false;
        return mc.player.getFoodData().getFoodLevel() > 6 || mc.player.getAbilities().mayfly;
    }
}
