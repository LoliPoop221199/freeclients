package fuguriprivatecoding.autotoolrecode.utils.player.inventory;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.world.item.ItemStack;

public class InventoryUtils implements Imports {
    public static final int EXCLUDE_ARMOR_BEGIN = 9;
    public static final int ONLY_HOT_BAR_BEGIN = 36;

    public static ItemStack getStack(int slot) {
        if (mc.player == null) return ItemStack.EMPTY;
        return mc.player.getInventory().getItem(slot);
    }

    public static int getHotbarSlot() {
        if (mc.player == null) return 0;
        return mc.player.getInventory().selected;
    }

    public static void setHotbarSlot(int slot) {
        if (mc.player != null) mc.player.getInventory().selected = slot;
    }
}
