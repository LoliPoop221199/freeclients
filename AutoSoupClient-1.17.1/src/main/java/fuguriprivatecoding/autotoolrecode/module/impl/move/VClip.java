package fuguriprivatecoding.autotoolrecode.module.impl.move;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.FloatSetting;

@ModuleInfo(name = "VClip", category = Category.MOVE, description = "Телепортирует вертикально.")
public class VClip extends Module {
    FloatSetting distance = new FloatSetting("Distance", this, -10f, 10f, 2f, 0.5f);

    @Override
    public void onEnable() {
        if (mc.player != null) {
            mc.player.setPos(mc.player.getX(), mc.player.getY() + distance.getValue(), mc.player.getZ());
        }
        setToggled(false);
    }
}
