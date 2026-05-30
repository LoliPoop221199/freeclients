package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.render.Render2DEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.setting.impl.*;
import net.minecraft.client.gui.GuiComponent;
import com.mojang.blaze3d.vertex.PoseStack;

import java.awt.*;
import java.util.Comparator;
import java.util.List;

@ModuleInfo(name = "ArrayList", category = Category.VISUAL, description = "Список включённых модулей.", toggled = true)
public class ArrayList extends Module {

    final Mode pos = new Mode("Position", this)
        .addModes("RightUp", "LeftUp").setMode("RightUp");

    final IntegerSetting xOffset = new IntegerSetting("XOffset", this, 0, 100, 2);
    final IntegerSetting yOffset = new IntegerSetting("YOffset", this, 0, 100, 2);
    final ColorSetting textColor = new ColorSetting("TextColor", this, 200);
    final CheckBox background = new CheckBox("Background", this, true);
    final ColorSetting bgColor = new ColorSetting("BgColor", this, background::isToggled, 100);

    @Override
    public void onEvent(Event event) {
        if (!(event instanceof Render2DEvent e)) return;
        if (mc.player == null) return;

        List<Module> enabled = Modules.getEnabledModules().stream()
            .filter(m -> !m.getName().equals("ArrayList"))
            .sorted(Comparator.comparingInt(m -> -mc.font.width(m.getName() + (m.getSuffix().isEmpty() ? "" : " " + m.getSuffix()))))
            .toList();

        PoseStack stack = new PoseStack();
        int screenW = mc.getWindow().getGuiScaledWidth();
        int y = yOffset.getValue() + 2;
        boolean left = pos.is("LeftUp");

        for (Module m : enabled) {
            String text = m.getName() + (m.getSuffix().isEmpty() ? "" : " §7" + m.getSuffix());
            int w = mc.font.width(text);
            int x = left ? xOffset.getValue() + 2 : screenW - w - xOffset.getValue() - 2;

            Color tc = textColor.getFadedColor();
            if (background.isToggled()) {
                Color bg = bgColor.getFadedColor();
                GuiComponent.fill(stack, x - 1, y - 1, x + w + 1, y + 9, bg.getRGB());
            }
            mc.font.draw(stack, text, x, y, tc.getRGB());
            y += 10;
        }
    }
}
