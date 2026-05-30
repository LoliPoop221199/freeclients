package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.utils.render.RenderUtils;

import java.awt.Color;

@ModuleInfo(name = "KeyStrokes", category = Category.VISUAL, description = "Отображение нажатия клавиш WASD.")
public class KeyStrokes extends Module {

    private final IntegerSetting posX = new IntegerSetting("PosX", this, 0, 1000, 20);
    private final IntegerSetting posY = new IntegerSetting("PosY", this, 0, 1000, 20);

    private final FloatSetting size = new FloatSetting("Size", this, 10f, 50f, 22f, 0.5f);
    private final FloatSetting gap = new FloatSetting("Gap", this, 0f, 10f, 2f, 0.1f);
    private final FloatSetting radius = new FloatSetting("Radius", this, 0f, 10f, 3f, 0.1f);

    private final ColorSetting bgColor = new ColorSetting("UnPressedColor", this);
    private final ColorSetting pressedColor = new ColorSetting("PressedColor", this);

    private final CheckBox border = new CheckBox("Border", this, false);
    private final ColorSetting borderColor = new ColorSetting("BorderColor", this, border::isToggled);

    @Override
    public void onEvent(Event event) {
        if (!(event instanceof Render2DEvent)) return;
        if (mc.options == null) return;

        boolean w = mc.options.keyUp.isDown();
        boolean a = mc.options.keyLeft.isDown();
        boolean s = mc.options.keyDown.isDown();
        boolean d = mc.options.keyRight.isDown();

        float s_ = size.getValue();
        float g_ = gap.getValue();
        float r_ = radius.getValue();
        float step = s_ + g_;
        float baseX = posX.getValue();
        float baseY = posY.getValue();

        Color un = bgColor.getFadedColor();
        Color pr = pressedColor.getFadedColor();

        drawKey(baseX + step, baseY,           s_, s_, r_, w ? pr : un);
        drawKey(baseX,        baseY + step,    s_, s_, r_, a ? pr : un);
        drawKey(baseX + step, baseY + step,    s_, s_, r_, s ? pr : un);
        drawKey(baseX + step * 2, baseY + step, s_, s_, r_, d ? pr : un);
    }

    private void drawKey(float x, float y, float w, float h, float r, Color c) {
        if (r > 0f) {
            RenderUtils.drawRoundedRect(x, y, w, h, r, c);
        } else {
            RenderUtils.drawRect(x, y, w, h, c);
        }
        if (border.isToggled()) {
            RenderUtils.drawBorderRect(x, y, w, h, 1f, borderColor.getFadedColor());
        }
    }
}
