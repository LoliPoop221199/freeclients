package fuguriprivatecoding.autotoolrecode.gui.clickgui;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.setting.impl.*;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import com.mojang.blaze3d.vertex.PoseStack;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClickScreen extends Screen implements Imports {

    private static final int PANEL_W = 100;
    private static final int PANEL_H = 14;
    private static final int MOD_H = 12;
    private static final int SET_H = 11;
    private static final int BG = new Color(20, 20, 20, 210).getRGB();
    private static final int ACCENT_COLOR = new Color(0, 180, 255).getRGB();
    private static final int MOD_BG = new Color(30, 30, 30, 200).getRGB();
    private static final int MOD_BG_ON = new Color(0, 120, 200, 180).getRGB();
    private static final int SET_BG = new Color(40, 40, 40, 190).getRGB();
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    private static int[] panelX;
    private static int[] panelY;
    private static boolean[] panelOpen;

    private static final Category[] CATEGORIES = Category.values();

    // module whose settings are open
    private Module openedModule = null;

    public ClickScreen() {
        super(new TextComponent("ClickGUI"));
    }

    public static void initPanels() {
        panelX = new int[CATEGORIES.length];
        panelY = new int[CATEGORIES.length];
        panelOpen = new boolean[CATEGORIES.length];
        // initial layout
        for (int i = 0; i < CATEGORIES.length; i++) {
            panelX[i] = 5 + i * (PANEL_W + 5);
            panelY[i] = 5;
            panelOpen[i] = true;
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        // Dark overlay
        GuiComponent.fill(poseStack, 0, 0, width, height, new Color(0,0,0,100).getRGB());

        for (int ci = 0; ci < CATEGORIES.length; ci++) {
            Category cat = CATEGORIES[ci];
            int px = panelX[ci];
            int py = panelY[ci];

            // Category header
            GuiComponent.fill(poseStack, px, py, px + PANEL_W, py + PANEL_H, ACCENT_COLOR);
            mc.font.draw(poseStack, cat.name, px + 3, py + 3, TEXT_COLOR);

            if (!panelOpen[ci]) continue;

            List<Module> mods = Modules.getModulesByCategory(cat);
            int my = py + PANEL_H;
            for (Module mod : mods) {
                int bg = mod.isToggled() ? MOD_BG_ON : MOD_BG;
                GuiComponent.fill(poseStack, px, my, px + PANEL_W, my + MOD_H, bg);
                mc.font.draw(poseStack, mod.getName(), px + 3, my + 2, TEXT_COLOR);

                // Settings area
                if (openedModule == mod) {
                    int sy = my + MOD_H;
                    for (Setting setting : mod.getSettings()) {
                        if (!setting.isVisible()) continue;
                        GuiComponent.fill(poseStack, px, sy, px + PANEL_W, sy + SET_H, SET_BG);
                        String label = setting.getName();
                        if (setting instanceof CheckBox cb) {
                            label += ": " + (cb.isToggled() ? "§aОН" : "§cОФ");
                        } else if (setting instanceof FloatSetting fs) {
                            label += ": " + String.format("%.2f", fs.getValue());
                        } else if (setting instanceof DoubleSlider ds) {
                            label += ": " + String.format("%.1f", ds.getValue());
                        } else if (setting instanceof Mode m) {
                            label += ": " + m.getMode();
                        } else if (setting instanceof IntegerSetting is) {
                            label += ": " + is.getValue();
                        }
                        mc.font.draw(poseStack, label, px + 5, sy + 1, 0xFFCCCCCC);
                        sy += SET_H;
                    }
                }

                my += MOD_H;
                if (openedModule == mod) my += getSettingsHeight(mod);
            }
        }

        super.render(poseStack, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int mx = (int)mouseX, my = (int)mouseY;

        for (int ci = 0; ci < CATEGORIES.length; ci++) {
            Category cat = CATEGORIES[ci];
            int px = panelX[ci];
            int py = panelY[ci];

            // Click on panel header
            if (mx >= px && mx <= px + PANEL_W && my >= py && my <= py + PANEL_H) {
                if (button == 0) panelOpen[ci] = !panelOpen[ci];
                return true;
            }

            if (!panelOpen[ci]) continue;

            List<Module> mods = Modules.getModulesByCategory(cat);
            int moY = py + PANEL_H;
            for (Module mod : mods) {
                if (mx >= px && mx <= px + PANEL_W && my >= moY && my <= moY + MOD_H) {
                    if (button == 0) {
                        mod.toggle();
                    } else if (button == 1) {
                        openedModule = (openedModule == mod) ? null : mod;
                    }
                    return true;
                }

                int sy = moY + MOD_H;
                if (openedModule == mod) {
                    for (Setting setting : mod.getSettings()) {
                        if (!setting.isVisible()) continue;
                        if (mx >= px && mx <= px + PANEL_W && my >= sy && my <= sy + SET_H) {
                            handleSettingClick(setting, button, mx - px, my - sy);
                            return true;
                        }
                        sy += SET_H;
                    }
                }

                moY += MOD_H;
                if (openedModule == mod) moY += getSettingsHeight(mod);
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void handleSettingClick(Setting setting, int button, int relX, int relY) {
        if (setting instanceof CheckBox cb) {
            cb.setToggled(!cb.isToggled());
        } else if (setting instanceof Mode m) {
            m.cycle();
        } else if (setting instanceof FloatSetting fs) {
            if (button == 0) fs.setValue(Math.min(fs.getMax(), fs.getValue() + fs.getStep()));
            else if (button == 1) fs.setValue(Math.max(fs.getMin(), fs.getValue() - fs.getStep()));
        } else if (setting instanceof DoubleSlider ds) {
            if (button == 0) ds.setValue(Math.min(ds.getMaxValue(), ds.getValue() + ds.getStep()));
            else if (button == 1) ds.setValue(Math.max(ds.getMinValue(), ds.getValue() - ds.getStep()));
        } else if (setting instanceof IntegerSetting is) {
            if (button == 0) is.setValue(Math.min(is.getMax(), is.getValue() + 1));
            else if (button == 1) is.setValue(Math.max(is.getMin(), is.getValue() - 1));
        }
    }

    private int getSettingsHeight(Module mod) {
        int h = 0;
        for (Setting s : mod.getSettings()) {
            if (s.isVisible()) h += SET_H;
        }
        return h;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
