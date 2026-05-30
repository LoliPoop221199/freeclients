package fuguriprivatecoding.autotoolrecode.command.impl;

import fuguriprivatecoding.autotoolrecode.command.Command;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.utils.client.ChatUtils;
import org.lwjgl.glfw.GLFW;

public class CommandBind extends Command {
    public CommandBind() {
        super("bind", "Привязать клавишу к модулю", "b");
    }

    @Override
    public void execute(String[] args) {
        if (args.length < 3) {
            ChatUtils.error("Использование: .bind <модуль> <клавиша | none>");
            return;
        }
        Module module = Modules.getModule(args[1]);
        if (module == null) {
            ChatUtils.error("Модуль не найден: " + args[1]);
            return;
        }
        if (args[2].equalsIgnoreCase("none")) {
            module.setKey(0);
            ChatUtils.info(module.getName() + " — клавиша сброшена");
        } else {
            try {
                int key = Integer.parseInt(args[2]);
                module.setKey(key);
                ChatUtils.info(module.getName() + " привязан к клавише " + key);
            } catch (NumberFormatException e) {
                ChatUtils.error("Неверная клавиша: " + args[2]);
            }
        }
    }
}
