package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.util.Random;
import java.util.function.BooleanSupplier;

@Getter @Setter
public class FloatSetting extends Setting {
    float min, max, value, step;
    private final Random random = new Random();

    public FloatSetting(String name, SettingAble parent, float min, float max, float value, float step) {
        super(name, parent);
        this.min = min; this.max = max; this.value = value; this.step = step;
    }

    public FloatSetting(String name, SettingAble parent, BooleanSupplier visible, float min, float max, float value, float step) {
        super(name, parent, visible);
        this.min = min; this.max = max; this.value = value; this.step = step;
    }

    public float getRandomizedValue() {
        return value + (float)(random.nextGaussian() * step * 0.5);
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        o.addProperty("value", value);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        value = object.get("value").getAsFloat();
    }
}
