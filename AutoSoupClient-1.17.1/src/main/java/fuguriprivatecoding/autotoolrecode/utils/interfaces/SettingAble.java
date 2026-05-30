package fuguriprivatecoding.autotoolrecode.utils.interfaces;

import fuguriprivatecoding.autotoolrecode.setting.Setting;

import java.util.function.BooleanSupplier;

public interface SettingAble {
    void addSetting(Setting setting);
    void addSettings(Setting... settings);
    void setVisible(boolean visible);
    void setVisible(BooleanSupplier visible);
}
