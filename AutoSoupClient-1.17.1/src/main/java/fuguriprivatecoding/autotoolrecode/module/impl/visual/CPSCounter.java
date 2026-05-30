package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;

import java.awt.Color;
import java.util.LinkedList;

@ModuleInfo(name = "CPSCounter", category = Category.VISUAL, description = "Счётчик кликов в секунду.")
public class CPSCounter extends Module {
    private final IntegerSetting posX = new IntegerSetting("PosX", this, 0, 1000, 10);
    private final IntegerSetting posY = new IntegerSetting("PosY", this, 0, 1000, 10);
    private final ColorSetting color = new ColorSetting("Color", this);

    private final LinkedList<Long> left = new LinkedList<>();
    private final LinkedList<Long> right = new LinkedList<>();
    private static long lastLeftSwing = 0;

    public static void onClick(boolean leftBtn) {
        long t = System.currentTimeMillis();
        if (leftBtn) lastLeftSwing = t;
    }

    @Override public void onEvent(Event event) {
        long now = System.currentTimeMillis();
        if (event instanceof TickEvent) {
            // detect swing via mc.player.swingTime / hand pose isn't simple — fall back to mouse poll
            long w = mc.getWindow().getWindow();
            if (org.lwjgl.glfw.GLFW.glfwGetMouseButton(w, 0) == 1 && now - lastLeftSwing > 50) {
                left.add(now);
                lastLeftSwing = now;
            }
            if (org.lwjgl.glfw.GLFW.glfwGetMouseButton(w, 1) == 1) right.add(now);
            left.removeIf(ts -> now - ts > 1000);
            right.removeIf(ts -> now - ts > 1000);
        }
        if (event instanceof Render2DEvent) {
            String txt = "L: " + left.size() + " | R: " + right.size();
            Color c = color.getFadedColor();
            mc.font.draw(new com.mojang.blaze3d.vertex.PoseStack(), txt, posX.getValue(), posY.getValue(),
                (c.getAlpha() << 24) | (c.getRed() << 16) | (c.getGreen() << 8) | c.getBlue());
        }
    }
}
