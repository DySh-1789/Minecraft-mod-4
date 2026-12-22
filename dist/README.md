# Iron & Wyrm — Stage 3 Build (`0.3.0-alpha`)

Готовый собранный мод для **Minecraft 1.20.4 (Fabric)**.

- **Файл**: `dist/iron_and_wyrm-0.3.0-alpha.jar`
- **SHA-256**: `e2ddcb19b00e1c2ae2824c4af139ed09f21df36a1423b8166c8c7f341efb090a`
- **Сборка**: Java 17 Toolchain (class major version 61), Fabric Loom 1.6.12

## Обязательные зависимости (положить в папку `mods/`)

1. **Fabric Loader** `>=0.15.6` (тестировалось на `0.16.10`)
2. **Fabric API** `>=0.97.0+1.20.4` (рекомендуется `0.97.3+1.20.4`)
3. **GeckoLib** `>=4.4.4` для 1.20.4 Fabric
4. **TerraBlender** `>=3.3.0.12` для 1.20.4 Fabric

## Что нового в Этапе 3

- 6 новых биомов Overworld на TerraBlender: `elven_silverwood`, `orcish_badlands`, `dragon_peaks`, `frostwyrm_tundra`, `arcane_highlands`, `frontier_plains`
- Кастомные правила поверхности (`ModSurfaceRules`) и 13 новых блоков флоры/террейна
- 3 кастомные Java-фичи: вулканические шпили, шпили кристаллов маны, гнездовые кратеры драконов
- Генерация базовых жил всех руд по Overworld и богатых (`_rich`) жил в профильных биомах
