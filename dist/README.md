# Iron & Wyrm — Stage 5 Release (`0.5.0-alpha`)

Готовый ремапленный `.jar` для **Minecraft 1.20.4 (Fabric)** с контентом Этапов 1–5 (включая исправления `0.3.1-alpha` и `0.4.1-alpha`).

## Файл сборки
- **Файл**: `dist/iron_and_wyrm-0.5.0-alpha.jar`
- **Размер**: `854K`
- **SHA-256**: `4a0a2a9a9b340d172d21a91967047ad17e04e0e43c64eb4d75e58039d8a5f220`
- **Коммит исходного кода (`main`)**: `6ae6979`
- **Целевая версия Java**: Java 17 (`major version: 61`)

## Зависимости
- **Minecraft**: `1.20.4`
- **Fabric Loader**: `>=0.15.6` (протестировано на `0.16.10`)
- **Fabric API**: `>=0.97.0+1.20.4` (протестировано на `0.97.3+1.20.4`)
- **GeckoLib**: `>=4.4.4` (для 1.20.4 Fabric)
- **TerraBlender**: `>=3.3.0.12` (для 1.20.4 Fabric)

## Что добавлено в Этапе 5 (`0.5.0-alpha`)
- **10 классов разумных NPC в 3 расах** (автономные фракции, без приручения, `homePos`, межфракционные стычки, групповая защита и патрули в профильных биомах):
  - **Эльфы**: `elf_citizen` (торговля мифрилом/кристаллами/патронами `.50`), `elf_archer`, `elf_mage` (`faction_bolt`).
  - **Люди**: `human_citizen`, `human_guard` (мушкетёр на `HitscanBallistics`), `human_gunsmith` (торговля деталями оружия и выдача контрактов охотника на `Shift+ПКМ`).
  - **Орки**: `orc_grunt` (щит блокирует `50%` пуль с AP `< 35%`), `orc_berserker` (ярость ниже 50% HP), `orc_shaman`, `orc_warlord` (босс с `ServerBossBar` и боевым кличем).
- **Экономика, дипломатия и контракты**: `FactionDiplomacy` (скидки `20%/35%` за `ALLY`/`HERO`, отказ от торговли при `HOSTILE`), `HunterContractData` (`copyOnDeath()`), автотурели атакуют орков и щадят союзных Людей/Эльфов, сдвиги репутации при убийстве NPC и драконов.
- **Ассеты и тесты**: `npc_humanoid.geo.json`/`.animation.json`, 10 текстур, 10 яиц призыва (`template_spawn_egg`), `FactionBoltRenderer`, `en_us`/`ru_ru`, **36/36 JUnit 5 тестов пройдено**.
