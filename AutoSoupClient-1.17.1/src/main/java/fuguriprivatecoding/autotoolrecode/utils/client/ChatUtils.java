package fuguriprivatecoding.autotoolrecode.utils.client;

import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.network.chat.TextComponent;

public class ChatUtils implements Imports {
    private static final String PREFIX = "§7[§bAutoTool§7] §r";

    public static void info(String message) {
        if (mc.player != null) {
            mc.player.displayClientMessage(new TextComponent(PREFIX + message), false);
        }
    }

    public static void error(String message) {
        if (mc.player != null) {
            mc.player.displayClientMessage(new TextComponent(PREFIX + "§c" + message), false);
        }
    }

    public static void chatLog(String message) {
        info(message);
    }
}
