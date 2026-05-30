package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;

@ModuleInfo(name = "TimeChanger", category = Category.VISUAL, description = "Меняет время в клиенте.")
public class TimeChanger extends Module {
    private long savedTime;
    @Override public void onEnable() { if (mc.level != null) savedTime = mc.level.getDayTime(); }
    @Override public void onEvent(Event event) {
        if (event instanceof TickEvent && mc.level != null) mc.level.setDayTime(6000); // noon
    }
    @Override public void onDisable() { if (mc.level != null) mc.level.setDayTime(savedTime); }
}
