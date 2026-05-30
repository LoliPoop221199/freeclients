package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

@ModuleInfo(name = "FovModifier", category = Category.VISUAL, description = "Изменяет FOV игрока.")
public class FovModifier extends Module {
    public final FloatSetting fov = new FloatSetting("FOV", this, 30f, 180f, 90f, 1f);
    public static FovModifier instance;
    public FovModifier() { instance = this; }

    @Override public void onEvent(Event event) {
        if (event instanceof TickEvent && mc.options != null) {
            mc.options.fov = fov.getValue();
        }
    }
}
