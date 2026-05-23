package fuguriprivatecoding.autotoolrecode.module.impl.move.speed.impl;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.MoveButtonEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.impl.move.Speed;
import fuguriprivatecoding.autotoolrecode.module.impl.move.speed.AbstractSpeedMode;
import fuguriprivatecoding.autotoolrecode.utils.packet.PacketUtils;
import fuguriprivatecoding.autotoolrecode.utils.player.move.MoveUtils;
import net.minecraft.block.BlockAir;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C18PacketSpectate;

import java.util.Random;
import java.util.UUID;

public class PolarMode extends AbstractSpeedMode {

    public PolarMode() {
        super("Polar");
    }

    private final Random random = new Random();

    @Override
    public void onDisable(Speed speed) {
        mc.timer.timerSpeed = 1.0f;
    }

    @Override
    public void handleEvent(Event event, Speed speed) {
        if (event instanceof UpdateEvent) {
            if (!MoveUtils.isMoving()) return;

            // Диапазон 0.032 - 0.038 дает очень сильный буст, но выглядит как нестабильная скорость
            double randomMult = 1.0 + (random.nextDouble() * 0.038 + 0.032);

            mc.thePlayer.motionX *= randomMult;
            mc.thePlayer.motionZ *= randomMult;

            if (mc.thePlayer.onGround) {
                mc.timer.timerSpeed = 1.0f + (random.nextFloat() * 0.11f);
            } else {
                mc.timer.timerSpeed = 1.02f;
            }
        }

        // Авто-прыжок для поддержания скорости
        if (event instanceof MoveButtonEvent e && MoveUtils.isMoving() && speed.jump.isToggled()) {
            if (mc.thePlayer.onGround) {
                e.setJump(true);
            }
        }
    }
}
