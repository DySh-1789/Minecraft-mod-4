# Iron & Wyrm — Stage 4.1 Audit Fix Release (`0.4.1-alpha`)

Готовый ремапленный `.jar` для **Minecraft 1.20.4 (Fabric)** с исправлениями по `iron_and_wyrm_0_4_0_alpha_code_audit.md`.

## Файл сборки
- **Файл**: `dist/iron_and_wyrm-0.4.1-alpha.jar`
- **Размер**: `760K`
- **SHA-256**: `1fe390943f68de692cb50b3f1790f3cea2ae3095adc1b9032bb17e166d491d3e`
- **Коммит исходного кода (`main`)**: `d627630`
- **Целевая версия Java**: Java 17 (`major version: 61`)

## Зависимости
- **Minecraft**: `1.20.4`
- **Fabric Loader**: `>=0.15.6` (протестировано на `0.16.10`)
- **Fabric API**: `>=0.97.0+1.20.4` (протестировано на `0.97.3+1.20.4`)
- **GeckoLib**: `>=4.4.4` (для 1.20.4 Fabric)
- **TerraBlender**: `>=3.3.0.12` (для 1.20.4 Fabric)

## Основные исправления (`0.4.1-alpha`)
- **Critical (C-1) & High (H-1)**: энергощит `ArcaneExoArmorItem` больше не блокирует внутренний/DoT-урон (голод, утопление, стена, магия, иссушение, заморозка, горение), сохраняя поглощение `iron_and_wyrm:ballistic`; добавлен `REENTRANT_REMAINDER` и защита от выжигания щита сквозь i-frames; нет пустой мутации NBT при тике.
- **High (H-2..H-12)**: безопасный `getEntry(BALLISTIC)` с фоллбэком; проверка тега `DRAGONS` и `BallisticReactive` на частях дракона; проброс `armorMultiplier` и `armorPenetration` для не-hitscan снарядов (`applyHitscanPartDamage` без двойной брони); ЭМИ сканирует только загруженные чанки (`AutoTurretBlockEntity.disableTurretsInRadius`); атрибутированный урон дыхания драконов; полное сохранение NBT драконов; отсутствие двойного урона ракетой; AoE-сплэш ракет/плазмы/динамита с поддержкой multi-part; анимации `"attack"` у голема, огра и тролля; валидация `fuel_cost >= 0` и `output.count > 0`; ключи смерти `death.attack.iron_and_wyrm.ballistic*`.
- **Medium (M-1..M-20) & Low**: rate-limit на C2S-пакетах, сброс очереди при смене оружия, фикс `lastShotTime` и swap-кулдауна, `AmmoType.getArmorPenBonus`, троттлинг рикошета голема и `sync()` турели, `KilledByPlayerLootCondition`, `null == null` guard, сброс i-frames только от `BALLISTIC`, `impact(directHit)`, импульс взлёта/клиренс/home leash драконов, фикс челюсти в `DragonGeoRenderer`, полупрозрачный рендер дыхания, освещённость и клиренс воздуха в `ModEntitySpawns`, кламп ингредиентов/скролла/заголовков в GUI, `ModKeybinds` drain, `tickDelta` в трассерах, пауза `FirearmClientState`, `roll = 0` в `BipedEntityModelMixin`, `buf.readString(64)` и дренаж хвоста пакетов.
- **Проверки**: `./gradlew build --offline` (Java 17), **32/32 JUnit 5 тестов пройдено**.
