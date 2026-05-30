package fuguriprivatecoding.autotoolrecode.mixin.accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the private {@code timer} field on {@link Minecraft} so Timer module
 * can mutate game-tick speed via the Timer.msPerTick accessor.
 */
@Mixin(Minecraft.class)
public interface MinecraftAccessor {

    @Accessor("timer")
    Timer getTimer();
}
