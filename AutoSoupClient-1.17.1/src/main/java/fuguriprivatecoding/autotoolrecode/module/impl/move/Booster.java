package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

@ModuleInfo(name = "Booster", category = Category.MOVE, description = "Ускоряет при прыжке.")
public class Booster extends Module {
    FloatSetting boost = new FloatSetting("Boost", this, 0.1f, 3f, 1f, 0.1f);
}
