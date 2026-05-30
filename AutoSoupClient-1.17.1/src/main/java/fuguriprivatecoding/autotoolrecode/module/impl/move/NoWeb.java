package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.level.block.Blocks;

@ModuleInfo(name = "NoWeb", category = Category.MOVE, description = "Отключает замедление в паутине.")
public class NoWeb extends Module {
    private final Mode mode = new Mode("Mode", this).addModes("Vanilla", "Packet").setMode("Vanilla");

    @Override public void onEvent(Event event) {
        if (mc.player == null || mc.level == null) return;
        if (event instanceof TickEvent && mode.is("Vanilla")) {
            var bs = mc.level.getBlockState(mc.player.blockPosition());
            if (bs.is(Blocks.COBWEB)) {
                mc.player.setDeltaMovement(mc.player.getDeltaMovement().x * 5, mc.player.getDeltaMovement().y, mc.player.getDeltaMovement().z * 5);
            }
        }
        if (event instanceof PacketEvent e && mode.is("Packet")) {
            if (e.getPacket() instanceof ServerboundMovePlayerPacket.Pos pkt) {
                // Stub: packet-based bypass; logic depends on anticheat
            }
        }
    }
}
