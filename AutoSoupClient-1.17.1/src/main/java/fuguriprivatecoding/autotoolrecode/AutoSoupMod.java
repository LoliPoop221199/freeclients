package fuguriprivatecoding.autotoolrecode;

import fuguriprivatecoding.autotoolrecode.bind.KeyBinds;
import fuguriprivatecoding.autotoolrecode.command.Commands;
import fuguriprivatecoding.autotoolrecode.event.events.world.ChatMessageEvent;
import fuguriprivatecoding.autotoolrecode.gui.clickgui.ClickScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class AutoSoupMod implements ClientModInitializer {

    public static final Logger LOGGER = LogManager.getLogger("AutoSoupClient");

    @Override
    public void onInitializeClient() {
        LOGGER.info("AutoSoup Client 1.17.1 загружается...");

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            // Open ClickGUI
            if (KeyBinds.OPEN_GUI_KEY.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new ClickScreen());
                } else if (mc.screen instanceof ClickScreen) {
                    mc.setScreen(null);
                }
            }
        });
    }
}
