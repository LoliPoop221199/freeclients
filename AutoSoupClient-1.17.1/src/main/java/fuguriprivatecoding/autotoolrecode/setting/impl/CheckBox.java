package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.util.function.BooleanSupplier;

@Getter @Setter
public class CheckBox extends Setting {
    boolean toggled;

    public CheckBox(String name, SettingAble parent) {
        super(name, parent);
        toggled = false;
    }

    public CheckBox(String name, SettingAble parent, boolean toggled) {
        super(name, parent);
        this.toggled = toggled;
    }

    public CheckBox(String name, SettingAble parent, BooleanSupplier visible) {
        super(name, parent, visible);
        toggled = false;
    }

    public CheckBox(String name, SettingAble parent, BooleanSupplier visible, boolean toggled) {
        super(name, parent, visible);
        this.toggled = toggled;
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        o.addProperty("toggled", toggled);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        toggled = object.get("toggled").getAsBoolean();
    }
}
