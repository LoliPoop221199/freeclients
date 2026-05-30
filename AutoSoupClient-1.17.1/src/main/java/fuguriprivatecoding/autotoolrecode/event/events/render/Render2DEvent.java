package fuguriprivatecoding.autotoolrecode.event.events.render;

import com.mojang.blaze3d.vertex.PoseStack;
import fuguriprivatecoding.autotoolrecode.event.Event;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class Render2DEvent extends Event {
    public static final Render2DEvent INST = new Render2DEvent();

    private int scaledWidth, scaledHeight;
    private float partialTicks;
    private int mouseX, mouseY;
    private PoseStack poseStack;

    public Render2DEvent() {}
}
