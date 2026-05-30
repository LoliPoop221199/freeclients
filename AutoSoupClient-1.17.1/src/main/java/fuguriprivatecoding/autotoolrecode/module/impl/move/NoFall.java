package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.FallDistanceEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

@ModuleInfo(name = "NoFall", category = Category.MOVE)
public class NoFall extends Module {

    Mode modes = new Mode("NoFallModes", this)
        .addModes("Vanilla", "Packet").setMode("Vanilla");

    @Override
    public void onEvent(Event event) {
        if (event instanceof FallDistanceEvent) {
            if (modes.is("Vanilla")) {
                event.cancel();
            }
        }
    }
}
