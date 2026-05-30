package fuguriprivatecoding.autotoolrecode.module.impl.legit;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

@ModuleInfo(name = "BridgeAssist", category = Category.LEGIT, description = "Сжимает шифт на краю блока.")
public class BridgeAssist extends Module {
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.level == null || !mc.player.isOnGround()) return;
        Vec3 p = mc.player.position();
        BlockPos ahead = new BlockPos(p.x + Math.signum(mc.player.getDeltaMovement().x) * 0.3, p.y - 1, p.z + Math.signum(mc.player.getDeltaMovement().z) * 0.3);
        if (mc.level.getBlockState(ahead).getMaterial().isReplaceable()) {
            mc.options.keyShift.setDown(true);
        }
    }
    @Override public void onDisable() { if (mc.options != null) mc.options.keyShift.setDown(false); }
}
