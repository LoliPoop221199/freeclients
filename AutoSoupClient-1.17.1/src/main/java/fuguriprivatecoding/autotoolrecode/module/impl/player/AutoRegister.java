package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.ServerJoinEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.StringSetting;

@ModuleInfo(name = "AutoRegister", category = Category.PLAYER, description = "Автоматический /register и /login на сервере.")
public class AutoRegister extends Module {
    public final StringSetting password = new StringSetting("Password", this, "password123");
    public final StringSetting registerCmd = new StringSetting("RegisterCmd", this, "/register %p% %p%");
    public final StringSetting loginCmd = new StringSetting("LoginCmd", this, "/login %p%");

    @Override public void onEvent(Event event) {
        if (event instanceof ServerJoinEvent && mc.player != null) {
            String reg = registerCmd.getValue().replace("%p%", password.getValue());
            String log = loginCmd.getValue().replace("%p%", password.getValue());
            mc.player.chat(reg);
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
            mc.player.chat(log);
        }
    }
}
