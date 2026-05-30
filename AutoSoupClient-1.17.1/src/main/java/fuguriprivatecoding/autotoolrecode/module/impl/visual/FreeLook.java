package fuguriprivatecoding.autotoolrecode.module.impl.visual;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;

@ModuleInfo(name = "FreeLook", category = Category.VISUAL, description = "Свободный обзор в третьем лице.")
public class FreeLook extends Module {
    private int prevView;
    @Override public void onEnable() { if (mc.options != null) { prevView = mc.options.getCameraType().ordinal(); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); } }
    @Override public void onDisable() { if (mc.options != null) mc.options.setCameraType(net.minecraft.client.CameraType.values()[prevView]); }
    @Override public void onEvent(Event event) {}
}
