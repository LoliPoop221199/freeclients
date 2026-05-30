package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.Client;
import fuguriprivatecoding.autotoolrecode.bind.KeyBinds;
import fuguriprivatecoding.autotoolrecode.command.Commands;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    @Inject(at = @At("RETURN"), method = "<init>")
    private void onInit(CallbackInfo ci) {
        Client.init();
    }

    @Inject(at = @At("HEAD"), method = "stop")
    private void onStop(CallbackInfo ci) {
        Client.onClose();
    }

    @Inject(at = @At("TAIL"), method = "tick")
    private void onTick(CallbackInfo ci) {
        TickEvent.INST.call();
        UpdateEvent.INST.call();

        Minecraft mc = (Minecraft)(Object)this;
        if (mc.player != null) {
            // Handle bound keys
            for (int key = 0; key < 512; key++) {
                if (KeyBinds.OPEN_GUI_KEY.isDown()) {
                    // Open ClickGUI is handled by the screen
                }
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "handleKeybinds")
    private void onKeybinds(CallbackInfo ci) {
        // Key handling is done via key callbacks
    }
}
