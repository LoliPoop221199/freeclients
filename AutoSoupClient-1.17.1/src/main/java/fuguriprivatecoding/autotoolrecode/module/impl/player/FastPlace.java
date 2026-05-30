package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;

@ModuleInfo(name = "FastPlace", category = Category.PLAYER, description = "Убирает задержку при постановке блока.")
public class FastPlace extends Module {
    public final IntegerSetting delay = new IntegerSetting("Delay", this, 0, 4, 0);
    public static FastPlace instance;
    public FastPlace() { instance = this; }
    @Override public void onEvent(Event event) {
        if (mc.player == null) return;
        // overrides Minecraft.rightClickDelay every tick via accessor
        var acc = (fuguriprivatecoding.autotoolrecode.mixin.accessor.MinecraftAccessor)(Object) mc;
        acc.setRightClickDelay(Math.min(acc.getRightClickDelay(), delay.getValue()));
    }
}
