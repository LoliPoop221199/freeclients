package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import net.minecraft.world.phys.Vec3;

@ModuleInfo(name = "HighJump", category = Category.MOVE, description = "Прыгает выше.")
public class HighJump extends Module {
    final FloatSetting height = new FloatSetting("Height", this, 0.1f, 5f, 1.5f, 0.1f);

    @Override
    public void onEvent(Event event) {
        if (event instanceof UpdateEvent && mc.player.isOnGround()) {
            mc.player.setDeltaMovement(
                mc.player.getDeltaMovement().x,
                height.getValue() * 0.42f,
                mc.player.getDeltaMovement().z
            );
        }
    }
}
