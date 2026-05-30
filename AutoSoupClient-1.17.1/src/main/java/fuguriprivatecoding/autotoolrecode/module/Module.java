package fuguriprivatecoding.autotoolrecode.module;

import com.google.gson.JsonObject;
import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.EventListener;
import fuguriprivatecoding.autotoolrecode.event.Events;
import fuguriprivatecoding.autotoolrecode.setting.Setting;
import fuguriprivatecoding.autotoolrecode.utils.Utils;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.Imports;
import fuguriprivatecoding.autotoolrecode.utils.interfaces.SettingAble;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class Module implements Imports, SettingAble, EventListener {

    final ModuleInfo annotation = getClass().getAnnotation(ModuleInfo.class);

    @Getter final String name = annotation.name();
    @Getter final Category category = annotation.category();
    @Setter @Getter int key = annotation.key();
    @Getter boolean toggled;
    @Getter final List<Setting> settings = new ArrayList<>();
    @Setter @Getter boolean hide = annotation.hide();
    @Getter String description = annotation.description();

    @Getter @Setter boolean isHovered;

    // Simplified animation values (0.0 or 1.0 without animation lib)
    @Getter private float arrayListAnimValue = 0f;
    @Getter private float toggleAnimValue = 0f;

    public Module() {
        setToggled(annotation.toggled());
    }

    public void toggle() {
        toggled = !toggled;

        if (toggled) {
            Events.register(this);
            onEnable();
            arrayListAnimValue = 1f;
            toggleAnimValue = 1f;
        } else {
            Events.unregister(this);
            onDisable();
            arrayListAnimValue = 0f;
            toggleAnimValue = 0f;
        }
    }

    public void onEnable() {}
    public void onDisable() {}

    @Override
    public boolean listen() {
        return Utils.isWorldLoaded() && toggled;
    }

    public void onEvent(Event event) {}

    public void setToggled(boolean toggled) {
        if (this.toggled != toggled) {
            toggle();
        }
    }

    public String getSuffix() { return ""; }

    @Override
    public void addSetting(Setting setting) { settings.add(setting); }

    @Override
    public void addSettings(Setting... settings) {
        this.settings.addAll(List.of(settings));
    }

    @Override
    public void setVisible(boolean visible) {}

    @Override
    public void setVisible(BooleanSupplier visible) {}

    public boolean isAnimating() {
        return false;
    }

    public JsonObject getObject() {
        JsonObject object = new JsonObject();
        object.addProperty("toggl", toggled);
        object.addProperty("hide", hide);
        for (Setting setting : settings) {
            JsonObject settingObject = setting.getObject();
            object.add(setting.getName(), settingObject);
        }
        return object;
    }

    public void setObject(JsonObject object, boolean includeStates) {
        if (object != null) {
            if (includeStates) {
                setToggled(object.get("toggl").getAsBoolean());
                setHide(object.get("hide").getAsBoolean());
            }
            for (Setting setting : settings) {
                JsonObject settingObject = object.getAsJsonObject(setting.getName());
                if (settingObject != null) setting.setObject(settingObject);
            }
        }
    }
}
