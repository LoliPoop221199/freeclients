package fuguriprivatecoding.autotoolrecode.gui.clickgui;

import com.mojang.blaze3d.vertex.PoseStack;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.Modules;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.setting.impl.*;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import fuguriprivatecoding.autotoolrecode.utils.render.RenderUtils;
import fuguriprivatecoding.autotoolrecode.utils.time.DeltaTracker;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClickScreen extends Screen implements Imports {

    private static final Category[] CATS = Category.values();
    private static final int PANEL_W = 115;
    private static final int PANEL_HEADER = 16;
    private static final int MOD_H = 13;
    private static final int SET_H = 12;
    private static final int GAP = 6;

    // Per-panel positions and state
    private static final int[] PX = new int[CATS.length];
    private static final int[] PY = new int[CATS.length];
    private static final boolean[] OPEN = new boolean[CATS.length];

    private static Module openedMod = null;

    // Dragging
    private int draggedPanel = -1;
    private int dragOffX, dragOffY;

    // Colors
    private static final Color BG           = new Color(15, 15, 20, 230);
    private static final Color HEADER_BG    = new Color(35, 130, 225, 255);
    private static final Color MOD_BG_OFF   = new Color(28, 28, 34, 210);
    private static final Color MOD_BG_ON    = new Color(25, 100, 200, 200);
    private static final Color MOD_HOVER    = new Color(40, 40, 50, 220);
    private static final Color SETTING_BG   = new Color(20, 20, 26, 210);
    private static final Color SLIDER_FILL  = new Color(60, 140, 220, 200);
    private static final Color TEXT         = new Color(240, 240, 240, 255);
    private static final Color TEXT_DIM     = new Color(180, 180, 190, 255);

    // Slider drag
    private Setting draggingSetting = null;
    private float sliderStartX;
    private float sliderStartVal;

    public ClickScreen() {
        super(new TextComponent("ClickGUI"));
    }

    public static void initPanels() {
        for (int i = 0; i < CATS.length; i++) {
            PX[i] = GAP + i * (PANEL_W + GAP);
            PY[i] = GAP;
            OPEN[i] = true;
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        // Blur / dark overlay
        renderBackground(poseStack);

        for (int ci = 0; ci < CATS.length; ci++) {
            renderPanel(poseStack, ci, mouseX, mouseY);
        }

        super.render(poseStack, mouseX, mouseY, delta);
    }

    private void renderPanel(PoseStack ps, int ci, int mx, int my) {
        Category cat = CATS[ci];
        int px = PX[ci];
        int py = PY[ci];

        // Shadow
        RenderUtils.drawRect(px - 1, py - 1, PANEL_W + 2, PANEL_HEADER + 2, new Color(0,0,0,80));

        // Header
        RenderUtils.drawRect(px, py, PANEL_W, PANEL_HEADER, HEADER_BG);
        mc.font.drawShadow(ps, cat.name, px + 4, py + 4, TEXT.getRGB());

        // Collapse arrow
        String arrow = OPEN[ci] ? "v" : ">";
        mc.font.drawShadow(ps, arrow, px + PANEL_W - 10, py + 4, TEXT.getRGB());

        if (!OPEN[ci]) return;

        List<Module> mods = Modules.getModulesByCategory(cat);
        int ey = py + PANEL_HEADER;

        // Panel background
        RenderUtils.drawRect(px, ey, PANEL_W, getTotalHeight(mods), BG);

        for (Module mod : mods) {
            boolean hovered = mx >= px && mx <= px + PANEL_W && my >= ey && my <= ey + MOD_H;
            Color modBg = mod.isToggled() ? MOD_BG_ON : (hovered ? MOD_HOVER : MOD_BG_OFF);

            RenderUtils.drawRect(px, ey, PANEL_W, MOD_H, modBg);

            // Toggle dot
            Color dot = mod.isToggled() ? new Color(80, 220, 100) : new Color(200, 80, 80);
            RenderUtils.drawRect(px + 3, ey + 4, 5, 5, dot);

            // Module name
            mc.font.drawShadow(ps, mod.getName(), px + 12, ey + 3, TEXT.getRGB());

            // Suffix
            if (!mod.getSuffix().isEmpty()) {
                String suf = mod.getSuffix();
                int sw = mc.font.width(suf);
                mc.font.draw(ps, suf, px + PANEL_W - sw - 3, ey + 3, TEXT_DIM.getRGB());
            }

            // Settings arrow
            mc.font.draw(ps, (openedMod == mod ? "-" : "+"), px + PANEL_W - 8, ey + 3, TEXT_DIM.getRGB());

            ey += MOD_H;

            // Settings
            if (openedMod == mod) {
                for (Setting s : mod.getSettings()) {
                    if (!s.isVisible()) continue;
                    ey = renderSetting(ps, s, px, ey, mx, my);
                }
            }

            // Divider
            RenderUtils.drawRect(px, ey, PANEL_W, 1, new Color(40, 40, 50, 200));
        }
    }

    private int renderSetting(PoseStack ps, Setting s, int px, int sy, int mx, int my) {
        RenderUtils.drawRect(px, sy, PANEL_W, SET_H, SETTING_BG);

        String name = s.getName();

        if (s instanceof CheckBox cb) {
            mc.font.draw(ps, name, px + 5, sy + 2, TEXT.getRGB());
            Color dot = cb.isToggled() ? new Color(80, 220, 100) : new Color(200, 80, 80);
            RenderUtils.drawRect(px + PANEL_W - 12, sy + 3, 6, 6, dot);

        } else if (s instanceof FloatSetting fs) {
            mc.font.draw(ps, name + ": " + String.format("%.2f", fs.getValue()), px + 5, sy + 2, TEXT.getRGB());
            float pct = (fs.getValue() - fs.getMin()) / (fs.getMax() - fs.getMin());
            RenderUtils.drawRect(px + 5, sy + SET_H - 3, PANEL_W - 10, 2, new Color(50, 50, 60));
            RenderUtils.drawRect(px + 5, sy + SET_H - 3, (int)Math.round((PANEL_W - 10) * pct), 2, SLIDER_FILL);

        } else if (s instanceof DoubleSlider ds) {
            mc.font.draw(ps, name + ": " + String.format("%.1f", ds.getValue()), px + 5, sy + 2, TEXT.getRGB());
            float pct = (float)((ds.getValue() - ds.getMinValue()) / (ds.getMaxValue() - ds.getMinValue()));
            RenderUtils.drawRect(px + 5, sy + SET_H - 3, PANEL_W - 10, 2, new Color(50, 50, 60));
            RenderUtils.drawRect(px + 5, sy + SET_H - 3, (int)Math.round((PANEL_W - 10) * pct), 2, SLIDER_FILL);

        } else if (s instanceof IntegerSetting is) {
            mc.font.draw(ps, name + ": " + is.getValue(), px + 5, sy + 2, TEXT.getRGB());
            float pct = (float)(is.getValue() - is.getMin()) / (is.getMax() - is.getMin());
            RenderUtils.drawRect(px + 5, sy + SET_H - 3, PANEL_W - 10, 2, new Color(50, 50, 60));
            RenderUtils.drawRect(px + 5, sy + SET_H - 3, (int)Math.round((PANEL_W - 10) * pct), 2, SLIDER_FILL);

        } else if (s instanceof Mode m) {
            mc.font.draw(ps, name + ": " + m.getMode(), px + 5, sy + 2, TEXT.getRGB());

        } else if (s instanceof MultiMode mm) {
            mc.font.draw(ps, name, px + 5, sy + 2, TEXT.getRGB());

        } else if (s instanceof ColorSetting cs) {
            mc.font.draw(ps, name, px + 5, sy + 2, TEXT.getRGB());
            Color c = cs.getFadedColor();
            RenderUtils.drawRect(px + PANEL_W - 15, sy + 2, 10, 8, c);

        } else if (s instanceof StringSetting ss) {
            mc.font.draw(ps, name + ": " + ss.getValue(), px + 5, sy + 2, TEXT.getRGB());

        } else {
            mc.font.draw(ps, name, px + 5, sy + 2, TEXT.getRGB());
        }

        sy += SET_H;
        return sy;
    }

    private int getTotalHeight(List<Module> mods) {
        int h = 0;
        for (Module mod : mods) {
            h += MOD_H + 1;
            if (openedMod == mod) {
                for (Setting s : mod.getSettings()) {
                    if (s.isVisible()) h += SET_H;
                }
            }
        }
        return h;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        int x = (int)mx, y = (int)my;

        for (int ci = 0; ci < CATS.length; ci++) {
            int px = PX[ci], py = PY[ci];

            // Header click
            if (x >= px && x <= px + PANEL_W && y >= py && y <= py + PANEL_HEADER) {
                if (btn == 0) {
                    draggedPanel = ci;
                    dragOffX = x - px;
                    dragOffY = y - py;
                } else if (btn == 1) {
                    OPEN[ci] = !OPEN[ci];
                }
                return true;
            }

            if (!OPEN[ci]) continue;

            List<Module> mods = Modules.getModulesByCategory(CATS[ci]);
            int ey = py + PANEL_HEADER;

            for (Module mod : mods) {
                if (x >= px && x <= px + PANEL_W && y >= ey && y <= ey + MOD_H) {
                    if (btn == 0) mod.toggle();
                    else if (btn == 1) openedMod = (openedMod == mod ? null : mod);
                    return true;
                }
                ey += MOD_H + 1;

                if (openedMod == mod) {
                    for (Setting s : mod.getSettings()) {
                        if (!s.isVisible()) continue;
                        if (x >= px && x <= px + PANEL_W && y >= ey && y <= ey + SET_H) {
                            handleSettingClick(s, btn, x - px, y - ey, px);
                            return true;
                        }
                        ey += SET_H;
                    }
                }
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (draggedPanel >= 0) {
            PX[draggedPanel] = (int)mx - dragOffX;
            PY[draggedPanel] = (int)my - dragOffY;
            return true;
        }

        if (draggingSetting != null && btn == 0) {
            float relX = (float)mx - sliderStartX;
            float pct = relX / (PANEL_W - 10f);
            if (draggingSetting instanceof FloatSetting fs) {
                fs.setValue(Math.max(fs.getMin(), Math.min(fs.getMax(), fs.getMin() + pct * (fs.getMax() - fs.getMin()))));
            } else if (draggingSetting instanceof DoubleSlider ds) {
                ds.setValue(Math.max(ds.getMinValue(), Math.min(ds.getMaxValue(), ds.getMinValue() + pct * (ds.getMaxValue() - ds.getMinValue()))));
            } else if (draggingSetting instanceof IntegerSetting is) {
                is.setValue((int) Math.round(is.getMin() + pct * (is.getMax() - is.getMin())));
                is.setValue(Math.max(is.getMin(), Math.min(is.getMax(), is.getValue())));
            }
            return true;
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        draggedPanel = -1;
        draggingSetting = null;
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        DeltaTracker.setDeltaScroll((int) delta);
        return super.mouseScrolled(mx, my, delta);
    }

    private void handleSettingClick(Setting s, int btn, int relX, int relY, int px) {
        if (s instanceof CheckBox cb) {
            cb.setToggled(!cb.isToggled());
        } else if (s instanceof Mode m) {
            m.cycle();
        } else if (s instanceof MultiMode mm) {
            // cycle first key
        } else if (s instanceof FloatSetting fs) {
            draggingSetting = fs;
            sliderStartX = px + 5 + (int)(((fs.getValue() - fs.getMin()) / (fs.getMax() - fs.getMin())) * (PANEL_W - 10));
            sliderStartVal = fs.getValue();
        } else if (s instanceof DoubleSlider ds) {
            draggingSetting = ds;
            sliderStartX = px + 5 + (int)(((ds.getValue() - ds.getMinValue()) / (ds.getMaxValue() - ds.getMinValue())) * (PANEL_W - 10));
            sliderStartVal = (float)ds.getValue();
        } else if (s instanceof IntegerSetting is) {
            if (btn == 0) is.setValue(Math.min(is.getMax(), is.getValue() + 1));
            else if (btn == 1) is.setValue(Math.max(is.getMin(), is.getValue() - 1));
        } else if (s instanceof ColorSetting cs) {
            cs.setRainbow(!cs.isRainbow());
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
