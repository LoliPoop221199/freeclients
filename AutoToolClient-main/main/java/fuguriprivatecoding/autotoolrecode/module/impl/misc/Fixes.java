package fuguriprivatecoding.autotoolrecode.module.impl.misc;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import de.florianmichael.vialoadingbase.ViaLoadingBase;
import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.PacketDirection;
import fuguriprivatecoding.autotoolrecode.event.events.player.MotionEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.MultiMode;
import fuguriprivatecoding.autotoolrecode.utils.packet.PacketUtils;
import fuguriprivatecoding.autotoolrecode.utils.player.move.MoveUtils;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;

@ModuleInfo(name = "Fixes", category = Category.MISC, description = "Убирает задержки механики майнкрафта.")
public class Fixes extends Module {

    public MultiMode fixes = new MultiMode("Fixes", this)
            .add("ClickDelay", true)
            .add("SaveMoveKeys", true)
            .add("JumpDelay", true)
            .add("FastWorldLoading", true)
            .add("Polar-1.17", false);

    IntegerSetting jumpChance = new IntegerSetting("JumpChance", this, 0, 100, 100);

    boolean wasInGui = false;

    @Override
    public void onEvent(Event event) {
        if (mc.thePlayer == null && mc.theWorld == null) return;

        if (event instanceof PacketEvent e && e.getDirection() == PacketDirection.OUTGOING && fixes.get("Polar-1.17") && ViaLoadingBase.getInstance().getTargetVersion().newerThanOrEqualTo(ProtocolVersion.v1_17)) {
            if (e.getPacket() instanceof C08PacketPlayerBlockPlacement) {
                e.cancel();

                PacketUtils.sendPacket(new C03PacketPlayer.C06PacketPlayerPosLook(
                        mc.thePlayer.posX,
                        mc.thePlayer.posY,
                        mc.thePlayer.posZ,
                        mc.thePlayer.rotationYaw,
                        mc.thePlayer.rotationPitch,
                        mc.thePlayer.onGround
                ));

                PacketUtils.sendPacket(e.getPacket());
            }
        }
        if (event instanceof MotionEvent e && e.getType() == MotionEvent.Type.PRE) {
            if (fixes.get("ClickDelay")) mc.leftClickCounter = -1;
            if (fixes.get("SaveMoveKeys")) {
                if (wasInGui && mc.currentScreen == null) MoveUtils.updateControls();
                wasInGui = mc.currentScreen == null;
            }

            if (fixes.get("JumpDelay") && Math.random() <= jumpChance.getValue() / 100f) {
                mc.thePlayer.jumpTicks = 0;
            }
        }
    }
}
