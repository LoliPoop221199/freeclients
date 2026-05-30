package fuguriprivatecoding.autotoolrecode.event;

public interface EventListener {
    default boolean listen() {
        return true;
    }

    void onEvent(Event event);
}
