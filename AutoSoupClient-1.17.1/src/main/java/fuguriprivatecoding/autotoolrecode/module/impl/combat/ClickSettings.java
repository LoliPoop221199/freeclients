package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.DoubleSlider;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;

@ModuleInfo(name = "ClickSettings", category = Category.COMBAT, description = "Настройки кликов.")
public class ClickSettings extends Module {
    public final DoubleSlider cps = new DoubleSlider("CPS", this, 1, 20, 12, 0.5);
    public final DoubleSlider cpsDeviation = new DoubleSlider("CPSDeviation", this, 0, 5, 1, 0.1);
    public final IntegerSetting inventoryCps = new IntegerSetting("InventoryCPS", this, 1, 20, 8);
}
