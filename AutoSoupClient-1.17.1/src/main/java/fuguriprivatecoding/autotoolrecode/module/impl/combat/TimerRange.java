package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

@ModuleInfo(name = "TimerRange", category = Category.COMBAT, description = "Изменяет скорость игры для расширенного рейнджа.")
public class TimerRange extends Module {
    public final FloatSetting timerSpeed = new FloatSetting("TimerSpeed", this, 0.1f, 4f, 1.0f, 0.01f);

    public static int balance = 0;

    public static boolean needSnap() {
        return false;
    }

    @Override
    public void onDisable() {
        balance = 0;
    }
}
