package fuguriprivatecoding.autotoolrecode.module.impl.legit;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.DoubleSlider;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ClickType;

@ModuleInfo(name = "InvClicker", category = Category.LEGIT, description = "Случайный клик по инвентарю при открытии.")
public class InvClicker extends Module {
    private final DoubleSlider delay = new DoubleSlider("Delay", this, 50, 1000, 250, 10);
    private final StopWatch t = new StopWatch();
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (!(mc.screen instanceof InventoryScreen scr)) return;
        if (mc.player == null || mc.gameMode == null) return;
        if (!t.reachedMS((long)delay.getValue())) return;
        var menu = scr.getMenu();
        int hot = 9 + (int)(Math.random() * 27);
        if (hot < menu.slots.size() && !menu.getSlot(hot).getItem().isEmpty()) {
            mc.gameMode.handleInventoryMouseClick(menu.containerId, hot, 0, ClickType.PICKUP, mc.player);
            t.reset();
        }
    }
}
