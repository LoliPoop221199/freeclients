# AutoSoupClient 1.17.1 — PRD

## Версия: 6.7.0 | Дата: 2026-05-30
## Платформа: Fabric Mod | MC: 1.17.1 | Java: 16

---

## Что реализовано

### Инфраструктура (полностью)
- Fabric mod entry point (AutoSoupMod)
- Client.java init/shutdown 
- Event system (Events, EventListener, все классы событий)
- Module system (Module, Modules, ModuleInfo, Category)
- Settings system (CheckBox, FloatSetting, DoubleSlider, IntegerSetting, Mode, MultiMode, ColorSetting, StringSetting, KeyBind)
- Config system (Config, Configs — JSON save/load)
- KeyBinds (Right Shift → ClickGUI)
- Commands (.toggle, .bind, .binds, .help)
- Mixin hooks (Minecraft.tick, LocalPlayer, Connection, GameRenderer, Gui, Entity)
- ClickGUI (открывается, рендерит все категории, модули, настройки со слайдерами)
- ArrayList (рендерит включённые модули)
- Animation system (EasingAnimation, Easing, Animation2D)
- RenderUtils (drawRect, drawGradientRect, drawRoundedRect, drawHitBox)
- MoveUtils, PlayerUtils, InventoryUtils, DistanceUtils
- RotUtils, Rot, CameraRot
- StopWatch, DeltaTracker

### Модули с полной логикой
- KillAura (FOV sorting, rotation, CPS)
- AutoSoup (health check, slot switch, drop bowl)
- Velocity (cancel knockback packets)
- KeepSprint (cancel sprint reset)
- NoFall (cancel fall damage)
- Fly (Vanilla mode)
- Speed (Strafe/Vanilla)
- Sprint (Omni/Legit)
- HighJump, VClip
- FullBright (NightVision/Gamma)
- ESP (HitBox)
- AntiBot (tab list filter)

### Модули-заглушки (есть класс, нет полной логики)
Combat: Hitbox, MoreKB, Reach, RotationHandler, Teams, TimerRange
Move: AirStuck, Booster, FastLadder, GuiMove, NoSlow, NoWeb, LongJump, Timer, Timer2
Player: AntiFireball, AutoRegister, AutoTool, ChestStealer, Disabler, FastBreak, FastPlace, InvManager, InventoryManager, NameProtect, Phase, Regen, Scaffold
Visual: AspectRatio, BedESP, BlockOverlay, Blur, Blur2, CPSCounter, CenteredInventory, Chat, ChestESP, ClientLogo, CustomCamera, CustomCape, CustomCrosshair, CustomSkin, Dot, DynamicIsland, Effects, EntityColor, FovModifier, FreeLook, Glow, Hand, HurtCamera, ItemESP, ItemPhysics, KeyStrokes, MoreSwing, MotionBlur, NameTags, NoRender, Notifications, ScoreBoard, TargetESP, TimeChanger, Trajectory
Misc: AutoLeave, BWHelper, ClientSpoofer, Debugger, FakeGameMode, Fixes, FlagDetector, GodMode, MidClick, MurderMystery, NoScreenClose
Legit: AimAssist, AutoClicker, BridgeAssist, CPSBooster, InvClicker
Connect: BackTrack, Blink, Ping

---

## API Маппинг 1.8.9 → 1.17.1

| 1.8.9 | 1.17.1 |
|---|---|
| mc.thePlayer | mc.player |
| mc.theWorld | mc.level |
| mc.playerController | mc.gameMode |
| mc.gameSettings | mc.options |
| mc.fontRendererObj | mc.font |
| EntityLivingBase | LivingEntity |
| EntityPlayer | Player |
| AxisAlignedBB | AABB |
| EnumFacing | Direction |
| C02PacketUseEntity | ServerboundInteractPacket |
| C07PacketPlayerDigging | ServerboundPlayerActionPacket |
| sendQueue.addToSendQueue() | player.connection.send() |
| loadedEntityList | entitiesForRendering() (Iterable) |
| GL11.glBegin/End | Tesselator + BufferBuilder |
| ScaledResolution | mc.getWindow() |
| GuiScreen | Screen |
| Mouse.KEY_* | GLFW.GLFW_KEY_* |

---

## P0 Бэклог (приоритет)
- Timer/Timer2 — AccessWidener для Minecraft.timer
- NoSlow — полная реализация (Grim, Polar modes)
- Disabler — packet manipulation
- Scaffold — полный скаффолд
- BackTrack, Blink — packet buffering

## P1 Бэклог
- NameTags, KeyStrokes, TargetESP — полный рендеринг
- ChestStealer, AutoTool — inventory automation
- AimAssist, AutoClicker — легитимный ввод

## P2 Бэклог
- Blur/Rounded шейдеры (переработка под OpenGL core profile)
- Кастомные шрифты (MSDF → TTF в LWJGL3)
- Alt Manager (Microsoft OAuth)
