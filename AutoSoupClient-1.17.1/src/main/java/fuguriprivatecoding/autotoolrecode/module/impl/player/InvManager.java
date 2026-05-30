package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.*;

@ModuleInfo(name = "InvManager", category = Category.PLAYER, description = "Сортирует инвентарь и выкидывает мусор.")
public class InvManager extends Module {
    private final IntegerSetting delay = new IntegerSetting("Delay", this, 0, 1000, 200);
    private final StopWatch t = new StopWatch();
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.gameMode == null) return;
        if (mc.screen != null) return;
        if (!t.reachedMS(delay.getValue())) return;
        var inv = mc.player.getInventory();
        for (int i = 9; i < 36; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && isJunk(s.getItem())) {
                mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, i + 0, 1, ClickType.THROW, mc.player);
                t.reset();
                return;
            }
        }
    }
    private boolean isJunk(Item i) {
        return i == Items.ROTTEN_FLESH || i == Items.POISONOUS_POTATO || i == Items.BOWL || i == Items.STICK;
    }
}
