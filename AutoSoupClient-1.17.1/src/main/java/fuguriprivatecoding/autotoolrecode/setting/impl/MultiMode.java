package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

@Getter @Setter
public class MultiMode extends Setting {
    private final Map<String, Boolean> modeMap = new LinkedHashMap<>();

    public MultiMode(String name, SettingAble parent) { super(name, parent); }
    public MultiMode(String name, SettingAble parent, BooleanSupplier visible) { super(name, parent, visible); }

    public MultiMode addModes(String... modes) {
        for (String m : modes) modeMap.put(m, false);
        return this;
    }

    public MultiMode add(String mode) {
        modeMap.put(mode, false);
        return this;
    }

    public boolean get(String mode) {
        return modeMap.getOrDefault(mode, false);
    }

    public void set(String mode, boolean value) {
        modeMap.put(mode, value);
    }

    public void toggle(String mode) {
        modeMap.put(mode, !modeMap.getOrDefault(mode, false));
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        modeMap.forEach(o::addProperty);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        modeMap.forEach((key, val) -> {
            if (object.has(key)) modeMap.put(key, object.get(key).getAsBoolean());
        });
    }
}
