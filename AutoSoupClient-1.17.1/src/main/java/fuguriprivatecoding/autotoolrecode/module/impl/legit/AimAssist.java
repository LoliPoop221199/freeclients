package fuguriprivatecoding.autotoolrecode.module.impl.legit;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.utils.rotation.Rot;
import fuguriprivatecoding.autotoolrecode.utils.rotation.RotUtils;
import fuguriprivatecoding.autotoolrecode.utils.target.TargetStorage;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "AimAssist", category = Category.LEGIT, description = "Мягко доводит прицел до цели.")
public class AimAssist extends Module {
    private final FloatSetting fov   = new FloatSetting("FOV", this, 5f, 90f, 30f, 0.5f);
    private final FloatSetting range = new FloatSetting("Range", this, 3f, 8f, 4.5f, 0.1f);
    private final FloatSetting yawSpeed = new FloatSetting("YawSpeed", this, 1f, 30f, 8f, 0.1f);
    private final FloatSetting pitchSpeed = new FloatSetting("PitchSpeed", this, 1f, 30f, 8f, 0.1f);
    private final FloatSetting onlyWhileHolding = new FloatSetting("OnlyClickHold", this, 0f, 1f, 1f, 1f);

    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.level == null) return;
        if (onlyWhileHolding.getValue() > 0.5f &&
            GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) return;

        LivingEntity tgt = findTarget();
        TargetStorage.setTarget(tgt);
        if (tgt == null) return;

        Vec3 c = tgt.getBoundingBox().getCenter();
        Rot need = RotUtils.getRotationToPoint(c);
        Rot cur  = new Rot(mc.player.getYRot(), mc.player.getXRot());
        Rot d    = cur.deltaTo(need);
        d.limit(new Rot(yawSpeed.getValue(), pitchSpeed.getValue()));
        d.fix();
        mc.player.setYRot(mc.player.getYRot() + d.getYaw());
        mc.player.setXRot(mc.player.getXRot() + d.getPitch());
    }

    private LivingEntity findTarget() {
        LivingEntity best = null; double bestFov = fov.getValue();
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive()) continue;
            if (le.distanceTo(mc.player) > range.getValue()) continue;
            double f = RotUtils.getFovToEntity(le);
            if (f < bestFov) { bestFov = f; best = le; }
        }
        return best;
    }
}
