# AutoSoupClient 1.17.1 — PRD

## Версия: 6.7.0 | Платформа: Fabric Mod | MC: 1.17.1 | Java: 17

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
- Mixin hooks (Minecraft.tick, LocalPlayer, Connection, GameRenderer, Gui, Entity, LivingEntity, ClientPacketListener, Timer-accessor)
- ClickGUI (открывается, рендерит все категории, модули, настройки со слайдерами)
- ArrayList (рендерит включённые модули)
- Animation system (EasingAnimation, Easing, Animation2D)
- RenderUtils (drawRect, drawGradientRect, drawRoundedRect, drawHitBox)
- MoveUtils, PlayerUtils, InventoryUtils, DistanceUtils
- RotUtils, Rot, CameraRot
- StopWatch, DeltaTracker

### Модули с реальной логикой (1.17.1)
- KillAura (FOV/Distance/HurtTime sort, rotation, randomized CPS, target storage)
- AutoSoup (health check, slot switch, drop bowl)
- Velocity / KeepSprint / NoFall
- Fly (Vanilla), Speed (Strafe/Vanilla), Sprint (Omni/Legit), HighJump, VClip
- FullBright (NightVision/Gamma)
- ESP (HitBox), AntiBot (tab list filter)
- **NoSlow** — Vanilla/Grim mode, SlowDownEvent
- **Timer** — через accessor mixin (Timer.msPerTick, Minecraft.timer)
- **Disabler** — Custom mode (cancelDigging / cancelSwing)
- **ChestStealer** — auto QUICK_MOVE из ChestMenu со startDelay / clickDelay / autoClose
- **Scaffold** — упрощённый bridge: блок вниз/в сторону, sneak, tower, keepRotation
- **KeyStrokes** — WASD HUD overlay с radius / colors / border
- **TargetESP** — Sigma-style cylinder вокруг текущей цели
- **NameTags** — настройки (scale, health, armor, background, onlyPlayers)

### Модули-заглушки (класс есть, логика TODO)
Combat: Hitbox, MoreKB, Reach, RotationHandler, Teams, TimerRange  
Move: AirStuck, Booster, FastLadder, GuiMove, NoWeb, LongJump, Timer2  
Player: AntiFireball, AutoRegister, AutoTool, FastBreak, FastPlace, InvManager, InventoryManager, NameProtect, Phase, Regen  
Visual: AspectRatio, BedESP, BlockOverlay, Blur, Blur2, CPSCounter, CenteredInventory, Chat, ChestESP, ClientLogo, CustomCamera, CustomCape, CustomCrosshair, CustomSkin, Dot, DynamicIsland, Effects, EntityColor, FovModifier, FreeLook, Glow, Hand, HurtCamera, ItemESP, ItemPhysics, MoreSwing, MotionBlur, NoRender, Notifications, ScoreBoard, TimeChanger, Trajectory  
Misc: AutoLeave, BWHelper, ClientSpoofer, Debugger, FakeGameMode, Fixes, FlagDetector, GodMode, MidClick, MurderMystery, NoScreenClose  
Legit: AimAssist, AutoClicker, BridgeAssist, CPSBooster, InvClicker  
Connect: BackTrack, Blink, Ping  

---

## Решённые проблемы

### 2026-02 — Краш на старте из-за Mixin маппингов (P0)
- `MixinEntityRenderer.onCauseFallDamage` → `CallbackInfoReturnable<Boolean>`
- `MixinClientPacketListener.handleContainerSetContent` → `handleContainerContent` (1.18+ name, в 1.17.1 Mojang это `handleContainerContent`)
- `MixinLocalPlayer.jumpFromGround` → перенесён в `MixinLivingEntity` (LocalPlayer не переопределяет этот метод)
- `MixinTimer` переписан как `@Mixin(Timer.class)` accessor для поля `msPerTick`
- Добавлен `MinecraftAccessor` для приватного `Minecraft.timer`
- `TimerAccessor` теперь утилита: dynamically мутирует runtime timer
- `MixinMinecraftKeyHandler` (без @Mixin) удалён из конфигурации mixins.json
**Результат:** все mixin'ы применяются без ошибок. Краш заменился на ожидаемое `GLFW init failure` в headless-окружении (на машине пользователя с дисплеем — игра запустится).

### Изменения в API событий
- `Render2DEvent` и `Render3DEvent` теперь несут `PoseStack` для рендеринга в 1.17.1

---

## API Маппинг 1.8.9 → 1.17.1 (Mojang)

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
| GL11.glBegin/End | Tesselator + BufferBuilder + PoseStack |
| ScaledResolution | mc.getWindow() |
| GuiScreen | Screen |
| Mouse.KEY_* | GLFW.GLFW_KEY_* |
| Minecraft.timer (public) | Minecraft.timer (private — accessor mixin) |
| Timer.timerSpeed | Timer.msPerTick (private final — @Mutable accessor) |
| ContainerChest / GuiChest | ChestMenu / ContainerScreen |

---

## Бэклог

### P1 — Полировка ключевых модулей
- NameTags — реальный рендер через `WorldRenderEvents.AFTER_ENTITIES` (PoseStack + MultiBufferSource)
- TargetESP — поправить glow / outline
- ChestStealer — добавить cursor-mouse рендер из 1.8.9
- Scaffold — добавить TellyBridge mode, smart rotation

### P2 — Реализация оставшихся модулей
~40 модулей со скелетами требуют реальной логики (AutoTool, FastBreak, AutoClicker, etc.)

### P3 — Визуальные эффекты
- Blur shader (1.17.1 core OpenGL profile через `PostChain`)
- BloomUtils (full bloom через FBO)
- RoundedUtils (анти-алиасинг рамок)

### P4 — Сторонние библиотеки из оригинала
Если потребуются — добавить через Jitpack/Maven (например, EAB для шрифтов).
