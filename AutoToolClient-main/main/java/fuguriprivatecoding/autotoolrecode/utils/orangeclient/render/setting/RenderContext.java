package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.setting;


import fuguriprivatecoding.autotoolrecode.setting.impl.ColorSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.setting.impl.MultiMode;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations.Timing;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text.IFontRenderer;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text.TextAnimator;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class RenderContext {

    public FontRenderer fr;
    public IFontRenderer fontAdapter;
    public int mouseX, mouseY;
    public boolean leftClicked, leftDown;
    public boolean allowInteraction;
    public boolean settingsPanelInteractive;
    public boolean draggingWindow, resizingWindow;
    public float clampedProgress;
    public float rowProgress;
    public float textProgress;
    public int slotIndex;
    public float catSpeedMul;
    public float renderAlpha;
    public float renderScale, renderPivotX, renderPivotY;
    public Module settingsRenderModule;
    public float deltaMs;
    public float booleanToggleSpeed;
    public float sliderSpeed;
    public float modeExpandSpeed;
    public float hoverSpeed;
    public float morphSpeed;
    public float fieldAnimSpeed;
    public float selectionSpeed;
    public float settingVisSpeed;
    public boolean settingMorphTransition;
    public boolean colorTrueFalse;
    public int enabledColor, disabledColor;
    public boolean useShadow;
    public IntegerSetting editingNumber;
    public IntegerSetting draggingNumber;
    public ColorSetting draggingColor;
    public int colorDragMode;
    public MultiMode draggingMultiBoolean;
    public String draggingMultiBooleanKey;
    public Module bindingTarget;
    public ScaledResolution sr;

    public int applyAlpha(int color, float multiplier) {
        return multiplyAlpha(color, renderAlpha * Math.clamp(multiplier, 0.0F, 1.0F));
    }

    public static int multiplyAlpha(int color, float multiplier) {
        float a = ((color >>> 24) & 0xFF) * Math.clamp(multiplier, 0.0F, 1.0F);
        return withAlpha(color, Math.round(Math.max(0, a)));
    }

    public static int withAlpha(int color, int alpha) {
        alpha = Math.clamp(alpha, 0, 255);
        return ((alpha & 0xFF) << 24) | (color & 0x00FFFFFF);
    }

    public static int lerpColor(int from, int to, float progress) {
        float t = Math.clamp(progress, 0.0F, 1.0F);
        int a1 = (from >>> 24) & 0xFF, r1 = (from >>> 16) & 0xFF, g1 = (from >>> 8) & 0xFF, b1 = from & 0xFF;
        int a2 = (to >>> 24) & 0xFF, r2 = (to >>> 16) & 0xFF, g2 = (to >>> 8) & 0xFF, b2 = to & 0xFF;
        return ((int)(a1+(a2-a1)*t) << 24) | ((int)(r1+(r2-r1)*t) << 16)
                | ((int)(g1+(g2-g1)*t) << 8) | (int)(b1+(b2-b1)*t);
    }

    public void drawGuiText(String text, float x, float y, int color, boolean allowShadow) {
        if (renderAlpha < 0.04F) return;
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        int finalColor = applyAlpha(color, 1.0F);
        if (allowShadow && useShadow) fr.drawStringWithShadow(text, x, y, finalColor);
        else fr.drawString(text, x, y, finalColor);
    }

    public int getTextWidth(String text) {
        return fr.getStringWidth(text);
    }

    public boolean isHovered(float x1, float y1, float x2, float y2) {
        return mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2;
    }

    public static float easeOutCubic(float value) {
        float inv = 1.0F - Math.clamp(value, 0.0F, 1.0F);
        return 1.0F - inv * inv * inv;
    }

    public static float animateExp(float current, float target, float speed) {
        if (Math.abs(target - current) < 0.002F) return target;
        float factor = 1.0F - (float) Math.exp(-Math.max(0.0001F, speed) * Timing.delta());
        return current + (target - current) * factor;
    }

    public static float tuneReveal(float progress) {
        return (float) Math.pow(Math.clamp(progress, 0.0F, 1.0F), 1.0F / Math.max(0.05F, 1.0F));
    }

    public static float phaseProgress(float progress, float start, float end) {
        if (end <= start) return progress >= end ? 1.0F : 0.0F;
        return Math.clamp((progress - start) / (end - start), 0.0F, 1.0F);
    }

    public static float getStaggeredProgress(float progress, int index, float delayStep) {
        float start = Math.min(0.85F, index * delayStep);
        return Math.clamp((progress - start) / Math.max(0.0001F, 1.0F - start), 0.0F, 1.0F);
    }

    public static int applyHoverColor(int baseColor, float hoverProgress) {
        if (hoverProgress <= 0.001F) return baseColor;
        int r = (baseColor >> 16) & 0xFF, g = (baseColor >> 8) & 0xFF, b = baseColor & 0xFF, a = (baseColor >> 24) & 0xFF;
        float avg = (r + g + b) / 3.0F;
        float factor = avg > 160 ? -0.18F : 0.28F;
        return (a << 24)
                | (Math.clamp((int)(r * (1.0F + factor * hoverProgress)), 0, 255) << 16)
                | (Math.clamp((int)(g * (1.0F + factor * hoverProgress)), 0, 255) << 8)
                |  Math.clamp((int)(b * (1.0F + factor * hoverProgress)), 0, 255);
    }

    public void pushRevealTransform(float anchorX, float anchorY, float revealProgress, float offsetX) {
        float eased = easeOutCubic(revealProgress);
        float scale = 0.92F + 0.08F * eased;
        float translateX = (1.0F - eased) * offsetX;
        GL11.glPushMatrix();
        GL11.glTranslatef(anchorX + translateX, anchorY, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        GL11.glTranslatef(-anchorX, -anchorY, 0.0F);
    }

    public void pushScaleTransform(float anchorX, float anchorY, float scale) {
        GL11.glPushMatrix();
        GL11.glTranslatef(anchorX, anchorY, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);
        GL11.glTranslatef(-anchorX, -anchorY, 0.0F);
    }

    public void popTransform() {
        GL11.glPopMatrix();
    }

    public void drawTypedText(String text, float x, float y, int color, float revealProgress) {
        if (renderAlpha < 0.04F) return;
        if (text == null || text.isEmpty()) return;
        float clampedReveal = Math.clamp(revealProgress, 0.0F, 1.0F);
        if (clampedReveal <= 0.0F) return;
        int rawAlpha = (color >>> 24) & 0xFF;
        if ((int)(rawAlpha * clampedReveal * renderAlpha) < 4) return;

        if (clampedReveal >= 0.999F) {
            drawGuiText(text, x, y, color, false);
            return;
        }
        float cursorX = x;
        float perCharDelay = 0.72F / text.length();
        for (int i = 0; i < text.length(); i++) {
            String glyph = String.valueOf(text.charAt(i));
            float start = i * perCharDelay;
            float end = Math.min(1.0F, start + 0.34F);
            float charProgress = Math.clamp((clampedReveal - start) / Math.max(0.0001F, end - start), 0.0F, 1.0F);
            if (charProgress > 0.0F && !" ".equals(glyph)) {
                float eased = easeOutCubic(charProgress);
                float scale = 0.72F + 0.28F * eased;
                float drawX = cursorX - (1.0F - eased) * 2.0F;
                float drawY = y + (1.0F - scale) * fr.FONT_HEIGHT * 0.5F;
                int alpha = Math.max(0, Math.round(((color >>> 24) & 0xFF) * charProgress));
                if (alpha < 4) { cursorX += getTextWidth(glyph); continue; }
                int glyphColor = withAlpha(color, alpha);
                drawScaledText(glyph, drawX, drawY, glyphColor, scale, true);
            }
            cursorX += getTextWidth(glyph);
        }
    }

    public void drawScaledText(String text, float x, float y, int color, float scale, boolean allowShadow) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0);
        GlStateManager.scale(scale, scale, 1);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawGuiText(text, 0, 0, color, allowShadow);
        GlStateManager.popMatrix();
    }

    public void drawAnimatedLineText(TextTransitionState state, String text, float x, float y, int color, float revealProgress) {
        float clampedReveal = Math.clamp(revealProgress, 0.0F, 1.0F);
        if (clampedReveal <= 0.0F) return;

        if (!state.initialized) {
            state.initialized = true;
            state.currentText = text;
            state.progress = 1.0F;
        }
        if (!state.currentText.equals(text)) {
            state.previousText = state.currentText;
            state.currentText = text;
            state.progress = 0.0F;
        }
        if (!state.previousText.isEmpty()) {
            state.progress = animateExp(state.progress, 1.0F, morphSpeed);
            if (state.progress >= 0.98F) { state.progress = 1.0F; state.previousText = ""; }
        } else {
            state.progress = 1.0F;
        }

        if (state.previousText.isEmpty()) {
            drawTypedText(state.currentText, x, y, color, clampedReveal);
            return;
        }

        float outgoingAlpha = clampedReveal * (1.0F - state.progress);
        float incomingAlpha = clampedReveal * state.progress;

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.pushMatrix();

        float easedProgress = easeOutCubic(state.progress);
        float slideRange = 7.0F;
        float outSlideX = state.slideDirection * slideRange * easedProgress;
        float inSlideX  = -state.slideDirection * slideRange * (1.0F - easedProgress);

        drawMorphTextLayer(state.previousText, x, y, color, outgoingAlpha, 0.98F + 0.02F * (1.0F - state.progress), outSlideX);
        drawMorphTextLayer(state.currentText, x, y, color, incomingAlpha, 0.98F + 0.02F * state.progress, inSlideX);

        GlStateManager.popMatrix();
    }

    private void drawMorphTextLayer(String text, float x, float y, int color, float alphaProgress, float scale, float slideOffsetX) {
        if (text == null || text.isEmpty() || alphaProgress <= 0.01F) return;
        float textWidth = fr.getStringWidth(text) * scale;
        float centeredX = x - (textWidth - fr.getStringWidth(text)) / 2.0F;
        int layerColor = multiplyAlpha(color, alphaProgress);
        float drawY = y + (1.0F - scale) * fr.FONT_HEIGHT * 0.5F;
        drawScaledText(text, centeredX + slideOffsetX, drawY, layerColor, scale, false);
    }

    public void renderSettingName(String name, float x, float y, int slotIndex, TextAnimator animator, String[] lastNameRef, int color, float textProgress) {
        if (settingMorphTransition) {
            String prev = lastNameRef[0];
            if (prev == null) {
                animator.setSpeed(3.0f * catSpeedMul);
                animator.setSlideDirection(1.0f);
                animator.setText(name, TextAnimator.Mode.MORPH);
                animator.setStartDelay(slotIndex * 15.0f / catSpeedMul);
            } else if (!prev.equals(name)) {
                animator.setSpeed(3.0f * catSpeedMul);
                animator.setSlideDirection(slotIndex % 2 == 0 ? 1.0f : -1.0f);
                animator.setText(name, TextAnimator.Mode.MORPH);
            }
            lastNameRef[0] = name;
            animator.tick(deltaMs);
            animator.render(fontAdapter, x, y, multiplyAlpha(color, textProgress), true);
        } else {
            drawTypedText(name, x, y, multiplyAlpha(color, textProgress), textProgress);
        }
    }

    public static String getMinMaxSuffix(String name) {
        String lower = name.toLowerCase();
        int iMin = lower.indexOf("min");
        int iMax = lower.indexOf("max");
        if (iMin >= 0) return lower.substring(0, iMin) + lower.substring(iMin + 3);
        if (iMax >= 0) return lower.substring(0, iMax) + lower.substring(iMax + 3);
        return null;
    }
}
