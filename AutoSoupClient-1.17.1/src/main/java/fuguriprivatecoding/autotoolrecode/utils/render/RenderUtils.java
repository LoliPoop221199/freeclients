package fuguriprivatecoding.autotoolrecode.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.awt.*;

public class RenderUtils implements Imports {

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

    public static Vec3 getAbsoluteSmoothPos(Vec3 lastPos, Vec3 currentPos) {
        return getAbsoluteSmoothPos(lastPos, currentPos, mc.getFrameTime());
    }

    public static Vec3 getAbsoluteSmoothPos(Vec3 lastPos, Vec3 currentPos, float partialTicks) {
        if (lastPos == null) return currentPos;
        double x = lastPos.x + (currentPos.x - lastPos.x) * partialTicks;
        double y = lastPos.y + (currentPos.y - lastPos.y) * partialTicks;
        double z = lastPos.z + (currentPos.z - lastPos.z) * partialTicks;
        return new Vec3(x, y, z);
    }

    public static void drawLine(double x1, double y1, double z1, double x2, double y2, double z2,
                                float lineWidth, Color color) {
        RenderSystem.lineWidth(lineWidth);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
        buf.vertex(x1, y1, z1).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
        buf.vertex(x2, y2, z2).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()).endVertex();
        tess.end();
    }

    public static void drawHitBox(AABB bb, Color color, float lineWidth) {
        RenderSystem.lineWidth(lineWidth);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
        int r = color.getRed(), g = color.getGreen(), b = color.getBlue(), a = color.getAlpha();

        // Bottom face
        addBox(buf, bb, r, g, b, a);
        tess.end();
    }

    private static void addBox(BufferBuilder buf, AABB bb, int r, int g, int b, int a) {
        double x0 = bb.minX, y0 = bb.minY, z0 = bb.minZ;
        double x1 = bb.maxX, y1 = bb.maxY, z1 = bb.maxZ;
        // Bottom
        line(buf, x0,y0,z0, x1,y0,z0, r,g,b,a);
        line(buf, x1,y0,z0, x1,y0,z1, r,g,b,a);
        line(buf, x1,y0,z1, x0,y0,z1, r,g,b,a);
        line(buf, x0,y0,z1, x0,y0,z0, r,g,b,a);
        // Top
        line(buf, x0,y1,z0, x1,y1,z0, r,g,b,a);
        line(buf, x1,y1,z0, x1,y1,z1, r,g,b,a);
        line(buf, x1,y1,z1, x0,y1,z1, r,g,b,a);
        line(buf, x0,y1,z1, x0,y1,z0, r,g,b,a);
        // Verticals
        line(buf, x0,y0,z0, x0,y1,z0, r,g,b,a);
        line(buf, x1,y0,z0, x1,y1,z0, r,g,b,a);
        line(buf, x1,y0,z1, x1,y1,z1, r,g,b,a);
        line(buf, x0,y0,z1, x0,y1,z1, r,g,b,a);
    }

    private static void line(BufferBuilder buf, double x1, double y1, double z1,
                             double x2, double y2, double z2, int r, int g, int b, int a) {
        buf.vertex(x1,y1,z1).color(r,g,b,a).endVertex();
        buf.vertex(x2,y2,z2).color(r,g,b,a).endVertex();
    }

    public static void drawHorizontalLine(float x, float width, float y, float lineWidth, Color color) {
        // 2D draw — use GuiComponent or direct GL
    }

    public static void drawVerticalLine(float x, float y, float height, float lineWidth, Color color) {
        // 2D draw — use GuiComponent or direct GL
    }

    public static void drawCornerESP(LivingEntity entity, Color color) {
        // Simplified corner ESP
    }
}
