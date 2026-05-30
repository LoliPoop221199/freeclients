package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.utils.render.RenderUtils;

@ModuleInfo(name = "CustomCrosshair", category = Category.VISUAL, description = "Кастомный прицел-крестик.")
public class CustomCrosshair extends Module {
    private final ColorSetting color = new ColorSetting("Color", this);
    @Override public void onEvent(Event event) {
        if (!(event instanceof Render2DEvent e)) return;
        float cx = e.getScaledWidth() / 2f;
        float cy = e.getScaledHeight() / 2f;
        RenderUtils.drawRect(cx - 5, cy - 0.5f, 10, 1, color.getFadedColor());
        RenderUtils.drawRect(cx - 0.5f, cy - 5, 1, 10, color.getFadedColor());
    }
}
