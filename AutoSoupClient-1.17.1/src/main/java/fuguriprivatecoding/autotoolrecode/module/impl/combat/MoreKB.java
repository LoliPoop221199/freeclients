package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.event.PacketDirection;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.utils.packet.PacketUtils;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

@ModuleInfo(name = "MoreKB", category = Category.COMBAT, description = "Больше кноубэк противнику.")
public class MoreKB extends Module {
    public final FloatSetting horizontal = new FloatSetting("Horizontal", this, 0, 1, 0.3f, 0.01f);
    public final FloatSetting vertical = new FloatSetting("Vertical", this, 0, 1, 0.1f, 0.01f);

    @Override
    public void onEvent(Event event) {
        if (event instanceof PacketEvent e && e.getDirection() == PacketDirection.SEND) {
            if (e.getPacket() instanceof ServerboundInteractPacket) {
                // Additional knockback packet logic here
            }
        }
    }
}
