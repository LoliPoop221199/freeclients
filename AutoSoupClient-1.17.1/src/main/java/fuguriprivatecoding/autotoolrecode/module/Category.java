package fuguriprivatecoding.autotoolrecode.module;

public enum Category {
    COMBAT("Combat"),
    MOVE("Move"),
    VISUAL("Visual"),
    PLAYER("Player"),
    MISC("Misc"),
    LEGIT("Legit"),
    CONNECT("Connect"),
    CLIENT("Client");

    public final String name;

    Category(String name) {
        this.name = name;
    }
}
