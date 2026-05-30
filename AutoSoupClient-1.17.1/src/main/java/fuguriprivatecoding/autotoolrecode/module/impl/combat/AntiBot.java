package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.utils.target.TargetStorage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import java.util.List;

@ModuleInfo(name = "AntiBot", category = Category.COMBAT, description = "Фильтрует ботов из списка целей.")
public class AntiBot extends Module {
    private final IntegerSetting maxPing = new IntegerSetting("MaxBotPing", this, 0, 1000, 50);
    private final List<Integer> botIds = new ArrayList<>();

    @Override
    public void onDisable() {
        botIds.clear();
    }

    @Override
    public void onEvent(Event event) {
        if (event instanceof TickEvent) {
            botIds.clear();
            if (mc.level == null) return;
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e instanceof Player p && p != mc.player) {
                    // Basic bot detection: player not in tab list
                    if (mc.level.getPlayerByUUID(p.getUUID()) == null) {
                        botIds.add(p.getId());
                    }
                }
            }
        }
    }

    public boolean isBot(int id) {
        return botIds.contains(id);
    }
}
