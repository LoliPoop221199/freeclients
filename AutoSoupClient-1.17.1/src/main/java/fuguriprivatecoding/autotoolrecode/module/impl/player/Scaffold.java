package fuguriprivatecoding.autotoolrecode.module.impl.player;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.CheckBox;
import fuguriprivatecoding.autotoolrecode.setting.impl.IntegerSetting;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Simplified 1.17.1 Scaffold: looks down and places block under feet while moving.
 */
@ModuleInfo(name = "Scaffold", category = Category.PLAYER, description = "Автоматический мост из блоков под ногами.")
public class Scaffold extends Module {

    private final IntegerSetting placeDelay = new IntegerSetting("PlaceDelay", this, 0, 250, 50);
    private final CheckBox tower    = new CheckBox("Tower", this, false);
    private final CheckBox sneak    = new CheckBox("Sneak", this, false);
    private final CheckBox keepRotation = new CheckBox("KeepRotation", this, false);

    private final StopWatch timer = new StopWatch();
    private float origYaw, origPitch;
    private boolean rotated;

    @Override
    public void onDisable() {
        if (mc.player != null && rotated) {
            mc.player.setYRot(origYaw);
            mc.player.setXRot(origPitch);
            rotated = false;
        }
    }

    @Override
    public void onEvent(Event event) {
        if (!(event instanceof TickEvent)) return;
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.gameMode == null) return;

        int slot = findBlockSlot();
        if (slot == -1) return;

        // Look down (or face the gap)
        BlockPos below = new BlockPos(player.getX(), player.getY() - 1, player.getZ());
        if (!mc.level.getBlockState(below).getMaterial().isReplaceable() == false) {
            // already block below
            if (!tower.isToggled()) return;
        }

        if (!keepRotation.isToggled()) {
            origYaw = player.getYRot();
            origPitch = player.getXRot();
            player.setXRot(80f);
            rotated = true;
        }

        if (!timer.reachedMS(placeDelay.getValue())) return;

        BlockPos placeAgainst = findPlaceAgainst(below);
        if (placeAgainst == null) return;

        Direction face = findOpenFace(placeAgainst);
        if (face == null) return;

        int prev = player.getInventory().selected;
        player.getInventory().selected = slot;

        Vec3 hit = Vec3.atCenterOf(placeAgainst).add(
            face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        BlockHitResult hr = new BlockHitResult(hit, face, placeAgainst, false);

        if (sneak.isToggled()) player.setShiftKeyDown(true);
        mc.gameMode.useItemOn(player, mc.level, InteractionHand.MAIN_HAND, hr);
        player.swing(InteractionHand.MAIN_HAND);
        if (sneak.isToggled()) player.setShiftKeyDown(false);

        player.getInventory().selected = prev;
        timer.reset();

        if (keepRotation.isToggled()) {
            player.setYRot(origYaw);
            player.setXRot(origPitch);
        }
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getItem(i);
            if (!s.isEmpty() && s.getItem() instanceof BlockItem) return i;
        }
        return -1;
    }

    private BlockPos findPlaceAgainst(BlockPos below) {
        BlockPos[] tries = {
            below.below(),
            below.north(), below.south(),
            below.east(),  below.west()
        };
        for (BlockPos p : tries) {
            if (!mc.level.getBlockState(p).getMaterial().isReplaceable()) return p;
        }
        return null;
    }

    private Direction findOpenFace(BlockPos against) {
        for (Direction d : Direction.values()) {
            if (mc.level.getBlockState(against.relative(d)).getMaterial().isReplaceable()) return d;
        }
        return Direction.UP;
    }
}
