package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.event.PacketDirection;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;

@ModuleInfo(name = "Velocity", category = Category.COMBAT, description = "Уменьшает отдачу при получении урона.")
public class Velocity extends Module {

    Mode mode = new Mode("Mode", this)
        .addModes("Cancel", "Reduce").setMode("Cancel");

    FloatSetting horizontal = new FloatSetting("Horizontal", this,
        () -> mode.is("Reduce"), 0, 1, 0.5f, 0.01f);
    FloatSetting vertical = new FloatSetting("Vertical", this,
        () -> mode.is("Reduce"), 0, 1, 0.5f, 0.01f);

    @Override
    public void onEvent(Event event) {
        if (event instanceof PacketEvent e && e.getDirection() == PacketDirection.RECEIVE) {
            if (e.getPacket() instanceof ClientboundSetEntityMotionPacket pkt) {
                if (mc.player != null && pkt.getId() == mc.player.getId()) {
                    if (mode.is("Cancel")) {
                        e.cancel();
                    }
                }
            }
        }
    }
}
