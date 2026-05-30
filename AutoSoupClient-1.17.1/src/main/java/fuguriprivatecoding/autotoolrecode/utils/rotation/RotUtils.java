package fuguriprivatecoding.autotoolrecode.utils.rotation;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class RotUtils implements Imports {

    public static Rot getRotationToPoint(Vec3 point) {
        if (mc.player == null) return new Rot();
        Vec3 eyes = mc.player.getEyePosition(1f);
        double dx = point.x - eyes.x;
        double dy = point.y - eyes.y;
        double dz = point.z - eyes.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, dist));
        return new Rot(yaw, pitch);
    }

    public static Rot getNearestRotation(Rot current, AABB box) {
        Vec3 eyes = mc.player == null ? Vec3.ZERO : mc.player.getEyePosition(1f);
        double cx = Math.max(box.minX, Math.min(box.maxX, eyes.x));
        double cy = Math.max(box.minY, Math.min(box.maxY, eyes.y));
        double cz = Math.max(box.minZ, Math.min(box.maxZ, eyes.z));
        return getRotationToPoint(new Vec3(cx, cy, cz));
    }

    public static Rot getBestRotation(AABB box) {
        Vec3 center = new Vec3(
            (box.minX + box.maxX) / 2,
            (box.minY + box.maxY) / 2,
            (box.minZ + box.maxZ) / 2
        );
        return getRotationToPoint(center);
    }

    public static AABB getHitBox(LivingEntity entity, int hSize, int vSize) {
        AABB base = entity.getBoundingBox();
        double hw = (base.maxX - base.minX) * hSize / 100.0;
        double hh = (base.maxY - base.minY) * vSize / 100.0;
        double cx = (base.minX + base.maxX) / 2;
        double cy = (base.minY + base.maxY) / 2;
        double cz = (base.minZ + base.maxZ) / 2;
        return new AABB(cx - hw / 2, cy - hh / 2, cz - hw / 2, cx + hw / 2, cy + hh / 2, cz + hw / 2);
    }

    public static double getFovToEntity(LivingEntity entity) {
        if (mc.player == null) return 180;
        Vec3 center = entity.getBoundingBox().getCenter();
        Rot needed = getRotationToPoint(center);
        float dy = needed.getYaw() - mc.player.getYRot();
        float dp = needed.getPitch() - mc.player.getXRot();
        while (dy > 180) dy -= 360;
        while (dy < -180) dy += 360;
        return Math.sqrt(dy * dy + dp * dp);
    }

    public static Vec3 getBestHitVec(AABB box) {
        return box.getCenter();
    }

    public static Rot getPossibleBestRotation(Rot current, AABB box) {
        return getBestRotation(box);
    }

    public static Vec3[] getPoints(AABB bb) {
        return new Vec3[]{
            new Vec3(bb.minX, bb.minY, bb.minZ),
            new Vec3(bb.maxX, bb.minY, bb.minZ),
            new Vec3(bb.minX, bb.maxY, bb.minZ),
            new Vec3(bb.maxX, bb.maxY, bb.minZ),
            new Vec3(bb.minX, bb.minY, bb.maxZ),
            new Vec3(bb.maxX, bb.minY, bb.maxZ),
            new Vec3(bb.minX, bb.maxY, bb.maxZ),
            new Vec3(bb.maxX, bb.maxY, bb.maxZ)
        };
    }
}
