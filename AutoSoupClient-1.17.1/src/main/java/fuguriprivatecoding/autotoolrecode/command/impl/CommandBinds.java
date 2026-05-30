package fuguriprivatecoding.autotoolrecode.command.impl;

import fuguriprivatecoding.autotoolrecode.command.Command;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.utils.client.ChatUtils;

public class CommandBinds extends Command {
    public CommandBinds() {
        super("binds", "Список всех привязок", "bindings");
    }

    @Override
    public void execute(String[] args) {
        ChatUtils.info("--- Привязки ---");
        for (Module module : Modules.getModules()) {
            if (module.getKey() != 0) {
                ChatUtils.info(module.getName() + " -> GLFW_KEY_" + module.getKey());
            }
        }
    }
}
