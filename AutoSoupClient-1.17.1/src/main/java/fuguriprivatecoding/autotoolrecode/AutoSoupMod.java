package fuguriprivatecoding.autotoolrecode;

import fuguriprivatecoding.autotoolrecode.bind.KeyBinds;
import fuguriprivatecoding.autotoolrecode.gui.clickgui.ClickScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class AutoSoupMod implements ClientModInitializer {

    public static final Logger LOGGER = LogManager.getLogger("AutoSoupClient");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[AutoSoupClient] Регистрация событий...");

        // Инициализация после старта клиента
        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            Client.init();
            LOGGER.info("[AutoSoupClient] Клиент инициализирован!");
        });

        // Тик
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;

            // Открыть ClickGUI по RShift
            if (KeyBinds.OPEN_GUI_KEY.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new ClickScreen());
                } else if (mc.screen instanceof ClickScreen) {
                    mc.setScreen(null);
                }
            }
        });

        // Закрытие
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Client.onClose());
    }
}
