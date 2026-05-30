package fuguriprivatecoding.autotoolrecode.command.impl;

import fuguriprivatecoding.autotoolrecode.command.Command;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.utils.client.ChatUtils;

public class CommandToggle extends Command {
    public CommandToggle() {
        super("toggle", "Переключить модуль", "t");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 2) {
            ChatUtils.error("Использование: .toggle <модуль>");
            return;
        }
        Module module = Modules.getModule(args[1]);
        if (module == null) {
            ChatUtils.error("Модуль не найден: " + args[1]);
            return;
        }
        module.toggle();
        ChatUtils.info(module.getName() + " " + (module.isToggled() ? "включён" : "выключен"));
    }
}
