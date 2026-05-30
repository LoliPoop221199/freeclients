package fuguriprivatecoding.autotoolrecode.config;

import fuguriprivatecoding.autotoolrecode.Client;
import lombok.experimental.UtilityClass;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class Configs {
    private final List<Config> configs = new ArrayList<>();
    private static final File CONFIG_DIR = new File(Client.CLIENT_DIR, "configs");

    public void init() {
        CONFIG_DIR.mkdirs();
        configs.clear();
        File[] files = CONFIG_DIR.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.getName().endsWith(".json")) {
                    String name = f.getName().replace(".json", "");
                    configs.add(new Config(name, CONFIG_DIR));
                }
            }
        }
        if (configs.isEmpty()) {
            configs.add(new Config("default", CONFIG_DIR));
        }
    }

    public Config getDefaultConfig() {
        return configs.stream()
            .filter(c -> c.getName().equals("default"))
            .findFirst()
            .orElseGet(() -> {
                Config c = new Config("default", CONFIG_DIR);
                configs.add(c);
                return c;
            });
    }

    public void saveConfig(Config config) {
        config.save();
    }

    public void loadConfig(Config config) {
        config.load();
    }

    public List<Config> getConfigs() { return configs; }
}
