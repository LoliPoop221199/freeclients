package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render3DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.utils.target.TargetStorage;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.awt.Color;

@ModuleInfo(name = "TargetESP", category = Category.VISUAL, description = "Подсвечивает текущую цель.")
public class TargetESP extends Module {

    private final FloatSetting radius = new FloatSetting("Radius", this, 0.2f, 2f, 0.8f, 0.05f);
    private final FloatSetting length = new FloatSetting("Length", this, 0.2f, 2.5f, 0.7f, 0.05f);
    private final FloatSetting speed  = new FloatSetting("Speed",  this, 0.5f, 10f, 3f, 0.1f);
    private final IntegerSetting quality = new IntegerSetting("Quality", this, 8, 128, 48);
    private final ColorSetting color = new ColorSetting("Color", this);

    @Override
    public void onEvent(Event event) {
        if (!(event instanceof Render3DEvent e)) return;
        LivingEntity target = TargetStorage.getTarget();
        if (target == null || mc.gameRenderer == null) return;

        Camera cam = mc.gameRenderer.getMainCamera();
        Vec3 camPos = cam.getPosition();
        float pt = e.getPartialTicks();

        double tx = target.xOld + (target.getX() - target.xOld) * pt - camPos.x;
        double ty = target.yOld + (target.getY() - target.yOld) * pt - camPos.y;
        double tz = target.zOld + (target.getZ() - target.zOld) * pt - camPos.z;

        double anim = (Math.cos(System.currentTimeMillis() / 1000.0 * speed.getValue()) + 1) * 0.5;
        Color c = color.getFadedColor();

        PoseStack stack = e.getPoseStack() != null ? e.getPoseStack() : new PoseStack();
        stack.pushPose();
        stack.translate(tx, ty, tz);

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        Tesselator tess = Tesselator.getInstance();
        BufferBuilder buf = tess.getBuilder();
        buf.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        int q = Math.max(8, quality.getValue());
        float r = radius.getValue();
        double yBase = anim * (target.getBbHeight() / 1.8);
        double yTop  = yBase + anim * length.getValue();

        var mat = stack.last().pose();
        for (int i = 0; i <= q; i++) {
            double a = (i / (double) q) * Math.PI * 2;
            float x1 = (float) (Math.cos(a) * r);
            float z1 = (float) (Math.sin(a) * r);
            buf.vertex(mat, x1, (float) yBase, z1).color(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha()).endVertex();
            buf.vertex(mat, x1, (float) yTop,  z1).color(c.getRed(), c.getGreen(), c.getBlue(), 0).endVertex();
        }
        tess.end();

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        stack.popPose();
    }
}
