package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class MixinIngameHud {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(PoseStack poseStack, float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();

        Render2DEvent event = Render2DEvent.INST;
        event.setScaledWidth(w);
        event.setScaledHeight(h);
        event.setPartialTicks(partialTick);
        event.setPoseStack(poseStack);
        event.call();
    }
}
