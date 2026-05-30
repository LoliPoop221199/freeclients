package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.event.events.player.FallDistanceEvent;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class MixinEntityRenderer {
    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void onCauseFallDamage(float fallDistance, float damageMultiplier,
                                   net.minecraft.world.damagesource.DamageSource source, CallbackInfo ci) {
        FallDistanceEvent event = FallDistanceEvent.INST;
        event.call();
        if (event.isCanceled()) ci.cancel();
    }
}
