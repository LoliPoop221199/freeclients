package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render3DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.utils.render.RenderUtils;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.phys.AABB;

@ModuleInfo(name = "BedESP", category = Category.VISUAL, description = "Подсвечивает кровати.")
public class BedESP extends Module {
    private final FloatSetting lineWidth = new FloatSetting("LineWidth", this, 0.5f, 4f, 1.5f, 0.1f);
    private final ColorSetting color = new ColorSetting("Color", this);
    @Override public void onEvent(Event event) {
        if (!(event instanceof Render3DEvent)) return;
        if (mc.level == null || mc.gameRenderer == null) return;
        var cam = mc.gameRenderer.getMainCamera().getPosition();
        RenderUtils.start3D();
        for (var be : mc.level.blockEntityList) {
            if (be instanceof BedBlockEntity bed) {
                var pos = bed.getBlockPos();
                AABB box = new AABB(pos).move(-cam.x, -cam.y, -cam.z);
                RenderUtils.drawHitBox(box, color.getFadedColor(), lineWidth.getValue());
            }
        }
        RenderUtils.stop3D();
    }
}
