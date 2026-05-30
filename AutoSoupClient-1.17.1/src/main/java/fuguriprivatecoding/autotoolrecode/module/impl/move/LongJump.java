package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;

@ModuleInfo(name = "LongJump", category = Category.MOVE, description = "Прыжок на дальнее расстояние.")
public class LongJump extends Module {
    Mode mode = new Mode("Mode", this).addModes("Vanilla").setMode("Vanilla");
    FloatSetting boost = new FloatSetting("Boost", this, 0.1f, 5f, 2f, 0.1f);
}
