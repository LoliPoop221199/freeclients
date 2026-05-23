package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.RunGameLoopEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.utils.packet.PacketUtils;
import fuguriprivatecoding.autotoolrecode.utils.packet.PacketWithTime;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@ModuleInfo(
        name = "Timer2",
        category = Category.MOVE,
        description = "Timer2 просто да"
)
public class Timer2 extends Module {
    FloatSetting timerSpeed = new FloatSetting("TimerSpeed", this, 0.1f, 10f, 2f, 0.1f) {};
    FloatSetting timerBalance = new FloatSetting("Timer Balance", this, 1f, 1000000f, 5000f, 50f) {};

    private final CopyOnWriteArrayList<PacketWithTime> packets = new CopyOnWriteArrayList<>();
    private long lastMoveTime = System.currentTimeMillis();
    private boolean isBlinking = false;

    @Override
    public void onDisable() {
        mc.timer.timerSpeed = 1.0F;
        clearAndFlush();
    }

    @Override
    public void onEvent(Event event) {
        if (mc.thePlayer == null || mc.theWorld == null) return;

        double bps = Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ);
        boolean isMoving = bps > 0.005;

        if (event instanceof RunGameLoopEvent) {
            long currentTime = System.currentTimeMillis();

            if (!isMoving) {
                lastMoveTime = currentTime;
                isBlinking = true;
                mc.timer.timerSpeed = 1.0F;
            } else {
                long accumulatedBalance = currentTime - lastMoveTime;

                if (accumulatedBalance < timerBalance.getValue() && !packets.isEmpty()) {
                    mc.timer.timerSpeed = timerSpeed.getValue();
                    isBlinking = false;
                } else {
                    mc.timer.timerSpeed = 1.0F;
                    clearAndFlush();
                    lastMoveTime = currentTime;
                }
            }

            packets.removeIf(p -> {
                if (System.currentTimeMillis() - p.time() >= timerBalance.getValue()) {
                    mc.getNetHandler().getNetworkManager().sendPacketNoEvent(p.packet());
                    return true;
                }
                return false;
            });
        }

        if (event instanceof PacketEvent e) {
            Packet<?> packet = e.getPacket();

            if (packet instanceof C0FPacketConfirmTransaction) {
                if (isBlinking || isMoving) {
                    e.cancel();
                    packets.add(new PacketWithTime(packet, System.currentTimeMillis()));
                }
            }

            if (packet instanceof C03PacketPlayer && !isBlinking && isMoving) {
                if (!packets.isEmpty()) {
                    int releaseCount = (int) Math.ceil(timerSpeed.getValue());
                    for (int i = 0; i < releaseCount; i++) {
                        if (!packets.isEmpty()) {
                            mc.getNetHandler().getNetworkManager().sendPacketNoEvent(packets.remove(0).packet());
                        }
                    }
                }
            }
        }
    }

    private void clearAndFlush() {
        if (!packets.isEmpty()) {
            for (PacketWithTime p : packets) {
                mc.getNetHandler().getNetworkManager().sendPacketNoEvent(p.packet());
            }
            packets.clear();
        }
    }

}
