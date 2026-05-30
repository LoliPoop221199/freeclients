package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

@ModuleInfo(name = "Phase", category = Category.PLAYER, description = "Базовая проходка сквозь блоки (Vanilla).")
public class Phase extends Module {
    @Override public void onEvent(Event event) {
        if (mc.player == null || mc.level == null) return;
        // Simple no-collision push — server-side validation will revert
        mc.player.noPhysics = true;
    }
    @Override public void onDisable() { if (mc.player != null) mc.player.noPhysics = false; }
}
