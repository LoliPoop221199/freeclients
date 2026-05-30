package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render3DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.MultiMode;
import fuguriprivatecoding.autotoolrecode.utils.render.RenderUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.awt.*;

@ModuleInfo(name = "ESP", category = Category.VISUAL, description = "Показывает игроков сквозь стены.")
public class ESP extends Module {

    final MultiMode modes = new MultiMode("Modes", this)
        .add("HitBox").add("Box");

    final ColorSetting hitBoxColor = new ColorSetting("HitBoxColor", this, () -> modes.get("HitBox"));
    final FloatSetting hitBoxLineWidth = new FloatSetting("LineWidth", this, () -> modes.get("HitBox"), 1, 10, 2, 0.1f);

    @Override
    public void onEvent(Event event) {
        if (event instanceof Render3DEvent && mc.level != null) {
            RenderUtils.start3D();

            for (Entity entity : mc.level.entitiesForRendering()) {
                if (entity == mc.player || !(entity instanceof Player)) continue;
                if (!entity.isAlive()) continue;

                double rx = mc.getEntityRenderDispatcher().camera.getPosition().x;
                double ry = mc.getEntityRenderDispatcher().camera.getPosition().y;
                double rz = mc.getEntityRenderDispatcher().camera.getPosition().z;

                AABB bb = entity.getBoundingBox().move(-rx, -ry, -rz).inflate(0.05);

                if (modes.get("HitBox")) {
                    RenderUtils.drawHitBox(bb, hitBoxColor.getFadedColor(), hitBoxLineWidth.getValue());
                }
            }

            RenderUtils.stop3D();
        }
    }
}
