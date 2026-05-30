package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.AABB;

@ModuleInfo(name = "AntiFireball", category = Category.PLAYER, description = "Отбивает фаерболы.")
public class AntiFireball extends Module {
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.level == null) return;
        AABB box = mc.player.getBoundingBox().inflate(6);
        for (var e : mc.level.getEntities(mc.player, box)) {
            if (e instanceof SmallFireball || e instanceof LargeFireball) {
                mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                if (e instanceof AbstractHurtingProjectile p) {
                    p.setDeltaMovement(p.getDeltaMovement().scale(-1));
                }
            }
        }
    }
}
