# Molniya Visuals

Клиентский визуальный мод для Fabric (Minecraft 1.21.4). Тема по умолчанию — Snowy Blue.

## Сборка

Нужны JDK 21 и доступ в интернет.

```
./gradlew build                          # jar в build/libs/ (Windows: .\gradlew build)
./gradlew runClient                      # запуск тестового клиента
```

Версии Minecraft/Yarn/Loader/Fabric API лежат в `gradle.properties`
(актуальные: https://fabricmc.net/develop).

## Использование

- **Right Shift** — главное меню (Modules / HUD Editor / Themes / Configs)
- **C** (удержание) — Zoom
- Конфиги: `config/molniya-visuals/` (`modules.json`, `themes/`, `profiles/`)

## Реализовано

Target HUD, Armor HUD, Damage Numbers, Hit Particles, Zoom, Chat Filter, Ping by Nick,
HUD-редактор с сеткой, темы (Snowy Blue, Midnight, Cherry, Monochrome), профили.
Остальные модули из ТЗ (Cooldowns, Trajectory, Radar, Crosshair и др.) — следующий этап.
