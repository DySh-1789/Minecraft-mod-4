package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import net.minecraft.world.ServerWorldAccess;

/**
 * Registers natural biome spawns and surface/light/clearance predicates (fixes M-17).
 */
public final class ModEntitySpawns {
    private ModEntitySpawns() {
    }

    private static boolean hasVerticalAirClearance(ServerWorldAccess world, BlockPos pos, int height) {
        for (int i = 1; i <= height; i++) {
            if (!world.isAir(pos.up(i))) {
                return false;
            }
        }
        return true;
    }

    private static boolean canSpawnSurfaceHostile(
        EntityType<? extends HostileEntity> type,
        ServerWorldAccess world,
        SpawnReason reason,
        BlockPos pos,
        Random random
    ) {
        if (world.getDifficulty() == Difficulty.PEACEFUL || !world.isSkyVisible(pos)) {
            return false;
        }
        return HostileEntity.canSpawnInDark(type, world, reason, pos, random);
    }

    private static boolean canSpawnFlyingPredator(
        EntityType<? extends MobEntity> type,
        ServerWorldAccess world,
        SpawnReason reason,
        BlockPos pos,
        Random random
    ) {
        if (world.getDifficulty() == Difficulty.PEACEFUL || !world.isSkyVisible(pos)) {
            return false;
        }
        if (world.getLightLevel(LightType.BLOCK, pos) > 4 || !hasVerticalAirClearance(world, pos, 3)) {
            return false;
        }
        // Respect torch/base lighting and spawn primarily at night or rarely on wild peaks
        return (world.getLightLevel(LightType.SKY, pos) <= 10 || random.nextInt(3) == 0)
            && MobEntity.canMobSpawn(type, world, reason, pos, random);
    }

    private static boolean canSpawnRareDragon(
        EntityType<? extends MobEntity> type,
        ServerWorldAccess world,
        SpawnReason reason,
        BlockPos pos,
        Random random
    ) {
        if (world.getDifficulty() == Difficulty.PEACEFUL || !world.isSkyVisible(pos)) {
            return false;
        }
        if (world.getLightLevel(LightType.BLOCK, pos) > 2 || !hasVerticalAirClearance(world, pos, 5)) {
            return false;
        }
        return random.nextInt(5) == 0 && MobEntity.canMobSpawn(type, world, reason, pos, random);
    }

    public static void register() {
        SpawnRestriction.register(ModEntities.FIRE_DRAGON, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnRareDragon);
        SpawnRestriction.register(ModEntities.ICE_DRAGON, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnRareDragon);
        SpawnRestriction.register(ModEntities.STORM_DRAGON, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnRareDragon);

        SpawnRestriction.register(ModEntities.MOUNTAIN_TROLL, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.OGRE_BRUTE, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.ARCANE_GOLEM, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.DIRE_WOLF, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);

        SpawnRestriction.register(ModEntities.GRIFFIN, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnFlyingPredator);
        SpawnRestriction.register(ModEntities.WYVERN, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnFlyingPredator);

        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.FIRE_DRAGON, 3, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.STORM_DRAGON, 2, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.WYVERN, 12, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.MOUNTAIN_TROLL, 10, 1, 1);

        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FROSTWYRM_TUNDRA), SpawnGroup.MONSTER, ModEntities.ICE_DRAGON, 3, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FROSTWYRM_TUNDRA), SpawnGroup.MONSTER, ModEntities.MOUNTAIN_TROLL, 14, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FROSTWYRM_TUNDRA), SpawnGroup.MONSTER, ModEntities.DIRE_WOLF, 24, 2, 4);

        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.OGRE_BRUTE, 18, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.DIRE_WOLF, 12, 2, 3);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.WYVERN, 8, 1, 1);

        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.ARCANE_GOLEM, 14, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.GRIFFIN, 16, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.WYVERN, 10, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.STORM_DRAGON, 1, 1, 1);

        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ELVEN_SILVERWOOD), SpawnGroup.MONSTER, ModEntities.DIRE_WOLF, 14, 2, 3);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ELVEN_SILVERWOOD), SpawnGroup.MONSTER, ModEntities.GRIFFIN, 6, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FRONTIER_PLAINS), SpawnGroup.MONSTER, ModEntities.GRIFFIN, 4, 1, 1);

        // Stage 5 sentient faction patrols in homeland biomes
        SpawnRestriction.register(ModEntities.HUMAN_GUARD, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnNpcPatrol);
        SpawnRestriction.register(ModEntities.ELF_ARCHER, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnNpcPatrol);
        SpawnRestriction.register(ModEntities.ELF_MAGE, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnNpcPatrol);
        SpawnRestriction.register(ModEntities.ORC_GRUNT, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnOrcPatrol);
        SpawnRestriction.register(ModEntities.ORC_BERSERKER, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnOrcPatrol);
        SpawnRestriction.register(ModEntities.ORC_SHAMAN, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnOrcPatrol);

        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FRONTIER_PLAINS), SpawnGroup.CREATURE, ModEntities.HUMAN_GUARD, 4, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ELVEN_SILVERWOOD), SpawnGroup.CREATURE, ModEntities.ELF_ARCHER, 4, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ELVEN_SILVERWOOD), SpawnGroup.CREATURE, ModEntities.ELF_MAGE, 2, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.ORC_GRUNT, 14, 2, 3);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.ORC_BERSERKER, 8, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.ORC_SHAMAN, 6, 1, 1);

        IronAndWyrmMod.LOGGER.debug("Registered biome spawns for Stage 4 bestiary and Stage 5 faction patrols");
    }

    private static boolean canSpawnNpcPatrol(
        EntityType<? extends MobEntity> type,
        ServerWorldAccess world,
        SpawnReason reason,
        BlockPos pos,
        Random random
    ) {
        return world.getLightLevel(LightType.BLOCK, pos) <= 7
            && world.isSkyVisible(pos)
            && hasVerticalAirClearance(world, pos, 2)
            && MobEntity.canMobSpawn(type, world, reason, pos, random);
    }

    private static boolean canSpawnOrcPatrol(
        EntityType<? extends MobEntity> type,
        ServerWorldAccess world,
        SpawnReason reason,
        BlockPos pos,
        Random random
    ) {
        return world.getDifficulty() != Difficulty.PEACEFUL
            && world.getLightLevel(LightType.BLOCK, pos) <= 4
            && world.isSkyVisible(pos)
            && hasVerticalAirClearance(world, pos, 2)
            && MobEntity.canMobSpawn(type, world, reason, pos, random);
    }
}
