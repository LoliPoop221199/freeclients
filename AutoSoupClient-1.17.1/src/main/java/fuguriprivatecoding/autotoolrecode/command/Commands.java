package fuguriprivatecoding.autotoolrecode.command;

import fuguriprivatecoding.autotoolrecode.command.impl.*;
import fuguriprivatecoding.autotoolrecode.utils.client.ChatUtils;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class Commands implements Imports {
    public final String PREFIX = ".";
    private final List<Command> commandList = new ArrayList<>();

    public void init() {
        commandList.add(new CommandToggle());
        commandList.add(new CommandBind());
        commandList.add(new CommandBinds());
        commandList.add(new CommandHelp());
    }

    public boolean handle(String message) {
        if (!message.startsWith(PREFIX)) return false;
        String[] parts = message.substring(PREFIX.length()).trim().split(" ");
        if (parts.length == 0) return true;
        String cmd = parts[0];
        for (Command command : commandList) {
            if (command.matches(cmd)) {
                command.execute(parts);
                return true;
            }
        }
        ChatUtils.error("Команда не найдена: " + cmd + ". Используй " + PREFIX + "help");
        return true;
    }

    public List<Command> getCommands() { return commandList; }
}
