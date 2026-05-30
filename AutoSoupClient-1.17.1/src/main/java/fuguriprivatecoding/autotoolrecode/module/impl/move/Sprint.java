package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.SprintEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;

@ModuleInfo(name = "Sprint", category = Category.MOVE, description = "Всегда спринт.")
public class Sprint extends Module {

    Mode mode = new Mode("Mode", this)
        .addModes("Omni", "Legit").setMode("Omni");

    @Override
    public void onEvent(Event event) {
        if (event instanceof UpdateEvent) {
            boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
                || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
            if (moving || mode.is("Omni")) {
                mc.player.setSprinting(true);
            }
        }
    }
}
