package fuguriprivatecoding.autotoolrecode.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.awt.*;

import static org.lwjgl.opengl.GL11.*;

public class RenderUtils implements Imports {

    /* ============================================================
       2D UTILS
    ============================================================ */

    public static void drawRect(float x, float y, float w, float h, Color color) {
        drawRect(x, y, w, h, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    public static void drawRect(float x, float y, float w, float h, int r, int g, int b, int a) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buf.vertex(x,     y + h, 0).color(r, g, b, a).endVertex();
        buf.vertex(x + w, y + h, 0).color(r, g, b, a).endVertex();
        buf.vertex(x + w, y,     0).color(r, g, b, a).endVertex();
        buf.vertex(x,     y,     0).color(r, g, b, a).endVertex();
        tess.end();

        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    public static void drawGradientRect(float x, float y, float w, float h,
                                        Color colorTop, Color colorBottom) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buf.vertex(x,     y + h, 0).color(colorBottom.getRed(), colorBottom.getGreen(), colorBottom.getBlue(), colorBottom.getAlpha()).endVertex();
        buf.vertex(x + w, y + h, 0).color(colorBottom.getRed(), colorBottom.getGreen(), colorBottom.getBlue(), colorBottom.getAlpha()).endVertex();
        buf.vertex(x + w, y,     0).color(colorTop.getRed(),    colorTop.getGreen(),    colorTop.getBlue(),    colorTop.getAlpha()).endVertex();
        buf.vertex(x,     y,     0).color(colorTop.getRed(),    colorTop.getGreen(),    colorTop.getBlue(),    colorTop.getAlpha()).endVertex();
        tess.end();

        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    public static void drawGradientRectLR(float x, float y, float w, float h,
                                          Color colorLeft, Color colorRight) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buf.vertex(x,     y + h, 0).color(colorLeft.getRed(),  colorLeft.getGreen(),  colorLeft.getBlue(),  colorLeft.getAlpha()).endVertex();
        buf.vertex(x + w, y + h, 0).color(colorRight.getRed(), colorRight.getGreen(), colorRight.getBlue(), colorRight.getAlpha()).endVertex();
        buf.vertex(x + w, y,     0).color(colorRight.getRed(), colorRight.getGreen(), colorRight.getBlue(), colorRight.getAlpha()).endVertex();
        buf.vertex(x,     y,     0).color(colorLeft.getRed(),  colorLeft.getGreen(),  colorLeft.getBlue(),  colorLeft.getAlpha()).endVertex();
        tess.end();

        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    public static void drawRoundedRect(float x, float y, float w, float h, float r, Color color) {
        // Approximate rounded rect with arcs
        drawRect(x + r, y, w - 2*r, h, color);
        drawRect(x, y + r, r, h - 2*r, color);
        drawRect(x + w - r, y + r, r, h - 2*r, color);

        // Corners
        drawArc(x + r, y + r, r, 180, 270, color);
        drawArc(x + w - r, y + r, r, 270, 360, color);
        drawArc(x + r, y + h - r, r, 90, 180, color);
        drawArc(x + w - r, y + h - r, r, 0, 90, color);
    }

    public static void drawArc(float cx, float cy, float r, float startAngle, float endAngle, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        int segments = 12;
        float step = (endAngle - startAngle) / segments;

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        buf.vertex(cx, cy, 0).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
        for (int i = 0; i <= segments; i++) {
            double angle = Math.toRadians(startAngle + i * step);
            buf.vertex(cx + (float)Math.cos(angle) * r, cy + (float)Math.sin(angle) * r, 0)
               .color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
        }
        tess.end();

        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    public static void drawBorderRect(float x, float y, float w, float h, float lineW, Color color) {
        drawRect(x, y, w, lineW, color);                  // top
        drawRect(x, y + h - lineW, w, lineW, color);      // bottom
        drawRect(x, y, lineW, h, color);                  // left
        drawRect(x + w - lineW, y, lineW, h, color);      // right
    }

    /* ============================================================
       3D UTILS
    ============================================================ */

    public static void start3D() {
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableTexture();
    }

    public static void stop3D() {
        RenderSystem.enableCull();
        RenderSystem.enableTexture();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    public static void drawHitBox(AABB bb, Color color, float lineWidth) {
        RenderSystem.lineWidth(lineWidth);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
        addBox(buf, bb, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        tess.end();
    }

    private static void addBox(BufferBuilder buf, AABB bb, int r, int g, int b, int a) {
        double x0 = bb.minX, y0 = bb.minY, z0 = bb.minZ;
        double x1 = bb.maxX, y1 = bb.maxY, z1 = bb.maxZ;
        line(buf,x0,y0,z0, x1,y0,z0, r,g,b,a); line(buf,x1,y0,z0, x1,y0,z1, r,g,b,a);
        line(buf,x1,y0,z1, x0,y0,z1, r,g,b,a); line(buf,x0,y0,z1, x0,y0,z0, r,g,b,a);
        line(buf,x0,y1,z0, x1,y1,z0, r,g,b,a); line(buf,x1,y1,z0, x1,y1,z1, r,g,b,a);
        line(buf,x1,y1,z1, x0,y1,z1, r,g,b,a); line(buf,x0,y1,z1, x0,y1,z0, r,g,b,a);
        line(buf,x0,y0,z0, x0,y1,z0, r,g,b,a); line(buf,x1,y0,z0, x1,y1,z0, r,g,b,a);
        line(buf,x1,y0,z1, x1,y1,z1, r,g,b,a); line(buf,x0,y0,z1, x0,y1,z1, r,g,b,a);
    }

    private static void line(BufferBuilder buf, double x1, double y1, double z1,
                              double x2, double y2, double z2, int r, int g, int b, int a) {
        buf.vertex(x1,y1,z1).color(r,g,b,a).endVertex();
        buf.vertex(x2,y2,z2).color(r,g,b,a).endVertex();
    }

    public static Vec3 getAbsoluteSmoothPos(Vec3 lastPos, Vec3 currentPos, float pt) {
        if (lastPos == null) return currentPos;
        return new Vec3(
            lastPos.x + (currentPos.x - lastPos.x) * pt,
            lastPos.y + (currentPos.y - lastPos.y) * pt,
            lastPos.z + (currentPos.z - lastPos.z) * pt
        );
    }

    /* ============================================================
       SCISSOR
    ============================================================ */

    public static void enableScissor(int x, int y, int w, int h) {
        int guiScale = (int) mc.getWindow().getGuiScale();
        int screenH = mc.getWindow().getHeight();
        glEnable(GL_SCISSOR_TEST);
        glScissor(x * guiScale, screenH - (y + h) * guiScale, w * guiScale, h * guiScale);
    }

    public static void disableScissor() {
        glDisable(GL_SCISSOR_TEST);
    }

    /* ============================================================
       WORLD TO SCREEN
    ============================================================ */

    public static float[] worldToScreen(double x, double y, double z) {
        // Use Minecraft's EntityRenderDispatcher camera position
        if (mc.player == null || mc.level == null) return null;
        // Simple projection via vanilla
        return null; // Implement via com.mojang.math.Matrix4f if needed
    }
}
