package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.SlowDownEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import fuguriprivatecoding.autotoolrecode.setting.impl.MultiMode;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.UseAnim;

@ModuleInfo(name = "NoSlow", category = Category.MOVE, description = "Не замедляет при использовании предмета.")
public class NoSlow extends Module {

    Mode mode = new Mode("Mode", this)
        .addModes("Vanilla", "Grim").setMode("Vanilla");

    MultiMode itemToSlow = new MultiMode("Items To Slow", this)
        .addModes("Sword", "Consumable", "Bow");

    FloatSetting strafeSlow = new FloatSetting("Strafe Slow", this, 0f, 1f, 1f, 0.01f);
    FloatSetting forwardSlow = new FloatSetting("Forward Slow", this, 0f, 1f, 1f, 0.01f);

    @Override
    public void onEvent(Event event) {
        if (event instanceof SlowDownEvent e && mc.player.isUsingItem()) {
            boolean isSword = mc.player.getMainHandItem().getItem() instanceof SwordItem;
            boolean isBow   = mc.player.getMainHandItem().getItem() instanceof BowItem;
            boolean isFood  = mc.player.getMainHandItem().getUseAnimation() == UseAnim.EAT ||
                              mc.player.getMainHandItem().getUseAnimation() == UseAnim.DRINK;

            if ((isSword && itemToSlow.get("Sword")) ||
                (isFood  && itemToSlow.get("Consumable")) ||
                (isBow   && itemToSlow.get("Bow"))) {
                e.setForward(forwardSlow.getValue());
                e.setStrafe(strafeSlow.getValue());
            }
        }
    }
}
