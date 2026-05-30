package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.utils.render.RenderUtils;

import java.awt.Color;

@ModuleInfo(name = "Dot", category = Category.VISUAL, description = "Точка по центру экрана.")
public class Dot extends Module {
    private final FloatSetting size = new FloatSetting("Size", this, 1f, 6f, 2f, 0.1f);
    private final ColorSetting color = new ColorSetting("Color", this);
    @Override public void onEvent(Event event) {
        if (!(event instanceof Render2DEvent e)) return;
        float cx = e.getScaledWidth() / 2f;
        float cy = e.getScaledHeight() / 2f;
        float s = size.getValue();
        RenderUtils.drawRect(cx - s/2, cy - s/2, s, s, color.getFadedColor());
    }
}
