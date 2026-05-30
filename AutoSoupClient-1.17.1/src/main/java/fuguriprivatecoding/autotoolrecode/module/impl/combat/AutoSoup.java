package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.LegitClickTimingEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.DoubleSlider;
import fuguriprivatecoding.autotoolrecode.utils.player.inventory.InventoryUtils;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;

@ModuleInfo(name = "AutoSoup", category = Category.COMBAT, description = "Автоматический хил супами")
public class AutoSoup extends Module {

    DoubleSlider health = new DoubleSlider("Health", this, 1, 20, 9, 1);
    DoubleSlider useDelay = new DoubleSlider("UseDelay", this, 0, 20, 9, 1);
    DoubleSlider dropDelay = new DoubleSlider("DropDelay", this, 0, 20, 9, 1);
    DoubleSlider switchDelay = new DoubleSlider("SwitchDelay", this, 0, 20, 9, 1);
    final CheckBox refill = new CheckBox("Refill", this, true);
    DoubleSlider refillDelay = new DoubleSlider("RefillDelay", this, refill::isToggled, 0, 20, 9, 1);

    private final StopWatch soupTimer = new StopWatch();
    private final StopWatch useTimer = new StopWatch();
    private final StopWatch dropTimer = new StopWatch();

    private int soupSwitchTime = 0;
    private int soupUseTime = 0;
    private int soupDropTime = 0;
    private boolean switchBack;
    private int lastSoupSlot;

    @Override
    public void onEvent(Event event) {
        if (mc.screen == null) {
            if (event instanceof LegitClickTimingEvent) {
                if (soupTimer.reachedMS(soupSwitchTime * 50L)) {
                    if (switchBack) {
                        mc.player.getInventory().selected = lastSoupSlot;
                        switchBack = false;
                        soupSwitchTime = switchDelay.getRandomizedIntValue();
                        soupUseTime = useDelay.getRandomizedIntValue();
                        soupDropTime = dropDelay.getRandomizedIntValue();
                        soupTimer.reset();
                        useTimer.reset();
                        dropTimer.reset();
                    }

                    int soupSlot = getSoupSlot();
                    if (soupSlot != -1 && mc.player.getHealth() < health.getRandomizedDoubleValue()) {
                        lastSoupSlot = mc.player.getInventory().selected;
                        mc.player.getInventory().selected = soupSlot;

                        if (useTimer.reachedMS(soupUseTime * 50L)) {
                            mc.gameMode.useItem(mc.player, mc.level, InteractionHand.MAIN_HAND);
                            if (dropTimer.reachedMS(soupDropTime * 50L)) {
                                mc.player.drop(mc.player.getMainHandItem(), false);
                            }
                        }

                        switchBack = true;
                        soupSwitchTime = switchDelay.getRandomizedIntValue();
                        soupTimer.reset();
                    }
                } else if (mc.player.getMainHandItem().getItem() == Items.BOWL) {
                    mc.player.drop(mc.player.getMainHandItem(), false);
                }
            }
        }
    }

    private int getSoupSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == Items.MUSHROOM_STEW) {
                if (i != mc.player.getInventory().selected) return i;
            }
        }
        return -1;
    }
}
