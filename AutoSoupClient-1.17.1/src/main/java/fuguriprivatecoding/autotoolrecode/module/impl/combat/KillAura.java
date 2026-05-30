package fuguriprivatecoding.autotoolrecode.module.impl.combat;

import fuguriprivatecoding.autotoolrecode.event.Event;
import fuguriprivatecoding.autotoolrecode.event.events.player.ClickEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.TickEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.UpdateEvent;
import fuguriprivatecoding.autotoolrecode.event.events.world.WorldChangeEvent;
import fuguriprivatecoding.autotoolrecode.module.Category;
import fuguriprivatecoding.autotoolrecode.module.Module;
import fuguriprivatecoding.autotoolrecode.module.ModuleInfo;
import fuguriprivatecoding.autotoolrecode.setting.impl.*;
import fuguriprivatecoding.autotoolrecode.utils.math.RandomUtils;
import fuguriprivatecoding.autotoolrecode.utils.player.distance.DistanceUtils;
import fuguriprivatecoding.autotoolrecode.utils.rotation.CameraRot;
import fuguriprivatecoding.autotoolrecode.utils.rotation.Rot;
import fuguriprivatecoding.autotoolrecode.utils.rotation.RotUtils;
import fuguriprivatecoding.autotoolrecode.utils.target.TargetStorage;
import fuguriprivatecoding.autotoolrecode.utils.time.StopWatch;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SwordItem;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@ModuleInfo(name = "KillAura", category = Category.COMBAT, description = "Автоматически целится и бьет противника.")
public class KillAura extends Module {

    private final FloatSetting findDistance = new FloatSetting("FindDistance", this, 3, 12, 12, 0.1f);
    private final FloatSetting rotateDistance = new FloatSetting("RotateDistance", this, 3, 12, 6, 0.1f);
    private final FloatSetting clickDistance = new FloatSetting("ClickDistance", this, 3, 12, 3.5f, 0.1f);

    private final MultiMode targets = new MultiMode("Targets", this)
        .addModes("Players", "Mobs", "Animals", "Villagers");

    private final Mode sortType = new Mode("SortType", this)
        .addModes("Distance", "FOV", "HurtTime").setMode("FOV");

    private final DoubleSlider yawSpeed = new DoubleSlider("YawSpeed", this, 0, 180, 90, 1);
    private final DoubleSlider pitchSpeed = new DoubleSlider("PitchSpeed", this, 0, 180, 90, 1);

    private final DoubleSlider CPS = new DoubleSlider("CPS", this, 1, 80, 16, 1);

    private final Mode randomizeMode = new Mode("RandomizeMode", this)
        .addModes("None", "Gaussian").setMode("Gaussian");

    private final DoubleSlider cpsLimiter = new DoubleSlider("CPSLimiter", this,
        () -> randomizeMode.is("Gaussian"), 0, 40, 20, 1);

    private final MultiMode autoDisableIf = new MultiMode("AutoDisableIf", this).addModes("ChangeWorld");

    private final StopWatch clickTimer = new StopWatch();
    private long delay;

    @Override
    public void onDisable() {
        CameraRot.INST.setWillChange(false);
        TargetStorage.setTarget(null);
    }

    @Override
    public void onEvent(Event event) {
        if (event instanceof WorldChangeEvent && autoDisableIf.get("ChangeWorld")) {
            setToggled(false);
        }

        if (event instanceof TickEvent) {
            TargetStorage.setTarget(findNewTarget());
        }

        LivingEntity target = TargetStorage.getTarget();
        if (target == null) return;

        if (event instanceof UpdateEvent && needClicking(target)) {
            if (clickTimer.reachedMS(delay)) {
                this.delay = getDelay();
                clickTimer.reset();
                mc.gameMode.attack(mc.player, target);
                mc.player.swing(InteractionHand.MAIN_HAND);
            }
        }

        if (event instanceof ClickEvent e && e.getButton() == ClickEvent.Button.LEFT) {
            e.cancel();
        }

        if (DistanceUtils.getDistance(target) <= rotateDistance.getValue()) {
            if (event instanceof TickEvent) {
                rotate(target);
            }
        }
    }

    private void rotate(LivingEntity target) {
        Vec3 center = target.getBoundingBox().getCenter();
        Rot needed = RotUtils.getRotationToPoint(center);
        Rot current = new Rot(mc.player.getYRot(), mc.player.getXRot());
        Rot delta = current.deltaTo(needed);

        Rot speed = new Rot(
            (float) yawSpeed.getRandomizedDoubleValue(),
            (float) pitchSpeed.getRandomizedDoubleValue()
        );
        delta.limit(speed);
        delta.fix();

        CameraRot.INST.setUnlocked(true);
        CameraRot.INST.setYaw(mc.player.getYRot() + delta.getYaw());
        CameraRot.INST.setPitch(mc.player.getXRot() + delta.getPitch());
        mc.player.setYRot(CameraRot.INST.getYaw());
        mc.player.setXRot(CameraRot.INST.getPitch());
    }

    private long getDelay() {
        double baseDelay = 1000D / CPS.getRandomizedDoubleValue();
        if (randomizeMode.is("Gaussian")) {
            double min = 1000D / cpsLimiter.getMaxValue();
            double max = 1000D / cpsLimiter.getMinValue();
            double d = baseDelay * (1 + RandomUtils.random.nextGaussian() * 0.2);
            return (long) Math.max(min, Math.min(max, d));
        }
        return (long) baseDelay;
    }

    private boolean needClicking(LivingEntity target) {
        return mc.screen == null && !mc.player.isUsingItem()
            && DistanceUtils.getDistance(target) < clickDistance.getValue();
    }

    private LivingEntity findNewTarget() {
        if (mc.level == null) return null;
        List<LivingEntity> list = java.util.stream.StreamSupport
            .stream(mc.level.entitiesForRendering().spliterator(), false)
            .filter(e -> e instanceof LivingEntity)
            .map(e -> (LivingEntity) e)
            .filter(this::isValidTarget)
            .filter(e -> DistanceUtils.getDistance(e) < findDistance.getValue())
            .filter(this::matchesTargetType)
            .collect(Collectors.toList());

        list.sort(switch (sortType.getMode()) {
            case "Distance" -> Comparator.comparingDouble(DistanceUtils::getDistance);
            case "HurtTime" -> Comparator.comparingInt(e -> e.hurtTime);
            default -> Comparator.comparingDouble(RotUtils::getFovToEntity);
        });

        return list.isEmpty() ? null : list.get(0);
    }

    private boolean isValidTarget(LivingEntity e) {
        return e != mc.player && e.isAlive();
    }

    private boolean matchesTargetType(LivingEntity e) {
        if (e instanceof Player) return targets.get("Players");
        if (e instanceof Monster) return targets.get("Mobs");
        if (e instanceof Animal) return targets.get("Animals");
        if (e instanceof Villager) return targets.get("Villagers");
        return false;
    }
}
