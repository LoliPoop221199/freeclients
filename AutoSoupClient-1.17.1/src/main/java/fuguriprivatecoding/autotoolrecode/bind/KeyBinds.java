package fuguriprivatecoding.autotoolrecode.bind;

import com.google.gson.*;
import fuguriprivatecoding.autotoolrecode.Client;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import lombok.experimental.UtilityClass;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class KeyBinds {
    private final File BINDS_FILE = new File(Client.CLIENT_DIR, "binds.json");
    public final KeyMapping OPEN_GUI_KEY = new KeyMapping(
        "key.autosoup.clickgui", GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.autosoup"
    );

    public void init() {
        KeyBindingHelper.registerKeyBinding(OPEN_GUI_KEY);
    }

    public void saveBinds() {
        JsonObject root = new JsonObject();
        for (Module module : Modules.getModules()) {
            root.addProperty(module.getName(), module.getKey());
        }
        try (Writer w = new OutputStreamWriter(new FileOutputStream(BINDS_FILE), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(root, w);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadBinds() {
        if (!BINDS_FILE.exists()) return;
        try (Reader r = new InputStreamReader(new FileInputStream(BINDS_FILE), StandardCharsets.UTF_8)) {
            JsonObject root = new GsonBuilder().create().fromJson(r, JsonObject.class);
            if (root == null) return;
            for (Module module : Modules.getModules()) {
                if (root.has(module.getName())) {
                    module.setKey(root.get(module.getName()).getAsInt());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleKey(int key) {
        for (Module module : Modules.getModules()) {
            if (module.getKey() == key) {
                module.toggle();
            }
        }
    }
}
