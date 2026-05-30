package fuguriprivatecoding.autotoolrecode.module.impl.legit;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.DoubleSlider;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "CPSBooster", category = Category.LEGIT, description = "Подкручивает CPS при холд-кликере.")
public class CPSBooster extends Module {
    private final DoubleSlider extraCps = new DoubleSlider("ExtraCPS", this, 1, 8, 4, 1);
    private final StopWatch t = new StopWatch();
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null) return;
        long w = mc.getWindow().getWindow();
        if (GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) != GLFW.GLFW_PRESS) return;
        long delay = (long)(1000.0 / extraCps.getValue());
        if (t.reachedMS(delay)) {
            mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            t.reset();
        }
    }
}
