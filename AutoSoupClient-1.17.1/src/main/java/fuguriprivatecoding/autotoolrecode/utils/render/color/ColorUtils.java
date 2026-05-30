package fuguriprivatecoding.autotoolrecode.utils.render.color;

import java.awt.*;

public class ColorUtils {
    public static int toARGB(Color color) {
        return (color.getAlpha() << 24) | (color.getRed() << 16) | (color.getGreen() << 8) | color.getBlue();
    }

    public static Color rainbow(float speed, float offset) {
        float hue = (float)((System.currentTimeMillis() / (1000f / speed) + offset) % 1.0f);
        return Color.getHSBColor(hue, 1f, 1f);
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
