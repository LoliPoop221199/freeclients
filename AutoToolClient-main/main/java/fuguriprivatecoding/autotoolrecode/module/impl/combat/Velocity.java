package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.PacketDirection;
import fuguriprivatecoding.autotoolrecode.event.events.player.MotionEvent;
import fuguriprivatecoding.autotoolrecode.event.events.player.MoveButtonEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.event.events.player.AttackEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.handle.Player;
import fuguriprivatecoding.autotoolrecode.setting.impl.*;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.utils.packet.PacketUtils;
import net.minecraft.block.BlockAir;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.server.*;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

import java.util.Queue;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static fuguriprivatecoding.autotoolrecode.utils.player.move.MoveUtils.isMoving;

@ModuleInfo(name = "Velocity", category = Category.COMBAT, description = "Позволяет откидыватся меньше.")
public class Velocity extends Module {

    final Mode mode = new Mode("Mode", this)
            .addModes("Cancel", "Jump", "Intave", "PolarTest", "PolarTest2", "PolarStrongReduce")
            .setMode("Cancel");

    final IntegerSetting horizontal = new IntegerSetting("Horizontal", this,() -> mode.is("Cancel"), -100, 100, 0);
    final IntegerSetting vertical = new IntegerSetting("Vertical", this,() -> mode.is("Cancel"), 0, 100, 100);

    final CheckBox onlyOnLadder = new CheckBox("OnlyOnLadder", this, () -> mode.is("Cancel"), false);

    final FloatSetting intaveXZ = new FloatSetting("IntaveXZ", this, () -> mode.is("Intave"),0,1,0.6f, 0.01f);
    final CheckBox intaveJump = new CheckBox("IntaveJump", this, () -> mode.is("Intave"));

    final IntegerSetting jumpChance = new IntegerSetting("Chance", this, () -> mode.is("Jump") || (mode.is("Intave") && intaveJump.isToggled()), 0,100,80);

    final CheckBox polarStrict = new CheckBox("PolarStrict", this, () -> mode.is("PolarTest"), true);

    private boolean expectingS08 = false;
    private final LinkedBlockingQueue<Packet<?>> packetQueue = new LinkedBlockingQueue<>();
    private final Random rand = new Random();

    private final LinkedBlockingQueue<DelayedC0F> c0fQueue = new LinkedBlockingQueue<>();
    private boolean gotVelocity = false;

    private final Queue<Packet<INetHandlerPlayClient>> polarPackets = new ConcurrentLinkedQueue<>();
    private boolean setback = false;
    private double startYPos = 0;
    private int transactionCounts = 0;
    private final int maxTransactions = 2;

    @Override
    public void onDisable() {
        expectingS08 = false;
        while (!packetQueue.isEmpty()) {
            PacketUtils.sendPacket(packetQueue.poll());
        }
        releasePolar();
        super.onDisable();
    }

    @Override
    public void onEnable() {
        setback = false;
        polarPackets.clear();
        transactionCounts = 0;
    }
    @Override
    public void onEvent(Event event) {
        switch (mode.getMode()) {
            case "PolarStrongReduce" -> {
                if (event instanceof PacketEvent e) {
                    if (e.getPacket() instanceof S12PacketEntityVelocity s12 && s12.getId() == mc.thePlayer.getEntityId()) {
                        gotVelocity = true;
                        e.cancel();
                        double minY = mc.thePlayer.getEntityBoundingBox().minY;
                        double flooredY = MathHelper.floor_double(minY);
                        double ceilY = MathHelper.ceiling_double_int(minY);

                        if (Math.abs(flooredY - minY) < 1e-4) {
                            mc.thePlayer.getEntityBoundingBox().minY = flooredY;
                        } else if (Math.abs(ceilY - minY) < 1e-4) {
                            mc.thePlayer.getEntityBoundingBox().minY = ceilY;
                        }

                        PacketUtils.sendPacket(new C03PacketPlayer.C06PacketPlayerPosLook(
                                mc.thePlayer.posX,
                                mc.thePlayer.posY,
                                mc.thePlayer.posZ,
                                mc.thePlayer.rotationYaw,
                                mc.thePlayer.rotationPitch,
                                mc.thePlayer.onGround
                        ));
                    }

                    if (e.getDirection() == PacketDirection.OUTGOING) {
                        if (e.getPacket() instanceof C03PacketPlayer c03) {
                            if (c03.isMoving()) mc.thePlayer.getEntityBoundingBox().minY = mc.thePlayer.posY;
                        }
                    }
                }
            }
            case "PolarTest2" -> {
                if (event instanceof UpdateEvent) {
                    if (setback) {
                        if (startYPos - mc.thePlayer.posY > 0.0 || !(mc.theWorld.getBlockState(new BlockPos(mc.thePlayer)).getBlock() instanceof BlockAir)) {
                            setback = false;
                        }
                    }
                }

                if (event instanceof PacketEvent e) {
                    Packet packet = e.getPacket();
                    if (e.getDirection() == PacketDirection.INCOMING) {
                        if (setback && isPacketDelayable(packet)) {
                            e.cancel();
                            polarPackets.add((Packet<INetHandlerPlayClient>) packet);

                            // Считаем транзакции внутри буфера
                            if (packet instanceof S32PacketConfirmTransaction) {
                                transactionCounts++;
                                if (transactionCounts >= maxTransactions) {
                                    transactionCounts = 0;
                                    releasePolar();
                                }
                            }
                        }

                        if (packet instanceof S19PacketEntityStatus s19) {
                            if (s19.getOpCode() == 2 && s19.getEntity(mc.theWorld) == mc.thePlayer) {
                                if (!setback) startYPos = mc.thePlayer.posY;
                                setback = true;
                            }
                        }

                        if (packet instanceof S08PacketPlayerPosLook && mc.thePlayer.ticksExisted > 50) setback = true;

//                        if (setback && isPacketDelayable(packet)) {
//                            e.cancel();
//                            polarPackets.add((Packet<INetHandlerPlayClient>) packet);
//                        }
                    }

                    if (e.getDirection() == PacketDirection.OUTGOING) {
                        if (packet instanceof C03PacketPlayer c03) {
                            if (c03.isMoving()) mc.thePlayer.getEntityBoundingBox().minY = mc.thePlayer.posY;
                        }
                    }

                    if (packet instanceof S12PacketEntityVelocity s12 && s12.getId() == mc.thePlayer.getEntityId()) {
                        if (!setback) startYPos = mc.thePlayer.posY;
                        setback = true;
                        e.cancel();
                    }
                }

                if (event instanceof MotionEvent e) {
                    if (e.getType() == MotionEvent.Type.PRE) {
                        if (!setback) {
                            double minY = mc.thePlayer.getEntityBoundingBox().minY;
                            double flooredY = MathHelper.floor_double(minY);
                            double ceilY = MathHelper.ceiling_double_int(minY);

                            if (Math.abs(flooredY - minY) < 1e-4) {
                                mc.thePlayer.getEntityBoundingBox().minY = flooredY;
                            } else if (Math.abs(ceilY - minY) < 1e-4) {
                                mc.thePlayer.getEntityBoundingBox().minY = ceilY;
                            }
                        }
                    } else {
                        if (setback) {
                            mc.thePlayer.posY -= 1e-7;
                        }
                    }
                }
            }
            case "PolarTest" -> {
                if (event instanceof PacketEvent e) {
                    if (e.getPacket() instanceof S12PacketEntityVelocity s12 && s12.getId() == mc.thePlayer.getEntityId()) {
                        expectingS08 = true;
                    }
                }
            }
            case "Cancel" -> {
                if (event instanceof PacketEvent e) {
                    Packet packet = e.getPacket();

                    if (packet instanceof S12PacketEntityVelocity s12 && s12.getId() == mc.thePlayer.getEntityId()) {
                        if (onlyOnLadder.isToggled()) {
                            if (mc.thePlayer.isOnLadder()) e.cancel();
                        } else {
                            e.cancel();
                        }

                        double needMotionX = s12.getMotionX() / 8000d;
                        double needMotionY = s12.getMotionY() / 8000d;
                        double needMotionZ = s12.getMotionZ() / 8000d;

                        double deltaMotionX = needMotionX - mc.thePlayer.motionX;
                        double deltaMotionY = needMotionY - mc.thePlayer.motionY;
                        double deltaMotionZ = needMotionZ - mc.thePlayer.motionZ;

                        deltaMotionX *= horizontal.getValue() / 100f;
                        deltaMotionY *= vertical.getValue() / 100f;
                        deltaMotionZ *= horizontal.getValue() / 100f;

                        mc.thePlayer.motionX += deltaMotionX;
                        mc.thePlayer.motionY += deltaMotionY;
                        mc.thePlayer.motionZ += deltaMotionZ;
                    }
                }
            }

            case "Intave" -> {
                if (event instanceof AttackEvent) {
                    if (mc.thePlayer.hurtTime > 0 && mc.thePlayer.isSprinting()) {
                        mc.thePlayer.motionX *= intaveXZ.getValue();
                        mc.thePlayer.motionZ *= intaveXZ.getValue();
                        mc.thePlayer.setSprinting(false);
                    }
                }

                if (event instanceof MoveButtonEvent e && intaveJump.isToggled()) {
                    if (needJump()) {
                        e.setJump(true);
                    }
                }
            }

            case "Jump" -> {
                if (event instanceof MoveButtonEvent e) {
                    if (needJump()) {
                        e.setJump(true);
                    }
                }
            }
        }
    }

    private void releasePackets() {
        while (!packetQueue.isEmpty()) {
            Packet<?> p = packetQueue.poll();
            if (p instanceof S08PacketPlayerPosLook s08) {
                // Принудительно отвечаем на задержанный S08, чтобы не кикнуло
                PacketUtils.sendPacket(new C03PacketPlayer.C06PacketPlayerPosLook(
                        s08.getX(), s08.getY(), s08.getZ(), s08.getYaw(), s08.getPitch(), false
                ));
            } else {
                // Остальное (C0F, S32) просто пропускаем
                PacketUtils.sendPacket(p);
            }
        }
    }

    private boolean needJump() {
        return !mc.thePlayer.isBurning() && Player.fallDistance == 0 && mc.thePlayer.hurtTime == 9 && mc.thePlayer.onGround && mc.thePlayer.isSprinting() && rand.nextInt(100) <= jumpChance.getValue();
    }

    private static class DelayedC0F {
        final Packet<?> packet;
        int ticksLeft;
        DelayedC0F(Packet<?> packet, int ticks) {
            this.packet = packet;
            this.ticksLeft = ticks;
        }
    }

    private void releasePolar() {
        if (!polarPackets.isEmpty()) {
            while (!polarPackets.isEmpty()) {
                Packet<INetHandlerPlayClient> p = polarPackets.poll();
                if (p != null && mc.getNetHandler() != null) {
                    p.processPacket(mc.getNetHandler());
                }
            }
        }
        setback = false;
    }

    private boolean isPacketDelayable(Packet<?> packet) {
        return !(packet instanceof S02PacketChat ||
                packet instanceof S19PacketEntityStatus ||
                packet instanceof S40PacketDisconnect ||
                packet instanceof S0BPacketAnimation);
    }

    @Override
    public String getSuffix() {
        return mode.getMode();
    }
}