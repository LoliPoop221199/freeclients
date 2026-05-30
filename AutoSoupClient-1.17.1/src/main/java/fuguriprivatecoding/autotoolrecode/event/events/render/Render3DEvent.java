package fuguriprivatecoding.autotoolrecode.event.events.render;

import com.mojang.blaze3d.vertex.PoseStack;
import fuguriprivatecoding.autotoolrecode.event.Event;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class Render3DEvent extends Event {
    public static final Render3DEvent INST = new Render3DEvent();

    private float partialTicks;
    private PoseStack poseStack;

    public Render3DEvent() {}
}
