package fuguriprivatecoding.autotoolrecode.command.impl;

import fuguriprivatecoding.autotoolrecode.command.Command;
import fuguriprivatecoding.autotoolrecode.command.Commands;
import fuguriprivatecoding.autotoolrecode.utils.client.ChatUtils;

public class CommandHelp extends Command {
    public CommandHelp() {
        super("help", "Список команд", "?");
    }

    @Override
    public void execute(String[] args) {
        ChatUtils.info("--- Команды (" + Commands.PREFIX + ") ---");
        for (Command cmd : Commands.getCommands()) {
            ChatUtils.info(Commands.PREFIX + cmd.getName() + " — " + cmd.getDescription());
        }
    }
}
