package fuguriprivatecoding.autotoolrecode.mixin;

import fuguriprivatecoding.autotoolrecode.event.PacketDirection;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {

    @Inject(method = "handleContainerSetContent",
            at = @At("HEAD"))
    private void onHandleContainer(net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket pkt, CallbackInfo ci) {
        PacketEvent event = new PacketEvent(pkt, PacketDirection.RECEIVE);
        event.call();
    }

    @Inject(method = "handleSetEntityMotion",
            at = @At("HEAD"), cancellable = true)
    private void onEntityMotion(net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket pkt, CallbackInfo ci) {
        PacketEvent event = new PacketEvent(pkt, PacketDirection.RECEIVE);
        event.call(false);
        if (event.isCanceled()) ci.cancel();
    }
}
