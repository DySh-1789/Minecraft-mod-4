package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.entity.creature.ArcaneGolemEntity;
import com.dysh.ironandwyrm.entity.creature.DireWolfEntity;
import com.dysh.ironandwyrm.entity.creature.GriffinEntity;
import com.dysh.ironandwyrm.entity.creature.MountainTrollEntity;
import com.dysh.ironandwyrm.entity.creature.OgreBruteEntity;
import com.dysh.ironandwyrm.entity.creature.WyvernEntity;
import com.dysh.ironandwyrm.entity.creature.dragon.DragonPartEntity;
import com.dysh.ironandwyrm.entity.creature.dragon.FireDragonEntity;
import com.dysh.ironandwyrm.entity.creature.dragon.IceDragonEntity;
import com.dysh.ironandwyrm.entity.creature.dragon.StormDragonEntity;
import com.dysh.ironandwyrm.entity.projectile.DragonBreathEntity;
import com.dysh.ironandwyrm.entity.projectile.DynamiteEntity;
import com.dysh.ironandwyrm.entity.projectile.PlasmaBoltEntity;
import com.dysh.ironandwyrm.entity.projectile.RocketEntity;
import com.dysh.ironandwyrm.entity.projectile.TrollBoulderEntity;
import com.dysh.ironandwyrm.entity.projectile.WyvernVenomEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {
    // === STAGE 2: PROJECTILES ===
    public static final EntityType<RocketEntity> ROCKET = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "rocket"),
        FabricEntityTypeBuilder.<RocketEntity>create(SpawnGroup.MISC, RocketEntity::new)
            .dimensions(EntityDimensions.fixed(0.35f, 0.35f))
            .trackRangeBlocks(96)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<PlasmaBoltEntity> PLASMA_BOLT = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "plasma_bolt"),
        FabricEntityTypeBuilder.<PlasmaBoltEntity>create(SpawnGroup.MISC, PlasmaBoltEntity::new)
            .dimensions(EntityDimensions.fixed(0.45f, 0.45f))
            .trackRangeBlocks(96)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<DynamiteEntity> DYNAMITE = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "dynamite"),
        FabricEntityTypeBuilder.<DynamiteEntity>create(SpawnGroup.MISC, DynamiteEntity::new)
            .dimensions(EntityDimensions.fixed(0.25f, 0.25f))
            .trackRangeBlocks(64)
            .trackedUpdateRate(3)
            .build()
    );

    // === STAGE 4: CREATURE PROJECTILES & MULTI-PART HITBOX ===
    public static final EntityType<DragonPartEntity> DRAGON_PART = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "dragon_part"),
        FabricEntityTypeBuilder.<DragonPartEntity>create(SpawnGroup.MISC, DragonPartEntity::new)
            .dimensions(EntityDimensions.fixed(2.0f, 2.0f))
            .disableSaving()
            .fireImmune()
            .trackRangeBlocks(128)
            .trackedUpdateRate(1)
            .build()
    );

    public static final EntityType<DragonBreathEntity> DRAGON_BREATH = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "dragon_breath"),
        FabricEntityTypeBuilder.<DragonBreathEntity>create(SpawnGroup.MISC, DragonBreathEntity::new)
            .dimensions(EntityDimensions.fixed(0.65f, 0.65f))
            .trackRangeBlocks(96)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<TrollBoulderEntity> TROLL_BOULDER = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "troll_boulder"),
        FabricEntityTypeBuilder.<TrollBoulderEntity>create(SpawnGroup.MISC, TrollBoulderEntity::new)
            .dimensions(EntityDimensions.fixed(0.7f, 0.7f))
            .trackRangeBlocks(64)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<WyvernVenomEntity> WYVERN_VENOM = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "wyvern_venom"),
        FabricEntityTypeBuilder.<WyvernVenomEntity>create(SpawnGroup.MISC, WyvernVenomEntity::new)
            .dimensions(EntityDimensions.fixed(0.4f, 0.4f))
            .trackRangeBlocks(64)
            .trackedUpdateRate(2)
            .build()
    );

    // === STAGE 4: MULTI-PART DRAGONS ===
    public static final EntityType<FireDragonEntity> FIRE_DRAGON = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "fire_dragon"),
        FabricEntityTypeBuilder.<FireDragonEntity>create(SpawnGroup.MONSTER, FireDragonEntity::new)
            .dimensions(EntityDimensions.fixed(3.4f, 2.8f))
            .fireImmune()
            .trackRangeBlocks(128)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<IceDragonEntity> ICE_DRAGON = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "ice_dragon"),
        FabricEntityTypeBuilder.<IceDragonEntity>create(SpawnGroup.MONSTER, IceDragonEntity::new)
            .dimensions(EntityDimensions.fixed(3.4f, 2.8f))
            .trackRangeBlocks(128)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<StormDragonEntity> STORM_DRAGON = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "storm_dragon"),
        FabricEntityTypeBuilder.<StormDragonEntity>create(SpawnGroup.MONSTER, StormDragonEntity::new)
            .dimensions(EntityDimensions.fixed(3.4f, 2.8f))
            .trackRangeBlocks(128)
            .trackedUpdateRate(2)
            .build()
    );

    // === STAGE 4: FANTASY BESTIARY ===
    public static final EntityType<MountainTrollEntity> MOUNTAIN_TROLL = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "mountain_troll"),
        FabricEntityTypeBuilder.<MountainTrollEntity>create(SpawnGroup.MONSTER, MountainTrollEntity::new)
            .dimensions(EntityDimensions.fixed(1.6f, 2.8f))
            .trackRangeBlocks(64)
            .build()
    );

    public static final EntityType<GriffinEntity> GRIFFIN = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "griffin"),
        FabricEntityTypeBuilder.<GriffinEntity>create(SpawnGroup.MONSTER, GriffinEntity::new)
            .dimensions(EntityDimensions.fixed(1.5f, 1.5f))
            .trackRangeBlocks(80)
            .build()
    );

    public static final EntityType<OgreBruteEntity> OGRE_BRUTE = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "ogre_brute"),
        FabricEntityTypeBuilder.<OgreBruteEntity>create(SpawnGroup.MONSTER, OgreBruteEntity::new)
            .dimensions(EntityDimensions.fixed(1.45f, 2.5f))
            .trackRangeBlocks(64)
            .build()
    );

    public static final EntityType<ArcaneGolemEntity> ARCANE_GOLEM = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "arcane_golem"),
        FabricEntityTypeBuilder.<ArcaneGolemEntity>create(SpawnGroup.MONSTER, ArcaneGolemEntity::new)
            .dimensions(EntityDimensions.fixed(1.5f, 2.9f))
            .fireImmune()
            .trackRangeBlocks(64)
            .build()
    );

    public static final EntityType<WyvernEntity> WYVERN = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "wyvern"),
        FabricEntityTypeBuilder.<WyvernEntity>create(SpawnGroup.MONSTER, WyvernEntity::new)
            .dimensions(EntityDimensions.fixed(1.8f, 1.6f))
            .trackRangeBlocks(80)
            .build()
    );

    public static final EntityType<DireWolfEntity> DIRE_WOLF = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "dire_wolf"),
        FabricEntityTypeBuilder.<DireWolfEntity>create(SpawnGroup.MONSTER, DireWolfEntity::new)
            .dimensions(EntityDimensions.fixed(0.95f, 1.05f))
            .trackRangeBlocks(48)
            .build()
    );

    // === STAGE 5: FACTION PROJECTILE & 10 NPC CLASSES ===
    public static final EntityType<com.dysh.ironandwyrm.entity.projectile.FactionBoltEntity> FACTION_BOLT = Registry.register(
        Registries.ENTITY_TYPE,
        new Identifier(IronAndWyrmMod.MOD_ID, "faction_bolt"),
        FabricEntityTypeBuilder.<com.dysh.ironandwyrm.entity.projectile.FactionBoltEntity>create(SpawnGroup.MISC, com.dysh.ironandwyrm.entity.projectile.FactionBoltEntity::new)
            .dimensions(EntityDimensions.fixed(0.4f, 0.4f))
            .trackRangeBlocks(64)
            .trackedUpdateRate(2)
            .build()
    );

    public static final EntityType<com.dysh.ironandwyrm.entity.npc.ElfCitizenEntity> ELF_CITIZEN = registerNpc("elf_citizen", com.dysh.ironandwyrm.entity.npc.ElfCitizenEntity::new, SpawnGroup.CREATURE, 0.6f, 1.95f);
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.ElfArcherEntity> ELF_ARCHER = registerNpc("elf_archer", com.dysh.ironandwyrm.entity.npc.ElfArcherEntity::new, SpawnGroup.CREATURE, 0.6f, 1.95f);
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.ElfMageEntity> ELF_MAGE = registerNpc("elf_mage", com.dysh.ironandwyrm.entity.npc.ElfMageEntity::new, SpawnGroup.CREATURE, 0.6f, 1.95f);

    public static final EntityType<com.dysh.ironandwyrm.entity.npc.HumanCitizenEntity> HUMAN_CITIZEN = registerNpc("human_citizen", com.dysh.ironandwyrm.entity.npc.HumanCitizenEntity::new, SpawnGroup.CREATURE, 0.6f, 1.95f);
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.HumanGuardEntity> HUMAN_GUARD = registerNpc("human_guard", com.dysh.ironandwyrm.entity.npc.HumanGuardEntity::new, SpawnGroup.CREATURE, 0.6f, 1.95f);
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.HumanGunsmithEntity> HUMAN_GUNSMITH = registerNpc("human_gunsmith", com.dysh.ironandwyrm.entity.npc.HumanGunsmithEntity::new, SpawnGroup.CREATURE, 0.6f, 1.95f);

    // Hostile Orc patrols belong in SpawnGroup.MONSTER so they respect Peaceful & passive mob cap (H-4)
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.OrcGruntEntity> ORC_GRUNT = registerNpc("orc_grunt", com.dysh.ironandwyrm.entity.npc.OrcGruntEntity::new, SpawnGroup.MONSTER, 0.8f, 2.05f);
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.OrcBerserkerEntity> ORC_BERSERKER = registerNpc("orc_berserker", com.dysh.ironandwyrm.entity.npc.OrcBerserkerEntity::new, SpawnGroup.MONSTER, 0.8f, 2.05f);
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.OrcShamanEntity> ORC_SHAMAN = registerNpc("orc_shaman", com.dysh.ironandwyrm.entity.npc.OrcShamanEntity::new, SpawnGroup.MONSTER, 0.75f, 2.0f);
    public static final EntityType<com.dysh.ironandwyrm.entity.npc.OrcWarlordEntity> ORC_WARLORD = registerNpc("orc_warlord", com.dysh.ironandwyrm.entity.npc.OrcWarlordEntity::new, SpawnGroup.MONSTER, 1.05f, 2.45f);

    private static <T extends com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity> EntityType<T> registerNpc(
        String id, EntityType.EntityFactory<T> factory, SpawnGroup group, float w, float h
    ) {
        return Registry.register(
            Registries.ENTITY_TYPE,
            new Identifier(IronAndWyrmMod.MOD_ID, id),
            FabricEntityTypeBuilder.create(group, factory)
                .dimensions(EntityDimensions.fixed(w, h))
                .trackRangeBlocks(64)
                .build()
        );
    }

    private ModEntities() {
    }

    public static void register() {
        registerAttributes();
        IronAndWyrmMod.LOGGER.debug("Registered entities (projectiles, dragons, bestiary, NPC factions) for {}", IronAndWyrmMod.MOD_ID);
    }

    private static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(FIRE_DRAGON, FireDragonEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ICE_DRAGON, IceDragonEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(STORM_DRAGON, StormDragonEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(MOUNTAIN_TROLL, MountainTrollEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(GRIFFIN, GriffinEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(OGRE_BRUTE, OgreBruteEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ARCANE_GOLEM, ArcaneGolemEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(WYVERN, WyvernEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DIRE_WOLF, DireWolfEntity.createAttributes());

        FabricDefaultAttributeRegistry.register(ELF_CITIZEN, com.dysh.ironandwyrm.entity.npc.ElfCitizenEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ELF_ARCHER, com.dysh.ironandwyrm.entity.npc.ElfArcherEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ELF_MAGE, com.dysh.ironandwyrm.entity.npc.ElfMageEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HUMAN_CITIZEN, com.dysh.ironandwyrm.entity.npc.HumanCitizenEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HUMAN_GUARD, com.dysh.ironandwyrm.entity.npc.HumanGuardEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HUMAN_GUNSMITH, com.dysh.ironandwyrm.entity.npc.HumanGunsmithEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ORC_GRUNT, com.dysh.ironandwyrm.entity.npc.OrcGruntEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ORC_BERSERKER, com.dysh.ironandwyrm.entity.npc.OrcBerserkerEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ORC_SHAMAN, com.dysh.ironandwyrm.entity.npc.OrcShamanEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ORC_WARLORD, com.dysh.ironandwyrm.entity.npc.OrcWarlordEntity.createAttributes());
    }
}
