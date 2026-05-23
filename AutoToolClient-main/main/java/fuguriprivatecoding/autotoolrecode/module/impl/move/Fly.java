package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.MotionEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.BlockBBEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.DoubleSlider;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import fuguriprivatecoding.autotoolrecode.utils.Utils;
import fuguriprivatecoding.autotoolrecode.utils.packet.PacketUtils;
import fuguriprivatecoding.autotoolrecode.utils.player.move.MoveUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.util.AxisAlignedBB;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static fuguriprivatecoding.autotoolrecode.utils.player.move.MoveUtils.isMoving;

@ModuleInfo(name = "Fly", category = Category.MOVE, description = "Позволяет вам летать.")
public class Fly extends Module {

    Mode mode = new Mode("Mode", this)
            .addModes("Vanilla", "GroundCollision", "PolarMotionY", "MineblazeDuels")
            .setMode("Vanilla");

    final FloatSetting speed = new FloatSetting("Speed", this, () -> mode.getMode().equalsIgnoreCase("Vanilla"), 0.1f, 1f, 0.6f, 0.1f) {};

    final FloatSetting mineblazeSpeed = new FloatSetting("MineeblazeSpeed", this, ()-> mode.getMode().equalsIgnoreCase("MineblazeDuels"), 0.1f, 5f, 2f, 0.1f) {};
    final FloatSetting upDownSpeed = new FloatSetting("MineblazeUpDownSpeed", this, ()-> mode.getMode().equalsIgnoreCase("MineblazeDuels"), 0.1f, 5f, 2f, 0.1f) {};
    final CheckBox cancelC0F = new CheckBox("CancelC0F", this, false);

    List<Packet> packets = new CopyOnWriteArrayList<>();

    private int ticksUntilStart;

    @Override
    public void onDisable() {
        reset();
    }

    private void reset() {
        if (!packets.isEmpty()) {
            packets.forEach(PacketUtils::sendPacket);
            packets.clear();
        }

        ticksUntilStart = 0;

        if (mode.is("Vanilla")) {
            mc.thePlayer.capabilities.flySpeed = 0.05f;
            mc.thePlayer.capabilities.isFlying = false;
            mc.thePlayer.stopMotion();
        }
    }

    @Override
    public void onEvent(Event event) {
        switch (mode.getMode()) {
            case "Vanilla" -> {
                if (event instanceof UpdateEvent) {
                    mc.thePlayer.capabilities.isFlying = true;
                    mc.thePlayer.capabilities.flySpeed = speed.getValue();
                }
            }

            case "MineblazeDuels" -> {
                if (event instanceof UpdateEvent) {
                    ticksUntilStart++;

                    if (ticksUntilStart % 3 == 0) {
                        mc.thePlayer.motionY = 0.075D;
                        if (mc.gameSettings.keyBindJump.isKeyDown()) mc.thePlayer.motionY = upDownSpeed.getValue();
                        if (mc.gameSettings.keyBindSneak.isKeyDown()) mc.thePlayer.motionY = -upDownSpeed.getValue();

                        if (MoveUtils.isMoving()) {
                            setSpeed(mineblazeSpeed.getValue());
                        } else {
                            setSpeed(0);
                        }
                    }
                }
            }

            case "GroundCollision" -> {
                if (event instanceof BlockBBEvent e) {
                    if (!mc.gameSettings.keyBindJump.isKeyDown() && mc.gameSettings.keyBindSneak.isKeyDown()) return;
                    AxisAlignedBB abb = new AxisAlignedBB(
                        -2.0, -1.0, -2.0,
                        2.0, 1.0, 2.0
                    ).offset(
                        e.getBlockPos().getX(),
                        e.getBlockPos().getY(),
                        e.getBlockPos().getZ()
                    );

                    e.setBoundingBox(abb);
                }
            }

            case "PolarMotionY" -> {
                if (event instanceof MotionEvent) {
                    mc.thePlayer.motionZ = 0;
                    mc.thePlayer.motionX = 0;
                    mc.thePlayer.motionY = 1;
                }
            }
        }

        if (event instanceof PacketEvent e && Utils.isWorldLoaded() && cancelC0F.isToggled()) {
            Packet packet = e.getPacket();

            if (packet instanceof C0FPacketConfirmTransaction) {
                packets.add(packet);
                e.cancel();
            }
        }
    }

    public static void setSpeed(double speed) {
        double forward = Minecraft.getMinecraft().gameSettings.keyBindForward.isKeyDown()
                ? 1.0
                : (Minecraft.getMinecraft().gameSettings.keyBindBack.isKeyDown() ? -1.0 : 0.0);
        double strafe = Minecraft.getMinecraft().gameSettings.keyBindLeft.isKeyDown()
                ? 1.0
                : (Minecraft.getMinecraft().gameSettings.keyBindRight.isKeyDown() ? -1.0 : 0.0);
        float yaw = mc.thePlayer.rotationYaw;

        if (isMoving()) {
            if (forward != 0.0) {
                if (strafe > 0.0) {
                    yaw += (float)(forward > 0.0 ? -45 : 45);
                } else if (strafe < 0.0) {
                    yaw += (float)(forward > 0.0 ? 45 : -45);
                }

                strafe = 0.0;
                if (forward > 0.0) {
                    forward = 1.0;
                } else if (forward < 0.0) {
                    forward = -1.0;
                }
            }

            double cos = Math.cos(Math.toRadians((double)(yaw + 89.5F)));
            double sin = Math.sin(Math.toRadians((double)(yaw + 89.5F)));
            mc.thePlayer.motionX = forward * speed * cos + strafe * speed * sin;
            mc.thePlayer.motionZ = forward * speed * sin - strafe * speed * cos;
        } else {
            mc.thePlayer.motionX = 0.0;
            mc.thePlayer.motionZ = 0.0;
        }
    }

    @Override
    public String getSuffix() {
        return mode.getMode();
    }
}