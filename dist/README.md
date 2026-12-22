# Iron & Wyrm — Stage 3.1 Audit Fix Build (`0.3.1-alpha`)

Готовый собранный мод для **Minecraft 1.20.4 (Fabric)** с исправлениями по `iron_and_wyrm_code_audit.md`.

- **Файл**: `dist/iron_and_wyrm-0.3.1-alpha.jar`
- **SHA-256**: `b9413527bf3f0c431179302d5a3bcc16ba160d4f6c21918122d943d63da5e177`
- **Сборка**: Java 17 Toolchain (class major version 61), Fabric Loom 1.6.12

## Исправлено в `0.3.1-alpha`

- Устранены софтлоки `fabricator <-> polymer` и `arcane_replicator <-> mana_cell`; добавлен временный дроп сердец драконов с Эндер-дракона и Визера.
- Исправлен краш `Feature order cycle found` (выделена отдельная жила `saltpeter_ore_rich`).
- Исправлен NPE при стрельбе автотурели (`ShapeContext.absent()`), добавлена проверка прямой видимости (LOS) и раздельные статы патронов `9mm` / `5.56mm` / `.50 Mythril`.
- В `EngramTreeScreen` возвращён вызов `super.render(...)` и добавлена прокрутка списка для всех 7 энграмм Тира 3.
- Подключено реальное поглощение урона энергощитом `ArcaneExoArmorItem` (`ServerLivingEntityEvents.ALLOW_DAMAGE`).
- Вынесены клиентские пакеты в `ModClientPackets` и рендерер оружия из `AbstractFirearmItem` (безопасность выделенного сервера).
- Добавлен `DamageType` `iron_and_wyrm:ballistic` (`#minecraft:bypasses_armor`), тег `iron_and_wyrm:dragons`, исправлен порядок слотов брони в `ModArmorMaterials`, NBT-сериализация снарядов, круговой конус разброса, поддержка `MainArm.LEFT`, `tickDelta`-интерполяция, `ModConfig` (идемпотентная загрузка + защита от битого JSON), 20 recipe-advancements и 3 ключа локализации сущностей.
