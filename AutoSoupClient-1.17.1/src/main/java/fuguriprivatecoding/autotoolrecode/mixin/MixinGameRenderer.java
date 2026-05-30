package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.event.events.render.Render3DEvent;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void onRenderLevel(float partialTick, long finishNanoTime,
                               com.mojang.blaze3d.vertex.PoseStack poseStack, CallbackInfo ci) {
        Render3DEvent.INST.setPartialTicks(partialTick);
        Render3DEvent.INST.setPoseStack(poseStack);
        Render3DEvent.INST.call();
    }
}
