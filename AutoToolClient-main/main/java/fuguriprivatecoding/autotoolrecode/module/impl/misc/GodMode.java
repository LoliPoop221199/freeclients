package fuguriprivatecoding.autotoolrecode.module.impl.misc;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.PacketDirection;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import net.minecraft.network.play.client.C03PacketPlayer;

@ModuleInfo(
        name = "GodMode",
        category = Category.MISC,
        description = "GodMode сука blyat"
)
public class GodMode extends Module {
    Mode mode = new Mode("Mode", this)
            .addModes("C06Spoof");

    private boolean toggleTick = false;

    @Override
    public void onEnable() {
        toggleTick = false;
    }

    @Override
    public void onEvent(Event event) {
        if (mc.thePlayer == null || mc.theWorld == null) return;

        if (event instanceof PacketEvent e) {
            if (e.getPacket() instanceof C03PacketPlayer packet) {
                if (!(e.getPacket() instanceof C03PacketPlayer.C06PacketPlayerPosLook)) {
                    e.cancel();

                    C03PacketPlayer.C06PacketPlayerPosLook c06 = new C03PacketPlayer.C06PacketPlayerPosLook(
                            mc.thePlayer.posX,
                            mc.thePlayer.posY,
                            mc.thePlayer.posZ,
                            mc.thePlayer.rotationYaw,
                            mc.thePlayer.rotationPitch,
                            false
                    );

                    mc.getNetHandler().addToSendQueue(c06);
                }
            }
        }
    }
}
