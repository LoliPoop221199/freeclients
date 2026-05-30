package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.utils.rotation.CameraRot;
import fuguriprivatecoding.autotoolrecode.utils.rotation.Rot;
import fuguriprivatecoding.autotoolrecode.utils.rotation.RotUtils;
import fuguriprivatecoding.autotoolrecode.utils.target.TargetStorage;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

@ModuleInfo(name = "RotationHandler", category = Category.COMBAT, description = "Управляет углами обзора.")
public class RotationHandler extends Module {
    final CheckBox silent = new CheckBox("Silent", this, true);
    final FloatSetting yawSpeed = new FloatSetting("YawSpeed", this, 1, 180, 90, 1);
    final FloatSetting pitchSpeed = new FloatSetting("PitchSpeed", this, 1, 180, 90, 1);

    @Override
    public void onEvent(Event event) {
        if (event instanceof TickEvent) {
            LivingEntity target = TargetStorage.getTarget();
            if (target == null) return;

            Vec3 center = target.getBoundingBox().getCenter();
            Rot needed = RotUtils.getRotationToPoint(center);
            Rot current = new Rot(mc.player.getYRot(), mc.player.getXRot());
            Rot delta = current.deltaTo(needed);
            delta.limit(new Rot(yawSpeed.getValue(), pitchSpeed.getValue()));
            delta.fix();

            float newYaw = mc.player.getYRot() + delta.getYaw();
            float newPitch = mc.player.getXRot() + delta.getPitch();

            if (silent.isToggled()) {
                CameraRot.INST.setYaw(newYaw);
                CameraRot.INST.setPitch(newPitch);
            } else {
                mc.player.setYRot(newYaw);
                mc.player.setXRot(newPitch);
            }
        }
    }
}
