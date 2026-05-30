package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.ChatMessageEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.StringSetting;

@ModuleInfo(name = "NameProtect", category = Category.PLAYER, description = "Заменяет ник в чате на маску.")
public class NameProtect extends Module {
    public final StringSetting mask = new StringSetting("Mask", this, "User");
    public static NameProtect instance;
    public NameProtect() { instance = this; }
    @Override public void onEvent(Event event) {
        if (event instanceof ChatMessageEvent e && mc.player != null) {
            String name = mc.player.getGameProfile().getName();
            e.setMessage(e.getMessage().replace(name, mask.getValue()));
        }
    }
}
