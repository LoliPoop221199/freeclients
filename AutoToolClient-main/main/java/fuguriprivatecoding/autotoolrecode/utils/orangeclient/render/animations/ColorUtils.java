package fuguriprivatecoding.autotoolrecode.utils.orangeclient.render.animations;


public final class ColorUtils {

    private ColorUtils() {}

    public static int withAlpha(int color, int alpha) {
        alpha = Math.max(0, Math.min(255, alpha));
        return ((alpha & 0xFF) << 24) | (color & 0x00FFFFFF);
    }

    public static int multiplyAlpha(int color, float multiplier) {
        float a = ((color >>> 24) & 0xFF) * Math.clamp(multiplier, 0.0f, 1.0f);
        return withAlpha(color, Math.round(Math.max(0, a)));
    }

    public static int applyAlpha(int color, float globalAlphaMult) {
        return multiplyAlpha(color, globalAlphaMult);
    }

    public static int lerpColor(int from, int to, float progress) {
        float t = Math.clamp(progress, 0.0f, 1.0f);
        int a1 = (from >>> 24) & 0xFF, r1 = (from >>> 16) & 0xFF, g1 = (from >>> 8) & 0xFF, b1 = from & 0xFF;
        int a2 = (to >>> 24) & 0xFF, r2 = (to >>> 16) & 0xFF, g2 = (to >>> 8) & 0xFF, b2 = to & 0xFF;
        return ((int) (a1 + (a2 - a1) * t) << 24)
                | ((int) (r1 + (r2 - r1) * t) << 16)
                | ((int) (g1 + (g2 - g1) * t) << 8)
                | (int) (b1 + (b2 - b1) * t);
    }

    public static int applyHoverColor(int baseColor, float hoverProgress) {
        if (hoverProgress <= 0.001f) return baseColor;
        int r = (baseColor >> 16) & 0xFF;
        int g = (baseColor >> 8) & 0xFF;
        int b = baseColor & 0xFF;
        int a = (baseColor >> 24) & 0xFF;
        float avg = (r + g + b) / 3.0f;
        float factor = avg > 160 ? -0.18f : 0.28f;
        return (a << 24)
                | (Math.clamp((int)(r * (1.0f + factor * hoverProgress)), 0, 255) << 16)
                | (Math.clamp((int)(g * (1.0f + factor * hoverProgress)), 0, 255) << 8)
                |  Math.clamp((int)(b * (1.0f + factor * hoverProgress)), 0, 255);
    }
}