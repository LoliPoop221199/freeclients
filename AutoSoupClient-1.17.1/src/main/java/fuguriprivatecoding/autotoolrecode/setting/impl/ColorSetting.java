package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.util.function.BooleanSupplier;

@Getter @Setter
public class ColorSetting extends Setting {
    private Color color;
    private int alpha;
    private boolean rainbow = false;
    private float rainbowSpeed = 1f;
    private float rainbowOffset = 0f;

    public ColorSetting(String name, SettingAble parent) {
        super(name, parent);
        this.color = new Color(255, 255, 255, 255);
        this.alpha = 255;
    }

    public ColorSetting(String name, SettingAble parent, int alpha) {
        super(name, parent);
        this.color = new Color(255, 255, 255, alpha);
        this.alpha = alpha;
    }

    public ColorSetting(String name, SettingAble parent, BooleanSupplier visible) {
        super(name, parent, visible);
        this.color = new Color(255, 255, 255, 255);
        this.alpha = 255;
    }

    public ColorSetting(String name, SettingAble parent, BooleanSupplier visible, int alpha) {
        super(name, parent, visible);
        this.color = new Color(255, 255, 255, alpha);
        this.alpha = alpha;
    }

    public Color getFadedColor() {
        if (rainbow) {
            float hue = (float)((System.currentTimeMillis() / (1000f / rainbowSpeed) + rainbowOffset) % 1.0f);
            Color c = Color.getHSBColor(hue, 1f, 1f);
            return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
        }
        return color;
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        o.addProperty("r", color.getRed());
        o.addProperty("g", color.getGreen());
        o.addProperty("b", color.getBlue());
        o.addProperty("a", color.getAlpha());
        o.addProperty("rainbow", rainbow);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        if (object.has("r")) {
            color = new Color(
                object.get("r").getAsInt(),
                object.get("g").getAsInt(),
                object.get("b").getAsInt(),
                object.get("a").getAsInt()
            );
            alpha = color.getAlpha();
        }
        if (object.has("rainbow")) rainbow = object.get("rainbow").getAsBoolean();
    }
}
