package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;

@ModuleInfo(name = "InventoryManager", category = Category.PLAYER, description = "Альтернатива InvManager со старым поведением.")
public class InventoryManager extends Module {
    @Override public void onEvent(Event event) { /* delegated to InvManager */ }
}
