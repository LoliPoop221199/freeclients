package fuguriprivatecoding.autotoolrecode.event.events.render;

import fuguriprivatecoding.autotoolrecode.event.Event;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class Render3DEvent extends Event {
    public static final Render3DEvent INST = new Render3DEvent();

    float partialTicks;

    public Render3DEvent() {}
}
