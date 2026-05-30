package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.MultiMode;

@ModuleInfo(name = "NoRender", category = Category.VISUAL, description = "Отключает рендер указанных эффектов.")
public class NoRender extends Module {
    public final MultiMode noRender = new MultiMode("Hide", this).addModes(
        "Fire", "Rain", "Particles", "Hurt", "Bobbing", "Sky", "Stars"
    );
    public static NoRender instance;
    public NoRender() { instance = this; }
    @Override public void onEvent(Event event) {}
}
