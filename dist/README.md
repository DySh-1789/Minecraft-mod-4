# Iron & Wyrm — Stage 4 Release (`0.4.0-alpha`)

Готовый ремапленный `.jar` для **Minecraft 1.20.4 (Fabric)** с полным набором контента Этапов 1–4 (включая исправления по аудиту `0.3.1-alpha`).

## Файл сборки
- **Файл**: `dist/iron_and_wyrm-0.4.0-alpha.jar`
- **Размер**: `748K`
- **SHA-256**: `0d9424cd6867e524e085d0596599e7b50a0da87ea92222dfab2d06e2bdaef4d7`
- **Коммит исходного кода (`main`)**: `f7eae2c`
- **Целевая версия Java**: Java 17 (`major version: 61`)

## Зависимости
- **Minecraft**: `1.20.4`
- **Fabric Loader**: `>=0.15.6` (протестировано на `0.16.10`)
- **Fabric API**: `>=0.97.0+1.20.4` (протестировано на `0.97.3+1.20.4`)
- **GeckoLib**: `>=4.4.4` (для 1.20.4 Fabric)
- **TerraBlender**: `>=3.3.0.12` (для 1.20.4 Fabric)

## Что добавлено в Этапе 4 (`0.4.0-alpha`)
- **Multi-Part архитектура драконов**: `DragonPartEntity` (`disableSaving()`, 6 хитбоксов: `head` `2.0x` / `2.5x` при дыхании, `neck` `1.15x`, `body` `0.6x` + броня чешуи, `leftWing`/`rightWing` `0.85x` со сбиванием на землю на 13с, `tail` `0.8x`).
- **3 дракона-босса**: `fire_dragon`, `ice_dragon`, `storm_dragon` (с ЭМИ-импульсом, временно отключающим автотурели и энергощит Аркан-Эксзо), `ServerBossBar`, гарантированный дроп чешуи и сердца.
- **6 существ бестиария**: `mountain_troll` (регенерация сбивается огнём/взрывами, валуны), `griffin`, `ogre_brute`, `arcane_golem` (рикошет пуль с AP < 35%), `wyvern` (ядовитый плевок), `dire_wolf` (стайный хищник).
- **Снаряды, спавны, ассеты и локализация**: `dragon_breath`, `troll_boulder`, `wyvern_venom`, естественный спавн во всех 6 биомах, 9 яиц призыва, GeckoLib 4.4.4 `.geo.json`/`.animation.json`/`.png`, тег `iron_and_wyrm:dragons`, обновлённый XP, `en_us`/`ru_ru`.
- **Проверки**: `./gradlew runDatagen --offline` (Java 17), `./gradlew build --offline`, **29/29 JUnit 5 тестов пройдено**.
