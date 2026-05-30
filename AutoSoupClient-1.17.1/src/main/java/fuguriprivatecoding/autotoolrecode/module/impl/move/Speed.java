package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import fuguriprivatecoding.autotoolrecode.utils.player.move.MoveUtils;
import net.minecraft.world.phys.Vec3;

@ModuleInfo(name = "Speed", category = Category.MOVE, description = "Позволяет двигаться быстрее.")
public class Speed extends Module {

    public Mode mode = new Mode("Mode", this)
        .addModes("Vanilla", "Strafe").setMode("Vanilla");

    public FloatSetting speed = new FloatSetting("Speed", this, 1f, 10f, 5f, 0.1f);
    public CheckBox jump = new CheckBox("Jump", this, false);

    @Override
    public void onDisable() {
        if (mc.player != null) mc.player.setDeltaMovement(0, mc.player.getDeltaMovement().y, 0);
    }

    @Override
    public void onEvent(Event event) {
        if (event instanceof UpdateEvent && MoveUtils.isMoving()) {
            if (mode.is("Strafe")) {
                MoveUtils.setSpeed(speed.getValue() / 20.0);
            } else {
                Vec3 dm = mc.player.getDeltaMovement();
                double h = Math.sqrt(dm.x * dm.x + dm.z * dm.z);
                if (h < speed.getValue() / 20.0) {
                    MoveUtils.setSpeed(speed.getValue() / 20.0);
                }
            }

            if (jump.isToggled() && mc.player.isOnGround()) {
                mc.player.jumpFromGround();
            }
        }
    }

    @Override
    public String getSuffix() { return mode.getMode(); }
}
