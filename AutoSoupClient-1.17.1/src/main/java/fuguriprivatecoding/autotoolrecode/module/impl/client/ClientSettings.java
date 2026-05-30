package fuguriprivatecoding.autotoolrecode.module.impl.client;

import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.*;

@ModuleInfo(name = "ClientSettings", category = Category.CLIENT, hide = true)
public class ClientSettings extends Module {
    public final CheckBox watermark = new CheckBox("Watermark", this, true);
    public final CheckBox notifications = new CheckBox("Notifications", this, true);
    public final IntegerSetting guiScale = new IntegerSetting("GuiScale", this, 1, 5, 2);
}
