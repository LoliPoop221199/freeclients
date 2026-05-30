# AutoSoupClient 1.17.1 — Перенос с 1.8.9

## Статус: ЗАВЕРШЁН
Дата: 2026-05-30

---

## Что реализовано

### Архитектура
- **Платформа**: Fabric Mod API 1.17.1
- **Маппинги**: Mojang Official Mappings
- **Сборка**: Gradle 7.6.1 + Fabric Loom 0.11.34
- **Java**: 16+

### Основные изменения при портировании (1.8.9 → 1.17.1)
| 1.8.9 (MCP) | 1.17.1 (Mojang) |
|---|---|
| `mc.thePlayer` | `mc.player` |
| `mc.theWorld` | `mc.level` |
| `mc.playerController` | `mc.gameMode` |
| `mc.gameSettings` | `mc.options` |
| `mc.fontRendererObj` | `mc.font` |
| `EntityLivingBase` | `LivingEntity` |
| `EntityPlayer` | `Player` |
| `AxisAlignedBB` | `AABB` |
| `Vec3 (util)` | `Vec3 (world.phys)` |
| `EnumFacing` | `Direction` |
| `C02PacketUseEntity` | `ServerboundInteractPacket` |
| `C07PacketPlayerDigging` | `ServerboundPlayerActionPacket` |
| `sendQueue.addToSendQueue()` | `player.connection.send()` |
| `mc.theWorld.loadedEntityList` | `mc.level.entitiesForRendering()` |
| `mc.thePlayer.isDead` | `!mc.player.isAlive()` |

### Модули (199 Java файлов)
- **Combat**: AutoSoup, KillAura, AntiBot, ClickSettings, Hitbox, KeepSprint, MoreKB, Reach, RotationHandler, Teams, TimerRange, Velocity
- **Move**: NoFall, Fly, Speed, Sprint, Timer, Timer2, NoSlow, NoWeb, HighJump, LongJump, VClip, AirStuck, FastLadder, GuiMove, Booster
- **Visual**: ArrayList, ESP, FullBright, ClickGUI и 36+ других
- **Player**: 13 модулей
- **Misc**: 11 модулей
- **Legit**: 5 модулей
- **Connect**: BackTrack, Blink, Ping

### Система событий (Mixin-based)
- TickEvent, UpdateEvent — Mixin в `Minecraft.tick()`
- MotionEvent — Mixin в `LocalPlayer.tick()`
- PacketEvent — Mixin в `Connection.send()`
- Render2DEvent — Mixin в `Gui.render()`
- Render3DEvent — Mixin в `GameRenderer.renderLevel()`
- FallDistanceEvent — Mixin в `Entity.causeFallDamage()`

---

## Как открыть в IntelliJ IDEA

1. Распакуй `AutoSoupClient-1.17.1-project.zip`
2. Открой папку в IntelliJ: **File → Open → папка AutoSoupClient-1.17.1**
3. IntelliJ автоматически определит Gradle проект
4. Нажми **"Load Gradle Project"** (или Import)
5. Подожди пока скачаются зависимости (~300MB Minecraft + Fabric)
6. Запуск: **Gradle → Tasks → fabric → runClient**

## Установка JAR в Minecraft
1. Установи **Fabric Loader 0.14.21** для Minecraft 1.17.1
2. Скопируй `autosoup-client-1.17.1.jar` в папку `mods/`
3. Запусти Minecraft 1.17.1 с профилем Fabric

---

## Что НЕ было перенесено
- ImGUI (Windows-specific LWJGL2, несовместим с 1.17.1)
- DeepLearning (DJL/PyTorch) для AI-ротации
- ViaMCP (не нужен — сам клиент уже 1.17.1)
- SMTC (Windows Media Transport Controls)

---

## P0/P1/P2 Бэклог

### P0 (критичные)
- [ ] Timer модуль — требует AccessWidener для `Minecraft.timer`
- [ ] Полная реализация KillAura (проверка LOS, reach-check)
- [ ] AutoSoup — дополнительное тестирование

### P1 (важные)
- [ ] KeyStrokes — рендеринг клавиш
- [ ] NameTags — рендеринг имён
- [ ] TargetESP — рендеринг цели
- [ ] ScoreBoard — кастомный scoreboard

### P2 (улучшения)
- [ ] ChestStealer — автоматическое воровство
- [ ] Scaffold — автобрось блоки
- [ ] AutoRegister — авто регистрация
