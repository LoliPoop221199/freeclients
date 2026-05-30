# AutoSoupClient 1.17.1 — Руководство

## Запуск в IntelliJ IDEA

### Шаг 1: Открыть проект
- Распакуй ZIP архив
- **File → Open** → выбери папку `AutoSoupClient-1.17.1`
- Нажми **"Load Gradle Project"**

### Шаг 2: Подождать загрузку
Gradle автоматически скачает:
- Minecraft 1.17.1 (decompiled)
- Fabric Loader 0.14.21
- Fabric API 0.46.1
- Lombok 1.18.34

### Шаг 3: Запустить
- Gradle → Tasks → **fabric → runClient**

---

## Установка JAR

1. Скачай и установи [Fabric Installer](https://fabricmc.net/use/) для MC 1.17.1
2. Скопируй `autosoup-client-1.17.1.jar` → папка `mods/`
3. Запусти Minecraft 1.17.1 с профилем Fabric

---

## Управление в игре

| Клавиша | Действие |
|---------|---------|
| **Right Shift** | Открыть ClickGUI |
| **Левый клик** на модуле | Включить/выключить |
| **Правый клик** на модуле | Открыть настройки |

## Команды (в чате)

| Команда | Описание |
|---------|---------|
| `.toggle <модуль>` | Включить/выключить модуль |
| `.bind <модуль> <клавиша>` | Привязать клавишу |
| `.binds` | Список привязок |
| `.help` | Помощь |

---

## Структура проекта

```
AutoSoupClient-1.17.1/
├── build.gradle             # Gradle сборка с Fabric Loom
├── gradle.properties        # Версии: MC 1.17.1, Fabric 0.46.1
├── src/main/java/.../
│   ├── AutoSoupMod.java     # Точка входа Fabric мода
│   ├── Client.java          # Инициализация клиента
│   ├── event/               # Система событий
│   ├── module/              # Модули (70+ штук)
│   ├── setting/             # Настройки
│   ├── mixin/               # Mixin инъекции в MC
│   ├── gui/clickgui/        # ClickGUI
│   └── utils/               # Утилиты
└── src/main/resources/
    ├── fabric.mod.json
    └── autosoup.mixins.json
```
