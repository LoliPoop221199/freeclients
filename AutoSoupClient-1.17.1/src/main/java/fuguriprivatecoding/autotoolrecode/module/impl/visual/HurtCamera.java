package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;

@ModuleInfo(name = "HurtCamera", category = Category.VISUAL, description = "Отключает дрожание камеры при получении урона.")
public class HurtCamera extends Module {
    public static boolean enabled;
    @Override public void onEnable()  { enabled = true; }
    @Override public void onDisable() { enabled = false; }
    @Override public void onEvent(Event event) {}
}
