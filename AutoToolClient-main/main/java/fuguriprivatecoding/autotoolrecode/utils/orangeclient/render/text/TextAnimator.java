package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.text;


import fuguriprivatecoding.autotoolrecode.utils.animation.Easing;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations.AnimationUtils;
import fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations.ColorUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.renderer.GlStateManager;

public class TextAnimator {
    public enum Mode { MORPH, REVEAL, CONCEAL }

    @Getter
    private String text = "";
    private String oldText = "";
    private float progress = 1.0f;
    private Mode mode = Mode.REVEAL;
    private float speed = 1.0f;
    @Setter
    private float slideDirection = 1.0f;
    private float startDelay = 0.0f;

    public void setStartDelay(float delayMs) { this.startDelay = Math.max(0, delayMs); }

    private static final float BASE_DURATION_MS = 150;

    public void setSpeed(float speed) { this.speed = Math.max(0.1f, speed); }

    public boolean isFinished() { return progress >= 1.0f; }

    public void forceSet(String text) {
        this.text = text == null ? "" : text;
        this.oldText = this.text;
        this.progress = 1.0f;
        this.startDelay = 0.0f;
    }

    public void setText(String newText, Mode newMode) {
        String nt = newText == null ? "" : newText;
        if (nt.equals(text) && this.mode == newMode && progress >= 1.0f) return;
        this.oldText = this.text;
        this.text = nt;
        this.mode = newMode;
        this.progress = 0.0f;
        this.startDelay = 0.0f;
    }

    public void tick(float deltaMs) {
        if (startDelay > 0) {
            startDelay -= deltaMs;
            return;
        }
        if (progress < 1.0f) {
            progress += deltaMs / (BASE_DURATION_MS / speed);
            if (progress > 1.0f) progress = 1.0f;
        }
    }

    public void render(IFontRenderer fr, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty() || ((color >> 24) & 0xFF) < 4) return;

        if (progress >= 1.0f) {
            if (mode == Mode.CONCEAL) return;
            int xi = Math.round(x);
            int yi = Math.round(y);
            if (shadow) fr.drawStringWithShadow(text, xi, yi, color);
            else        fr.drawString(text, xi, yi, color);
            return;
        }

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);

        if (mode == Mode.MORPH) {
            float inAlpha = (float) Easing.OUT_CUBIC.get(progress);

            float slideRange = 16.0f;
            if (!oldText.isEmpty()) {
                float outScale = 1.0f - 0.15f * inAlpha;
                float outAlpha = 1.0f - inAlpha;
                float outSlide = -slideDirection * slideRange * inAlpha;
                drawMorphLayer(fr, oldText, x, y, color, outAlpha, outScale, outSlide, shadow);
            }
            float inScale = 0.85f + 0.15f * inAlpha;
            float inSlide = slideDirection * slideRange * (1.0f - inAlpha);
            drawMorphLayer(fr, text, x, y, color, inAlpha, inScale, inSlide, shadow);

        } else if (mode == Mode.REVEAL) {
            drawReveal(fr, text, x, y, color, progress, shadow);
        } else if (mode == Mode.CONCEAL) {
            drawReveal(fr, text, x, y, color, 1.0f - progress, shadow);
        }
    }

    private void drawMorphLayer(IFontRenderer fr, String text, float x, float y, int color, float alpha, float scale, float slideOffsetX, boolean shadow) {
        if (text == null || text.isEmpty() || alpha <= 0.02f) return;
        int layerColor = ColorUtils.multiplyAlpha(color, alpha);
        if (((layerColor >> 24) & 0xFF) < 4) return;
        float textWidth = fr.getStringWidth(text) * scale;
        float centeredX = x - (textWidth - fr.getStringWidth(text)) / 2.0f;
        float drawY = y + (1.0f - scale) * fr.getHeight() * 0.5f;
        float finalX = centeredX + slideOffsetX;

        if (Math.abs(scale - 1.0f) < 0.03f && Math.abs(slideOffsetX) < 0.5f) {
            int xi = Math.round(finalX);
            int yi = Math.round(drawY);
            if (shadow) fr.drawStringWithShadow(text, xi, yi, layerColor);
            else        fr.drawString(text, xi, yi, layerColor);
            return;
        }

        GlStateManager.pushMatrix();
        float cx = Math.round(finalX + textWidth * 0.5f);
        float cy = Math.round(drawY + fr.getHeight() * scale * 0.5f);
        GlStateManager.translate(cx, cy, 0);
        GlStateManager.scale(scale, scale, 1.0f);

        float localX = -fr.getStringWidth(text) * 0.5f;
        float localY = -fr.getHeight() * 0.5f;

        if (shadow) fr.drawStringWithShadow(text, localX, localY, layerColor);
        else        fr.drawString(text, localX, localY, layerColor);

        GlStateManager.popMatrix();
    }

    private void drawReveal(IFontRenderer fr, String text, float x, float y, int color, float prog, boolean shadow) {
        if (text == null || text.isEmpty() || ((color >> 24) & 0xFF) < 4) return;

        float perCharDelay = 0.6f / text.length();
        float charWindow = 0.5f;
        float cursorX = x;
        int baseAlpha = (color >> 24) & 0xFF;

        for (int i = 0; i < text.length(); i++) {
            String glyph = String.valueOf(text.charAt(i));
            int glyphWidth = fr.getStringWidth(glyph);

            float start, end;
            start = i * perCharDelay;
            end   = Math.min(1.0f, start + charWindow);

            float charProg = AnimationUtils.clamp(
                    (prog - start) / Math.max(0.0001f, end - start), 0.0f, 1.0f
            );

            if (charProg <= 0.0f || " ".equals(glyph)) {
                cursorX += glyphWidth;
                continue;
            }

            float easedChar = (float) Easing.OUT_CUBIC.get(charProg);

            int alpha = Math.max(0, Math.round(baseAlpha * easedChar));
            if (alpha < 4) {
                cursorX += glyphWidth;
                continue;
            }
            int glyphColor = ColorUtils.withAlpha(color, alpha);

            int yOffset = Math.round((1.0f - easedChar) * -3.0f);

            int drawX = Math.round(cursorX);
            int drawY = Math.round(y + yOffset);

            if (shadow) fr.drawStringWithShadow(glyph, drawX, drawY, glyphColor);
            else        fr.drawString(glyph, drawX, drawY, glyphColor);

            cursorX += glyphWidth;
        }
    }
}