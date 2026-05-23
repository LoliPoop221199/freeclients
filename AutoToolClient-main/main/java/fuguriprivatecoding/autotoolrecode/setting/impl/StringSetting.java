package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import imgui.ImGui;
import imgui.type.ImString;
import lombok.Getter;
import lombok.Setter;

import java.util.function.BooleanSupplier;

@Getter
@Setter
public class StringSetting extends Setting {

    private String value;

    public StringSetting(String name, SettingAble parent, String defaultValue) {
        super(name, parent);
        this.value = defaultValue == null ? "" : defaultValue;
    }

    public StringSetting(String name, SettingAble parent, BooleanSupplier visible, String defaultValue) {
        super(name, parent, visible);
        this.value = defaultValue == null ? "" : defaultValue;
    }

    public void setValue(String value) {
        this.value = value == null ? "" : value;
    }

    private final ImString imString = new ImString(256);

    @Override
    public void render() {
        ImGui.pushID(hashCode());

        if (!imString.get().equals(value)) {
            imString.set(value);
        }

        if (ImGui.inputText(getName(), imString)) {
            value = imString.get();
        }

        ImGui.popID();
    }

    @Override
    public JsonObject getObject() {
        JsonObject object = new JsonObject();
        object.addProperty("value", value);
        return object;
    }

    @Override
    public void setObject(JsonObject object) {
        value = object.get("value").getAsString();
    }
}