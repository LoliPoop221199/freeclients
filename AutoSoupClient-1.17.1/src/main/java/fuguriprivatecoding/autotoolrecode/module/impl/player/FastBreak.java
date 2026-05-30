package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.PacketEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;

@ModuleInfo(name = "FastBreak", category = Category.PLAYER, description = "Ускоряет ломку блоков.")
public class FastBreak extends Module {
    public final FloatSetting speed = new FloatSetting("Multiplier", this, 1f, 10f, 2f, 0.1f);
    public static FastBreak instance;
    public FastBreak() { instance = this; }
    @Override public void onEvent(Event event) {}
}
