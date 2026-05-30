package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;

@ModuleInfo(name = "ChestStealer", category = Category.PLAYER, description = "Автоматически забирает вещи из сундука.")
public class ChestStealer extends Module {

    private final IntegerSetting clickDelay = new IntegerSetting("ClickDelay", this, 0, 500, 100);
    private final IntegerSetting startDelay = new IntegerSetting("StartDelay", this, 0, 1000, 200);
    private final CheckBox autoClose = new CheckBox("AutoClose", this, true);

    private final StopWatch clickTimer = new StopWatch();
    private final StopWatch openTimer = new StopWatch();
    private boolean opened;

    @Override
    public void onEnable() { opened = false; openTimer.reset(); }

    @Override
    public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.gameMode == null) return;

        if (!(mc.screen instanceof ContainerScreen screen)) {
            opened = false;
            openTimer.reset();
            return;
        }
        ChestMenu menu = screen.getMenu();

        if (!opened) { opened = true; openTimer.reset(); return; }
        if (!openTimer.reachedMS(startDelay.getValue())) return;
        if (!clickTimer.reachedMS(clickDelay.getValue())) return;

        int chestSize = menu.getRowCount() * 9;
        Slot target = null;
        for (int i = 0; i < chestSize; i++) {
            Slot slot = menu.getSlot(i);
            if (!slot.getItem().isEmpty()) { target = slot; break; }
        }

        if (target == null) {
            if (autoClose.isToggled()) mc.player.closeContainer();
            return;
        }

        mc.gameMode.handleInventoryMouseClick(menu.containerId, target.index, 0, ClickType.QUICK_MOVE, mc.player);
        clickTimer.reset();
    }
}
