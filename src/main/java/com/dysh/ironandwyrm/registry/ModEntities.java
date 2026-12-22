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

    private ModEntities() {
    }

    public static void register() {
        registerAttributes();
        IronAndWyrmMod.LOGGER.debug("Registered entities (projectiles, dragons, bestiary) for {}", IronAndWyrmMod.MOD_ID);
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
    }
}
