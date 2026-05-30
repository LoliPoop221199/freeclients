package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

@ModuleInfo(name = "MoreSwing", category = Category.VISUAL, description = "Ускоряет анимацию замаха руки.")
public class MoreSwing extends Module {
    public final FloatSetting multiplier = new FloatSetting("Multiplier", this, 1f, 5f, 2f, 0.1f);
    public static MoreSwing instance;
    public MoreSwing() { instance = this; }
    @Override public void onEvent(Event event) {}
}
