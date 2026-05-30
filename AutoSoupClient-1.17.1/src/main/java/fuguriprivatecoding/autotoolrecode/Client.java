package fuguriprivatecoding.autotoolrecode;

import fuguriprivatecoding.autotoolrecode.bind.KeyBinds;
import fuguriprivatecoding.autotoolrecode.command.Commands;
import fuguriprivatecoding.autotoolrecode.config.Configs;
import fuguriprivatecoding.autotoolrecode.event.Events;
import fuguriprivatecoding.autotoolrecode.gui.clickgui.ClickScreen;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.utils.client.ClientVersion;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import lombok.experimental.UtilityClass;
import net.minecraft.resources.ResourceLocation;

import java.io.File;

@UtilityClass
public class Client implements Imports {

    public final String CLIENT_NAME = "AutoTool";
    public final ClientVersion CLIENT_VERSION = new ClientVersion(6, 7, 0);

    private final String RESOURCES_ID = "minecraft";
    private final String RESOURCES_CLIENT_ID = "autotool/";

    public final File CLIENT_DIR = new File(CLIENT_NAME);
    public final File SKIN_DIRECTORY = new File(CLIENT_DIR + "/skins");
    public final File CAPE_DIRECTORY = new File(CLIENT_DIR + "/capes");

    public boolean starting = true;

    public void init() {
        long start = System.nanoTime();
        starting = true;

        AutoSoupMod.LOGGER.info("Инициализация клиента...");

        createDirectories();

        KeyBinds.init();
        Modules.init();
        Configs.init();
        KeyBinds.loadBinds();
        Commands.init();

        ClickScreen.initPanels();

        Configs.loadConfig(Configs.getDefaultConfig());

        starting = false;

        double elapsedNanos = System.nanoTime() - start;
        AutoSoupMod.LOGGER.info("Клиент инициализировался за " +
            String.format("%.2f", (float)(elapsedNanos / 1_000_000_000D)) + " секунд.");
    }

    public void onClose() {
        Configs.saveConfig(Configs.getDefaultConfig());
        KeyBinds.saveBinds();
    }

    private void createDirectories() {
        CLIENT_DIR.mkdirs();
        SKIN_DIRECTORY.mkdirs();
        CAPE_DIRECTORY.mkdirs();
    }

    public String getFullName() {
        return CLIENT_NAME + " " + CLIENT_VERSION;
    }

    public ResourceLocation of(String path) {
        return new ResourceLocation(RESOURCES_ID, RESOURCES_CLIENT_ID + path);
    }
}
