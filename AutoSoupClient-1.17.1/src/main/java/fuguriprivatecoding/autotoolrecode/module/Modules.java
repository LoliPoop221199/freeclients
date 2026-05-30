package fuguriprivatecoding.autotoolrecode.module;

import fuguriprivatecoding.autotoolrecode.module.impl.client.ClientSettings;
import fuguriprivatecoding.autotoolrecode.module.impl.combat.*;
import fuguriprivatecoding.autotoolrecode.module.impl.connect.*;
import fuguriprivatecoding.autotoolrecode.module.impl.legit.*;
import fuguriprivatecoding.autotoolrecode.module.impl.misc.*;
import fuguriprivatecoding.autotoolrecode.module.impl.move.*;
import fuguriprivatecoding.autotoolrecode.module.impl.player.*;
import fuguriprivatecoding.autotoolrecode.module.impl.visual.*;
import lombok.Getter;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

@UtilityClass
public class Modules {

    @Getter public CopyOnWriteArrayList<Module> modules;

    public void init() {
        modules = new CopyOnWriteArrayList<>();
        register(
            // Combat
            new AutoSoup(), new KillAura(), new AntiBot(), new ClickSettings(),
            new Hitbox(), new KeepSprint(), new MoreKB(), new Reach(),
            new RotationHandler(), new Teams(), new TimerRange(), new Velocity(),
            // Connect
            new BackTrack(), new Blink(), new Ping(),
            // Legit
            new AimAssist(), new AutoClicker(), new BridgeAssist(),
            new CPSBooster(), new InvClicker(),
            // Misc
            new AutoLeave(), new BWHelper(), new ClientSpoofer(), new Debugger(),
            new FakeGameMode(), new Fixes(), new FlagDetector(), new GodMode(),
            new MidClick(), new MurderMystery(), new NoScreenClose(),
            // Move
            new AirStuck(), new FastLadder(), new Fly(), new GuiMove(),
            new HighJump(), new LongJump(), new NoFall(), new NoSlow(),
            new NoWeb(), new Speed(), new Sprint(), new Timer(),
            new Timer2(), new VClip(), new Booster(),
            // Player
            new AntiFireball(), new AutoRegister(), new AutoTool(),
            new ChestStealer(), new Disabler(), new FastBreak(), new FastPlace(),
            new InvManager(), new InventoryManager(), new NameProtect(),
            new Phase(), new Regen(), new Scaffold(),
            // Visual
            new ArrayList(), new AspectRatio(), new BedESP(), new BlockOverlay(),
            new Blur(), new Blur2(), new CPSCounter(), new CenteredInventory(),
            new Chat(), new ChestESP(), new ClickGui(), new ClientLogo(),
            new CustomCamera(), new CustomCape(), new CustomCrosshair(),
            new CustomSkin(), new Dot(), new DynamicIsland(), new ESP(),
            new Effects(), new EntityColor(), new FovModifier(), new FreeLook(),
            new FullBright(), new Glow(), new Hand(), new HurtCamera(),
            new ItemESP(), new ItemPhysics(), new KeyStrokes(), new MoreSwing(),
            new MotionBlur(), new NameTags(), new NoRender(), new Notifications(),
            new ScoreBoard(), new TargetESP(), new TimeChanger(), new Trajectory(),
            // Client
            new ClientSettings()
        );
    }

    private void register(Module... modulesToRegister) {
        modules.addAll(java.util.Arrays.asList(modulesToRegister));
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream()
            .filter(m -> m.getCategory() == category)
            .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> moduleClass) {
        return (T) modules.stream()
            .filter(m -> m.getClass() == moduleClass)
            .findFirst().orElse(null);
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(String name) {
        return (T) modules.stream()
            .filter(m -> m.getName().equalsIgnoreCase(name))
            .findFirst().orElse(null);
    }

    public List<Module> getEnabledModules() {
        return modules.stream()
            .filter(m -> !m.isHide() && m.isToggled())
            .collect(Collectors.toList());
    }
}
