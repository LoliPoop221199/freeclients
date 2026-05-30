package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.util.function.BooleanSupplier;

@Getter @Setter
public class StringSetting extends Setting {
    private String value;

    public StringSetting(String name, SettingAble parent, String defaultValue) {
        super(name, parent);
        this.value = defaultValue;
    }

    public StringSetting(String name, SettingAble parent, BooleanSupplier visible, String defaultValue) {
        super(name, parent, visible);
        this.value = defaultValue;
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        o.addProperty("value", value);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        if (object.has("value")) value = object.get("value").getAsString();
    }
}
