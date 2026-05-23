package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.IntBuffer;
import java.util.Deque;

public final class ScissorManager {

    private static final Deque<int[]> STACK = new java.util.LinkedList<>();

    private ScissorManager() {}

    public static void push(float x, float y, float w, float h, ScaledResolution sr) {
        int scale = (int) sr.getScaleFactor();
        savePrevious();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(
                (int) (x * scale),
                (int) ((sr.getScaledHeight() - y - h) * scale),
                Math.max(0, (int) (w * scale)),
                Math.max(0, (int) (h * scale))
        );
    }

    public static void push(float x, float y, float w, float h) {
        push(x, y, w, h, new ScaledResolution(Minecraft.getMinecraft()));
    }

    public static void pushTransformed(float x, float y, float w, float h,
                                       float renderScale, float renderPivotX, float renderPivotY,
                                       ScaledResolution sr) {
        float tx = renderPivotX + (x - renderPivotX) * renderScale;
        float ty = renderPivotY + (y - renderPivotY) * renderScale;
        float tw = w * renderScale;
        float th = h * renderScale;
        push(tx, ty, tw, th, sr);
    }

    public static void pop() {
        int[] prev = STACK.poll();
        if (prev != null) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(prev[0], prev[1], prev[2], prev[3]);
        } else {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }

    private static void savePrevious() {
        if (GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)) {
            IntBuffer box = BufferUtils.createIntBuffer(16);
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, box);
            STACK.push(new int[]{box.get(0), box.get(1), box.get(2), box.get(3)});
        } else {
            STACK.push(null);
        }
    }
}
