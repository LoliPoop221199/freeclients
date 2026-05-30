package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.StringSetting;

@ModuleInfo(name = "Teams", category = Category.COMBAT, description = "Определяет союзников по цвету ника.")
public class Teams extends Module {
    public final StringSetting teamColor = new StringSetting("TeamColor", this, "§a");
    public final StringSetting teamPrefix = new StringSetting("TeamPrefix", this, "");

    public boolean isTeam(String name) {
        return name != null && (name.startsWith(teamColor.getValue()) || name.startsWith(teamPrefix.getValue()));
    }
}
