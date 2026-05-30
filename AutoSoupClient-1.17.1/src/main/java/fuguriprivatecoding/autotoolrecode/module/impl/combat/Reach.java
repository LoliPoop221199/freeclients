package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

@ModuleInfo(name = "Reach", category = Category.COMBAT, description = "Увеличивает дальность атаки.")
public class Reach extends Module {
    public final FloatSetting reach = new FloatSetting("Reach", this, 3, 6, 3.5f, 0.1f);
    public final FloatSetting blockReach = new FloatSetting("BlockReach", this, 3, 6, 4.5f, 0.1f);
}
