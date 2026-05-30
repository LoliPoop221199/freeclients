package fuguriprivatecoding.autotoolrecode.command;

public abstract class Command {
    private final String name;
    private final String[] aliases;
    private final String description;

    public Command(String name, String description, String... aliases) {
        this.name = name;
        this.description = description;
        this.aliases = aliases;
    }

    public abstract void execute(String[] args);

    public String getName() { return name; }
    public String[] getAliases() { return aliases; }
    public String getDescription() { return description; }

    public boolean matches(String input) {
        if (name.equalsIgnoreCase(input)) return true;
        for (String alias : aliases) {
            if (alias.equalsIgnoreCase(input)) return true;
        }
        return false;
    }
}
