package fuguriprivatecoding.autotoolrecode.module.impl.legit;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.DoubleSlider;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import org.lwjgl.glfw.GLFW;

@ModuleInfo(name = "AutoClicker", category = Category.LEGIT, description = "Авто-кликер для ЛКМ.")
public class AutoClicker extends Module {
    private final DoubleSlider cps = new DoubleSlider("CPS", this, 1, 25, 12, 1);
    private final CheckBox onlyWeapon = new CheckBox("OnlyWeapon", this, false);
    private final CheckBox holdOnly = new CheckBox("HoldOnly", this, true);
    private final StopWatch timer = new StopWatch();

    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        if (mc.player == null || mc.screen != null) return;
        long w = mc.getWindow().getWindow();
        boolean down = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (holdOnly.isToggled() && !down) return;
        if (onlyWeapon.isToggled() && !(mc.player.getMainHandItem().getItem() instanceof net.minecraft.world.item.SwordItem)) return;
        long delay = (long)(1000.0 / cps.getValue());
        if (timer.reachedMS(delay)) {
            mc.options.keyAttack.setDown(true);
            mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            timer.reset();
        } else {
            mc.options.keyAttack.setDown(false);
        }
    }
    @Override public void onDisable() { if (mc.options != null) mc.options.keyAttack.setDown(false); }
}
