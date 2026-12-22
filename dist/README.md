# Iron & Wyrm — Stage 5.1 Release Artifact (`0.5.1-alpha`)

Собранный ремапленный `.jar` для исправлений по аудиту `iron_and_wyrm_0_5_0_alpha_code_audit.md` (Этап 5.1).

## Артефакт
- **Файл**: `iron_and_wyrm-0.5.1-alpha.jar`
- **Размер**: `880679` байт (`860.0 KiB`)
- **SHA-256**: `16da6959d768cc7e400ca67b7b60fe6be8f4eb0ec6fa0cf62a982843f2e391d6`
- **Байткод**: Java 17 (`major version: 61`)
- **Исходный коммит (`main`)**: `c084a03` (`c084a030c48d03b3982f0016ed7dbedbc51e25c2`)
- **Тесты**: `37/37` JUnit 5 пройдено (`0` ошибок)

## Требуемые зависимости (Minecraft `1.20.4` Fabric)
- **Java**: `17+`
- **Fabric Loader**: `>= 0.16.10`
- **Fabric API**: `0.97.3+1.20.4`
- **GeckoLib**: `4.4.4`
- **TerraBlender**: `3.3.0.12`

## Что исправлено в `0.5.1-alpha`
- **H-1**: Сохранение `Offers` / `LastRestockTick` у торговцев, скидки через `setSpecialPrice` без сброса `maxUses`.
- **H-2 / M-7**: Поддержка `DamageTargetPart` и сохранение `BoltFaction` + валидация NBT в `FactionBoltEntity`.
- **H-3**: Блокировка friendly-fire по не-враждебным NPC в `HitscanBallistics` и `ElfArcherEntity`.
- **H-4**: Орки переведены в `SpawnGroup.MONSTER` с проверками сложности, света, неба и свободного пространства.
- **H-5**: Вызов `addParticle` в `ClientTracerManager` через `client.execute(...)` + пауза при `client.isPaused()`.
- **M-1..M-11 & LOW**: Валидация пакетов и rate-limit всех 6 C2S пакетов, `dragonBonus` на ракетах/плазме, исправление `DynamiteEntity`, кеш иконок в `CraftingStationScreen`, двойная броня/взлёт драконов, правки `BallisticsMath`, `StationRecipe`, `ArcaneExoArmorItem`, `OrcWarlordEntity`, `HumanGunsmithEntity`, `EngramTreeScreen`, масштабов орков и `%4$s` для репутации эльфов в контрактах.
