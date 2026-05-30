package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.event.events.player.FallDistanceEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class MixinEntityRenderer {
    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void onCauseFallDamage(float fallDistance, float damageMultiplier,
                                   DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        FallDistanceEvent event = FallDistanceEvent.INST;
        event.call();
        if (event.isCanceled()) cir.setReturnValue(false);
    }
}
