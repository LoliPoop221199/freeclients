package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.mixin.accessor.TimerAccessor;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;

@ModuleInfo(name = "Timer", category = Category.MOVE, description = "Изменяет скорость тиков игры.")
public class Timer extends Module {
    public final FloatSetting timerSpeed = new FloatSetting("Speed", this, 0.1f, 10f, 1.0f, 0.01f);

    @Override
    public void onDisable() {
        // Reset timer via accessor mixin
        try {
            TimerAccessor.setTimerSpeed(1.0f);
        } catch (Throwable ignored) {}
    }

    @Override
    public void onEnable() {
        applyTimer();
    }

    public void applyTimer() {
        try {
            TimerAccessor.setTimerSpeed(timerSpeed.getValue());
        } catch (Throwable ignored) {}
    }

    @Override
    public String getSuffix() {
        return timerSpeed.getValue() + "x";
    }
}
