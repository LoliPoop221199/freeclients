package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

/**
 * Toggles vanilla 1.17.1 name-tag rendering distance / armor display.
 * Read by {@code MixinEntityRenderDispatcher} (configured separately) or by
 * Fabric event hooks; here we only expose the configuration.
 */
@ModuleInfo(name = "NameTags", category = Category.VISUAL, description = "Стилизация ников над игроками.")
public class NameTags extends Module {

    public final FloatSetting scale = new FloatSetting("Scale", this, 0.5f, 4f, 1.5f, 0.1f);
    public final CheckBox health = new CheckBox("ShowHealth", this, true);
    public final CheckBox armor  = new CheckBox("ShowArmor", this, false);
    public final CheckBox background = new CheckBox("Background", this, true);
    public final CheckBox onlyPlayers = new CheckBox("OnlyPlayers", this, true);

    public static NameTags instance;

    public NameTags() { instance = this; }

    @Override public void onEvent(Event event) { /* hooks read settings via static instance */ }
}
