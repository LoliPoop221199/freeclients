package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.event.events.player.HitSlowDownEvent;
import fuguriprivatecoding.autotoolrecode.event.events.player.JumpEvent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {

    @Inject(method = "knockback", at = @At("HEAD"), cancellable = true)
    private void onKnockback(double strength, double x, double z, CallbackInfo ci) {
        HitSlowDownEvent event = HitSlowDownEvent.INST;
        event.call();
        if (event.isCanceled()) ci.cancel();
    }

    @Inject(method = "jumpFromGround", at = @At("HEAD"))
    private void onJump(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;
        JumpEvent event = new JumpEvent(self.getYRot());
        event.call();
    }
}
