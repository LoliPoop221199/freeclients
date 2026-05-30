package fuguriprivatecoding.autotoolrecode.mixin;

import net.minecraft.client.Timer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor mixin for {@link net.minecraft.client.Timer}.
 * Exposes {@code msPerTick} so it can be modified at runtime (Timer module).
 */
@Mixin(Timer.class)
public interface MixinTimer {

    @Mutable
    @Accessor("msPerTick")
    void setMsPerTick(float msPerTick);

    @Accessor("msPerTick")
    float getMsPerTick();
}
