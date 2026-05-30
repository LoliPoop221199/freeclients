package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

@ModuleInfo(name = "FastLadder", category = Category.MOVE, description = "Ускоренное лазание по лестницам.")
public class FastLadder extends Module {
    private final FloatSetting speed = new FloatSetting("Speed", this, 0.1f, 1f, 0.3f, 0.01f);
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null) return;
        if (mc.player.onClimbable() && mc.options.keyUp.isDown()) {
            mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, speed.getValue(), mc.player.getDeltaMovement().z);
        }
    }
}
