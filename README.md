# Iron & Wyrm (Minecraft 1.20.4 Fabric)

**Iron & Wyrm** — масштабный мод для Minecraft 1.20.4 (Fabric), построенный вокруг контраста *ARK: Survival Evolved*, перенесённого в высокое фэнтези: **прогрессия от чёрного пороха и индустриального огнестрела к аркан-технологиям против драконов, мифических чудовищ и фэнтезийных фракций (Эльфы, Орки, Люди)**.

## Текущий статус: Этап 6.2 (`0.6.2-alpha` — исправлен цикл порядка фич `frontier_plains` / `ice_spikes`)

### Реализовано в Этапе 6 и 6.1 (Структуры и поселения)
- Кастомный тип структуры `TerracedJigsawStructure` (`iron_and_wyrm:terraced_jigsaw`): 9-точечная проверка перепада высот (`slope`) от центра чанка, ленивый `getColumnSample` для защиты от воды/лавы, `beard_box` / `beard_thin`, `exclusion_zone` в `structure_set`.
- `FactionNpcStructureProcessor` (`iron_and_wyrm:faction_npc_spawn`): спавн персистентных NPC, големов, виверн и драконов (`setHomePos`) из `DATA`-блоков (`iron_and_wyrm:spawn/<entity_id>`) с безопасным расчётом `LocalDifficulty` и без запечённых сущностей в `.nbt`.
- Программный генератор [tools/generate_structures.py](file:///home/antigravity/DySh-1789/Minecraft-mod-4/tools/generate_structures.py): `36` gzipped `.nbt` (`DataVersion: 3700`, 4-блоковые фундаменты, `entities: []`), `13` структур (3 деревни, 3 замка, 3 города с полными стенами, Обелиск Чертежей, 3 биомных Логова Драконов) и `6` таблиц лута с явным `minecraft:uniform`.
- Расширенный валидатор `StructureNbtValidationTest` (границы, палитра, клиренс под `DATA`-маркерами, поддержка фонарей, `jigsaw`-пулы, содержимое `loot_tables`, `exclusion_zone` и ссылки worldgen JSON).

### Реализовано в Этапе 1 (Ядро, Прогрессия, Ресурсы и Станции)
- Gradle Java 17 Toolchain (компиляция и `JavaExec`), Fabric API `0.97.3+1.20.4`, GeckoLib `4.4.4`, TerraBlender `3.3.0.12`.
- Сетевой слой 1.20.4 (`FabricPacket` + `PacketByteBuf`), персистентные Data Attachments (`copyOnDeath` + lifecycle S2C sync).
- 10 руд, материалы, драконьи трофеи, дерево Энграмм (`K`, 4 тира / 19 чертежей), 3 станции крафта с прокруткой рецептов.

### Реализовано в Этапе 2 (Огнестрел, Гибридная баллистика, Автотурель и Броня)
- 13 видов 3D-огнестрельного оружия на GeckoLib 4.4.4 (Тиры 1–4), 11 типов боеприпасов + метаемый динамит.
- Гибридная баллистика: серверный `HitscanBallistics` (с хуком `DamageTargetPart` для Multi-Part драконов) + чисто клиентские трассеры, физические `RocketEntity`, `PlasmaBoltEntity`, `DynamiteEntity`.
- Автотурель (GeckoLib 3D, склад 3×3, хук ЭМИ), Тактическая броня (Тир 3) и Аркан-Эксзо (Тир 4: энергощит + рывок `G`).
- 4 клиентских миксина (`GameRendererMixin`, `HeldItemRendererMixin`, `BipedEntityModelMixin`, `MinecraftClientMixin`).

### Реализовано в Этапе 3 и 3.1 (TerraBlender + исправления по аудиту)
- **6 новых биомов Overworld** (`ModOverworldRegion`, вес настраивается в `iron_and_wyrm.json`):
  1. `elven_silverwood` — Серебряный эльфийский лес (серебряные деревья, эльфийский мох, богатый мифрил)
  2. `orcish_badlands` — Орочьи пепельные пустоши (выжженная земля, вулканический пепел, обугленные деревья, сера и нефть)
  3. `dragon_peaks` — Драконьи пики (вулканические шпили, гнездовые кратеры, вольфрам и сера)
  4. `frostwyrm_tundra` — Фьорды морозных змеев (снежные плато, промёрзший сланец, селитра и вольфрам)
  5. `arcane_highlands` — Зачарованное нагорье (аркан-дёрн, кристальные шпили маны, мифрил)
  6. `frontier_plains` — Королевские равнины (пологий рельеф под будущие деревни, замки и города Людей)
- **13 новых блоков флоры и террейна**, 3 кастомные Java-фичи и исправления по `iron_and_wyrm_code_audit.md` (`0.3.1-alpha`).

### Реализовано в Этапе 4 и 4.1 (Фэнтезийный бестиарий и Multi-Part драконы)
- **Multi-Part архитектура драконов**: `DragonPartEntity` (`disableSaving()`, 6 хитбоксов: `head` `2.0x` / `2.5x` при дыхании, `neck` `1.15x`, `body` `0.6x` + броня чешуи, `leftWing`/`rightWing` `0.85x` со сбиванием на землю на 13с, `tail` `0.8x`).
- **3 дракона-босса** (`fire_dragon`, `ice_dragon`, `storm_dragon` с ЭМИ-импульсом), **6 существ** (`mountain_troll`, `griffin`, `ogre_brute`, `arcane_golem`, `wyvern`, `dire_wolf`) и полный пакет исправлений `0.4.1-alpha` по `iron_and_wyrm_0_4_0_alpha_code_audit.md`.

### Реализовано в Этапе 5 (Разумные расы и NPC-фракции)
- **10 классов NPC в 3 расах** (без приручения — живые фракции, патрули, торговля и межфракционные стычки):
  - **Эльфы**: `elf_citizen` (торговля мифрилом/кристаллами/патронами `.50`), `elf_archer`, `elf_mage` (`faction_bolt`).
  - **Люди**: `human_citizen`, `human_guard` (мушкетёр на `HitscanBallistics`), `human_gunsmith` (торговля деталями оружия и выдача контрактов охотника на `Shift+ПКМ`).
  - **Орки**: `orc_grunt` (щит блокирует `50%` урона пуль с AP `< 35%`), `orc_berserker` (ярость при HP `< 50%`), `orc_shaman`, `orc_warlord` (босс с `ServerBossBar` и боевым кличем).
- **Экономика, дипломатия и контракты**: `FactionDiplomacy` (скидки `20%/35%` за `ALLY`/`HERO`, запрет торговли при `HOSTILE`), `HunterContractData` (`copyOnDeath()`), автотурели атакуют орков и щадят союзных Людей/Эльфов, сдвиги репутации при убийстве NPC и драконов.

## Требования для запуска в Minecraft 1.20.4

- **Minecraft**: `1.20.4` (Java 17)
- **Fabric Loader**: `>=0.15.6`
- **Fabric API**: `>=0.97.0+1.20.4`
- **GeckoLib**: `>=4.4.4` (для 1.20.4 Fabric)
- **TerraBlender**: `>=3.3.0.12` (для 1.20.4 Fabric)

## Сборка из исходников

```bash
./gradlew runDatagen
./gradlew build
```

Собранный `.jar` появляется в `build/libs/iron_and_wyrm-0.5.1-alpha.jar`.