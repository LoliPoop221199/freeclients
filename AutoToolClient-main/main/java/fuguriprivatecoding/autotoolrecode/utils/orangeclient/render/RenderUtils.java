package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.Deque;

public class RenderUtils {
    private static final Deque<RenderState> RENDER_STATE_STACK = new ArrayDeque<>();

    private static final class RenderState {
        boolean blendEnabled;
        boolean depthEnabled;
        boolean textureEnabled;
        boolean lightingEnabled;
        boolean cullEnabled;
        boolean lineSmoothEnabled;
        float lineWidth;
        int blendSrc;
        int blendDst;
        float red;
        float green;
        float blue;
        float alpha;
    }

    public static void startRender() {
        RENDER_STATE_STACK.push(captureState());
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableDepth();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.blendFunc(770, 771);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
    }

    public static void endRender() {
        RenderState state = RENDER_STATE_STACK.poll();
        if (state != null) {
            if (state.lineSmoothEnabled) GL11.glEnable(GL11.GL_LINE_SMOOTH);
            else GL11.glDisable(GL11.GL_LINE_SMOOTH);
            if (state.blendEnabled) GlStateManager.enableBlend();
            else GlStateManager.disableBlend();
            if (state.depthEnabled) GlStateManager.enableDepth();
            else GlStateManager.disableDepth();
            if (state.textureEnabled) GlStateManager.enableTexture2D();
            else GlStateManager.disableTexture2D();
            if (state.lightingEnabled) GlStateManager.enableLighting();
            else GlStateManager.disableLighting();
            if (state.cullEnabled) GlStateManager.enableCull();
            else GlStateManager.disableCull();
            GlStateManager.blendFunc(state.blendSrc, state.blendDst);
            GL11.glLineWidth(state.lineWidth);
            GlStateManager.color(state.red, state.green, state.blue, state.alpha);
            GlStateManager.popMatrix();
        } else {
            if (GL11.glIsEnabled(GL11.GL_LINE_SMOOTH)) GL11.glDisable(GL11.GL_LINE_SMOOTH);
            GlStateManager.enableTexture2D();
            GlStateManager.enableDepth();
            GlStateManager.disableBlend();
            GlStateManager.disableCull();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static RenderState captureState() {
        RenderState state = new RenderState();
        state.blendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
        state.depthEnabled = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        state.textureEnabled = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        state.lightingEnabled = GL11.glIsEnabled(GL11.GL_LIGHTING);
        state.cullEnabled = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        state.lineSmoothEnabled = GL11.glIsEnabled(GL11.GL_LINE_SMOOTH);
        state.lineWidth = GL11.glGetFloat(GL11.GL_LINE_WIDTH);
        state.blendSrc = GL11.glGetInteger(GL11.GL_BLEND_SRC);
        state.blendDst = GL11.glGetInteger(GL11.GL_BLEND_DST);

        FloatBuffer colorBuffer = BufferUtils.createFloatBuffer(16);
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, colorBuffer);
        state.red = colorBuffer.get(0);
        state.green = colorBuffer.get(1);
        state.blue = colorBuffer.get(2);
        state.alpha = colorBuffer.get(3);
        return state;
    }

    public static void drawFilledBox(AxisAlignedBB bb, Color color) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        float r = color.getRed() / 255.0F;
        float g = color.getGreen() / 255.0F;
        float b = color.getBlue() / 255.0F;
        float a = color.getAlpha() / 255.0F;

        GlStateManager.color(r, g, b, a);
        worldrenderer.begin(7, DefaultVertexFormats.POSITION);
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();

        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();

        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();

        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();

        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();

        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        tessellator.draw();
    }

    public static void drawBoundingBox(AxisAlignedBB bb, Color color, float width) {
        GL11.glLineWidth(width);
        float r = color.getRed() / 255.0F;
        float g = color.getGreen() / 255.0F;
        float b = color.getBlue() / 255.0F;
        float a = color.getAlpha() / 255.0F;
        GlStateManager.color(r, g, b, a);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();

        worldrenderer.begin(3, DefaultVertexFormats.POSITION);
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        tessellator.draw();

        worldrenderer.begin(3, DefaultVertexFormats.POSITION);
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        tessellator.draw();

        worldrenderer.begin(1, DefaultVertexFormats.POSITION);
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        tessellator.draw();
    }

    public static void draw3DCornerBox(AxisAlignedBB bb, Color color, float width) {
        GL11.glLineWidth(width);
        float r = color.getRed() / 255.0F;
        float g = color.getGreen() / 255.0F;
        float b = color.getBlue() / 255.0F;
        float a = color.getAlpha() / 255.0F;
        GlStateManager.color(r, g, b, a);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();

        double w = (bb.maxX - bb.minX) / 4.0;
        double h = (bb.maxY - bb.minY) / 4.0;

        worldrenderer.begin(1, DefaultVertexFormats.POSITION);

        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX + w, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY + h, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.minZ + w).endVertex();

        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX - w, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY + h, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.minZ + w).endVertex();

        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX + w, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY + h, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.minY, bb.maxZ - w).endVertex();

        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX - w, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY + h, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.minY, bb.maxZ - w).endVertex();

        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX + w, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY - h, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.minZ + w).endVertex();

        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX - w, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY - h, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.minZ + w).endVertex();

        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX + w, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY - h, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.minX, bb.maxY, bb.maxZ - w).endVertex();

        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX - w, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY - h, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        worldrenderer.pos(bb.maxX, bb.maxY, bb.maxZ - w).endVertex();

        tessellator.draw();
    }

    public static void draw2DBox(double x, double y, double z, float width, float height, Color color, float lineWidth) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(-Minecraft.getMinecraft().getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);

        float halfW = width / 2.0f;
        float r = color.getRed() / 255.0F;
        float g = color.getGreen() / 255.0F;
        float b = color.getBlue() / 255.0F;
        float a = color.getAlpha() / 255.0F;

        GL11.glLineWidth(lineWidth + 1.5f);
        GlStateManager.color(0, 0, 0, 1.0F);
        draw2DOutline(halfW, height);

        GL11.glLineWidth(lineWidth);
        GlStateManager.color(r, g, b, a);
        draw2DOutline(halfW, height);

        GlStateManager.popMatrix();
    }


    private static void draw2DOutline(float halfW, float height) {
        GL11.glBegin(GL11.GL_LINE_LOOP);
        GL11.glVertex3d(-halfW, 0, 0);
        GL11.glVertex3d(-halfW, height, 0);
        GL11.glVertex3d(halfW, height, 0);
        GL11.glVertex3d(halfW, 0, 0);
        GL11.glEnd();
    }

    public static void draw2DCornerBox(double x, double y, double z, float width, float height, Color color, float lineWidth) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(-Minecraft.getMinecraft().getRenderManager().playerViewY, 0.0F, 1.0F, 0.0F);

        float halfW = width / 2.0f;
        float lineW = width / 3.0f;
        float lineH = height / 4.0f;

        float r = color.getRed() / 255.0F;
        float g = color.getGreen() / 255.0F;
        float b = color.getBlue() / 255.0F;
        float a = color.getAlpha() / 255.0F;

        GL11.glLineWidth(lineWidth + 1.5f);
        GlStateManager.color(0, 0, 0, 1.0F);
        draw2DCorners(halfW, height, lineW, lineH);

        GL11.glLineWidth(lineWidth);
        GlStateManager.color(r, g, b, a);
        draw2DCorners(halfW, height, lineW, lineH);

        GlStateManager.popMatrix();
    }

    private static void draw2DCorners(float halfW, float height, float lineW, float lineH) {
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex3d(-halfW, height, 0);
        GL11.glVertex3d(-halfW + lineW, height, 0);
        GL11.glVertex3d(-halfW, height, 0);
        GL11.glVertex3d(-halfW, height - lineH, 0);

        GL11.glVertex3d(halfW, height, 0);
        GL11.glVertex3d(halfW - lineW, height, 0);
        GL11.glVertex3d(halfW, height, 0);
        GL11.glVertex3d(halfW, height - lineH, 0);

        GL11.glVertex3d(-halfW, 0, 0);
        GL11.glVertex3d(-halfW + lineW, 0, 0);
        GL11.glVertex3d(-halfW, 0, 0);
        GL11.glVertex3d(-halfW, lineH, 0);

        GL11.glVertex3d(halfW, 0, 0);
        GL11.glVertex3d(halfW - lineW, 0, 0);
        GL11.glVertex3d(halfW, 0, 0);
        GL11.glVertex3d(halfW, lineH, 0);
        GL11.glEnd();
    }

    private static final Deque<java.awt.Rectangle> SCISSOR_STACK = new ArrayDeque<>();

    public static void enableScissor(float x, float y, float width, float height) {
        Minecraft mc = Minecraft.getMinecraft();
        net.minecraft.client.gui.ScaledResolution sr = new net.minecraft.client.gui.ScaledResolution(mc);
        int scale = (int) sr.getScaleFactor();
        int screenH = sr.getScaledHeight();

        int scissorX = (int) (x * scale);
        int scissorY = (int) ((screenH - y - height) * scale);
        int scissorW = (int) (width * scale);
        int scissorH = (int) (height * scale);

        if (GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)) {
            java.nio.IntBuffer box = org.lwjgl.BufferUtils.createIntBuffer(4);
            GL11.glGetInteger(GL11.GL_SCISSOR_BOX, box);
            SCISSOR_STACK.push(new java.awt.Rectangle(box.get(0), box.get(1), box.get(2), box.get(3)));
        } else {
            SCISSOR_STACK.push(null);
        }

        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(scissorX, scissorY, Math.max(0, scissorW), Math.max(0, scissorH));
    }

    public static void disableScissor() {
        java.awt.Rectangle prev = SCISSOR_STACK.poll();
        if (prev != null) {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(prev.x, prev.y, prev.width, prev.height);
        } else {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        }
    }
}

