package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.StringSetting;

import java.awt.Color;

@ModuleInfo(name = "ClientLogo", category = Category.VISUAL, description = "Логотип клиента в углу экрана.")
public class ClientLogo extends Module {
    private final StringSetting text = new StringSetting("Text", this, "AutoSoupClient");
    private final IntegerSetting posX = new IntegerSetting("PosX", this, 0, 1000, 5);
    private final IntegerSetting posY = new IntegerSetting("PosY", this, 0, 1000, 5);
    private final ColorSetting color = new ColorSetting("Color", this);
    @Override public void onEvent(Event event) {
        if (!(event instanceof Render2DEvent e)) return;
        Color c = color.getFadedColor();
        mc.font.draw(e.getPoseStack(), text.getValue(), posX.getValue(), posY.getValue(),
            (c.getAlpha() << 24) | (c.getRed() << 16) | (c.getGreen() << 8) | c.getBlue());
    }
}
