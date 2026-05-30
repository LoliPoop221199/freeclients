package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.DoubleSlider;

@ModuleInfo(name = "Regen", category = Category.PLAYER, description = "Прижимает шифт для быстрого реген хп.")
public class Regen extends Module {
    public final DoubleSlider minHp = new DoubleSlider("MinHP", this, 1, 20, 19, 1);
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null) return;
        if (mc.player.getHealth() < minHp.getValue() && mc.player.getFoodData().getFoodLevel() >= 18) {
            mc.options.keyShift.setDown(true);
        }
    }
    @Override public void onDisable() { if (mc.options != null) mc.options.keyShift.setDown(false); }
}
