package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.mixin.accessor.TimerAccessor;

@ModuleInfo(name = "Timer2", category = Category.MOVE, description = "Альтернативный таймер.")
public class Timer2 extends Module {
    final FloatSetting speed = new FloatSetting("Speed", this, 0.1f, 10f, 2f, 0.01f);

    @Override
    public void onDisable() {
        try { TimerAccessor.setTimerSpeed(1.0f); } catch (Throwable ignored) {}
    }

    @Override
    public void onEvent(Event event) {
        if (event instanceof UpdateEvent) {
            try { TimerAccessor.setTimerSpeed(speed.getValue()); } catch (Throwable ignored) {}
        }
    }
}
