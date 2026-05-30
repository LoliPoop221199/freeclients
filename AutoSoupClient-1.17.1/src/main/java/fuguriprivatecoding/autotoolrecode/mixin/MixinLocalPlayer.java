package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.event.events.player.*;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.utils.rotation.CameraRot;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public class MixinLocalPlayer {

    @Inject(at = @At("HEAD"), method = "tick")
    private void onTickPre(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        MotionEvent motionEvent = new MotionEvent(
            player.getX(), player.getY(), player.getZ(),
            player.isOnGround(), MotionEvent.Type.PRE
        );
        motionEvent.call();

        if (!motionEvent.isCanceled()) {
            if (motionEvent.getX() != player.getX() || motionEvent.getY() != player.getY()
                    || motionEvent.getZ() != player.getZ()) {
                player.setPos(motionEvent.getX(), motionEvent.getY(), motionEvent.getZ());
            }
        }
    }

    @Inject(at = @At("RETURN"), method = "tick")
    private void onTickPost(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        MotionEvent postEvent = new MotionEvent(
            player.getX(), player.getY(), player.getZ(),
            player.isOnGround(), MotionEvent.Type.POST
        );
        postEvent.call();
    }

    @Inject(at = @At("HEAD"), method = "aiStep")
    private void onAiStep(CallbackInfo ci) {
        UpdateEvent.INST.call();
    }

    @Inject(at = @At("HEAD"), method = "setSprinting",
            cancellable = true)
    private void onSetSprinting(boolean sprinting, CallbackInfo ci) {
        ChangeSprintEvent event = new ChangeSprintEvent(sprinting);
        event.call();
        if (event.isCanceled()) ci.cancel();
    }

    @Inject(at = @At("HEAD"), method = "jumpFromGround")
    private void onJump(CallbackInfo ci) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        JumpEvent event = new JumpEvent(player.getYRot());
        event.call();
    }
}
