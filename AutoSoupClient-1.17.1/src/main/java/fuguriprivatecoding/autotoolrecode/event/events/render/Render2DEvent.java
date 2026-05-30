package fuguriprivatecoding.autotoolrecode.event.events.render;

import fuguriprivatecoding.autotoolrecode.event.Event;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.GuiComponent;

@Getter @Setter
public class Render2DEvent extends Event {
    public static final Render2DEvent INST = new Render2DEvent();

    int scaledWidth, scaledHeight;
    float partialTicks;
    int mouseX, mouseY;

    public Render2DEvent() {}
}
