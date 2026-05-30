package fuguriprivatecoding.autotoolrecode.setting.impl;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class KeyBind extends Setting {
    private int key;

    public KeyBind(String name, SettingAble parent, int defaultKey) {
        super(name, parent);
        this.key = defaultKey;
    }

    @Override
    public JsonObject getObject() {
        JsonObject o = new JsonObject();
        o.addProperty("key", key);
        return o;
    }

    @Override
    public void setObject(JsonObject object) {
        if (object.has("key")) key = object.get("key").getAsInt();
    }
}
