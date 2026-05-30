package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

@Getter @Setter
public class Mode extends Setting {
    private String mode = "";
    private List<String> modes = new ArrayList<>();

    public Mode(String name, SettingAble parent) {
        super(name, parent);
    }

    public Mode(String name, SettingAble parent, BooleanSupplier visible) {
        super(name, parent, visible);
    }

    public Mode addModes(String... modes) {
        this.modes.addAll(List.of(modes));
        if (this.mode.isEmpty() && !this.modes.isEmpty()) this.mode = this.modes.get(0);
        return this;
    }

    public Mode addMode(String mode) {
        modes.add(mode);
        if (this.mode.isEmpty()) this.mode = mode;
        return this;
    }

    public Mode setMode(String mode) {
        this.mode = mode;
        return this;
    }

    public boolean is(String mode) {
        return this.mode.equalsIgnoreCase(mode);
    }

    public void cycle() {
        if (modes.isEmpty()) return;
        int idx = modes.indexOf(mode);
        mode = modes.get((idx + 1) % modes.size());
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        o.addProperty("mode", mode);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        if (object.has("mode")) mode = object.get("mode").getAsString();
    }
}
