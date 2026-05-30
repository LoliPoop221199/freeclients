package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

@ModuleInfo(name = "AutoTool", category = Category.PLAYER, description = "Автовыбор лучшего инструмента под блок.")
public class AutoTool extends Module {
    @Override public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.hitResult == null) return;
        if (mc.hitResult.getType() != HitResult.Type.BLOCK) return;
        BlockState state = mc.level.getBlockState(((BlockHitResult)mc.hitResult).getBlockPos());
        int best = -1; float bestSpeed = 1f;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.isEmpty()) continue;
            float sp = s.getDestroySpeed(state);
            if (sp > bestSpeed) { bestSpeed = sp; best = i; }
        }
        if (best != -1 && best != p.getInventory().selected) p.getInventory().selected = best;
    }
}
