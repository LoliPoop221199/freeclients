package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.util.Random;
import java.util.function.BooleanSupplier;

@Getter @Setter
public class DoubleSlider extends Setting {
    double minValue, maxValue, value, step;
    private final Random random = new Random();

    public DoubleSlider(String name, SettingAble parent, double minValue, double maxValue, double value, double step) {
        super(name, parent);
        this.minValue = minValue; this.maxValue = maxValue; this.value = value; this.step = step;
    }

    public DoubleSlider(String name, SettingAble parent, BooleanSupplier visible, double minValue, double maxValue, double value, double step) {
        super(name, parent, visible);
        this.minValue = minValue; this.maxValue = maxValue; this.value = value; this.step = step;
    }

    public double getRandomizedDoubleValue() {
        return value + random.nextGaussian() * step * 0.3;
    }

    public int getRandomizedIntValue() {
        return (int) Math.round(getRandomizedDoubleValue());
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        o.addProperty("value", value);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        value = object.get("value").getAsDouble();
    }
}
