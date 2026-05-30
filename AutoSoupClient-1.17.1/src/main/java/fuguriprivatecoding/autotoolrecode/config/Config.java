package fuguriprivatecoding.autotoolrecode.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import lombok.Getter;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class Config {
    @Getter private final String name;
    private final File file;

    public Config(String name, File dir) {
        this.name = name;
        this.file = new File(dir, name + ".json");
    }

    public void save() {
        try {
            JsonObject root = new JsonObject();
            for (Module module : Modules.getModules()) {
                root.add(module.getName(), module.getObject());
            }
            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                new GsonBuilder().setPrettyPrinting().create().toJson(root, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (!file.exists()) return;
        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            JsonObject root = new GsonBuilder().create().fromJson(reader, JsonObject.class);
            if (root == null) return;
            for (Module module : Modules.getModules()) {
                JsonObject obj = root.getAsJsonObject(module.getName());
                if (obj != null) module.setObject(obj, true);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
