package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import org.lwjgl.glfw.GLFW;

/**
 * GuiMove — позволяет ходить с открытым инвентарём. Использует дефолтные клавиши.
 */
@ModuleInfo(name = "GuiMove", category = Category.MOVE, description = "Передвижение в инвентаре.")
public class GuiMove extends Module {
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.options == null || mc.screen == null) return;
        long w = mc.getWindow().getWindow();
        mc.options.keyUp.setDown(GLFW.glfwGetKey(w, GLFW.GLFW_KEY_W) != 0);
        mc.options.keyDown.setDown(GLFW.glfwGetKey(w, GLFW.GLFW_KEY_S) != 0);
        mc.options.keyLeft.setDown(GLFW.glfwGetKey(w, GLFW.GLFW_KEY_A) != 0);
        mc.options.keyRight.setDown(GLFW.glfwGetKey(w, GLFW.GLFW_KEY_D) != 0);
        mc.options.keyJump.setDown(GLFW.glfwGetKey(w, GLFW.GLFW_KEY_SPACE) != 0);
        mc.options.keySprint.setDown(GLFW.glfwGetKey(w, GLFW.GLFW_KEY_LEFT_CONTROL) != 0);
    }
}
