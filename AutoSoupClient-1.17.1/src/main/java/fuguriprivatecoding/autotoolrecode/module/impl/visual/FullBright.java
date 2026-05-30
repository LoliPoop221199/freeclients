package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.Mode;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

@ModuleInfo(name = "FullBright", category = Category.VISUAL, description = "Полная яркость.")
public class FullBright extends Module {

    Mode mode = new Mode("Mode", this)
        .addModes("NightVision", "Gamma").setMode("NightVision");

    @Override
    public void onDisable() {
        if (mc.player != null && mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
        }
        if (mc.options.gamma > 1.0) {
            mc.options.gamma = 1.0;
        }
    }

    @Override
    public void onEvent(Event event) {
        if (event instanceof TickEvent) {
            if (mode.is("NightVision")) {
                if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                    mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));
                }
            } else if (mode.is("Gamma")) {
                mc.options.gamma = 10000.0;
            }
        }
    }
}
