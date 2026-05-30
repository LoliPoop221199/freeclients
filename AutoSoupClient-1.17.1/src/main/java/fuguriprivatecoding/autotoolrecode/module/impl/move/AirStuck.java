package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import net.minecraft.world.phys.Vec3;

@ModuleInfo(name = "AirStuck", category = Category.MOVE, description = "Зависание в воздухе.")
public class AirStuck extends Module {
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.player.isOnGround()) return;
        Vec3 v = mc.player.getDeltaMovement();
        mc.player.setDeltaMovement(0, 0, 0);
        if (v == null) return;
    }
}
