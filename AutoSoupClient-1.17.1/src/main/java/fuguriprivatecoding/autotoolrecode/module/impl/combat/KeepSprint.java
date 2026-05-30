package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.ChangeSprintEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;

@ModuleInfo(name = "KeepSprint", category = Category.COMBAT, description = "Не останавливает спринт при ударе.")
public class KeepSprint extends Module {
    @Override
    public void onEvent(Event event) {
        if (event instanceof ChangeSprintEvent e) {
            if (!e.isSprinting()) e.cancel();
        }
    }
}
