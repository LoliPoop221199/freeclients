package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;

@ModuleInfo(name = "ItemPhysics", category = Category.VISUAL, description = "Вращающиеся предметы на земле.")
public class ItemPhysics extends Module {
    public static boolean enabled;
    @Override public void onEnable()  { enabled = true; }
    @Override public void onDisable() { enabled = false; }
    @Override public void onEvent(Event event) {}
}
