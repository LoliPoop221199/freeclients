package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;

@ModuleInfo(name = "Fly", category = Category.MOVE, description = "Позволяет летать.")
public class Fly extends Module {

    Mode mode = new Mode("Mode", this)
        .addModes("Vanilla", "GroundCollision").setMode("Vanilla");

    final FloatSetting speed = new FloatSetting("Speed", this,
        () -> mode.is("Vanilla"), 0.1f, 2f, 0.6f, 0.1f);

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.getAbilities().flying = false;
            mc.player.setDeltaMovement(0, 0, 0);
        }
    }

    @Override
    public void onEvent(Event event) {
        if (event instanceof UpdateEvent) {
            if (mode.is("Vanilla")) {
                mc.player.getAbilities().flying = true;
            }
        }
    }

    @Override
    public String getSuffix() { return mode.getMode(); }
}
