package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Heightmap;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.entity.SpawnReason;

/**
 * Registers natural biome spawns and surface-friendly spawn predicates for Stage 4 fantasy beasts.
 */
public final class ModEntitySpawns {
    private ModEntitySpawns() {
    }

    private static boolean canSpawnSurfaceHostile(
        EntityType<? extends MobEntity> type,
        ServerWorldAccess world,
        SpawnReason reason,
        BlockPos pos,
        Random random
    ) {
        if (world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        return world.isSkyVisible(pos) && MobEntity.canMobSpawn(type, world, reason, pos, random);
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
        return random.nextInt(4) == 0 && MobEntity.canMobSpawn(type, world, reason, pos, random);
    }

    public static void register() {
        SpawnRestriction.register(ModEntities.FIRE_DRAGON, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnRareDragon);
        SpawnRestriction.register(ModEntities.ICE_DRAGON, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnRareDragon);
        SpawnRestriction.register(ModEntities.STORM_DRAGON, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnRareDragon);

        SpawnRestriction.register(ModEntities.MOUNTAIN_TROLL, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.GRIFFIN, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.OGRE_BRUTE, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.ARCANE_GOLEM, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.WYVERN, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);
        SpawnRestriction.register(ModEntities.DIRE_WOLF, SpawnRestriction.Location.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ModEntitySpawns::canSpawnSurfaceHostile);

        // Dragon Peaks: Fire & Storm Dragons, Wyverns, Trolls
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.FIRE_DRAGON, 3, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.STORM_DRAGON, 2, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.WYVERN, 12, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.DRAGON_PEAKS), SpawnGroup.MONSTER, ModEntities.MOUNTAIN_TROLL, 10, 1, 1);

        // Frostwyrm Tundra: Ice Dragons, Trolls, Dire Wolves
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FROSTWYRM_TUNDRA), SpawnGroup.MONSTER, ModEntities.ICE_DRAGON, 3, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FROSTWYRM_TUNDRA), SpawnGroup.MONSTER, ModEntities.MOUNTAIN_TROLL, 14, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FROSTWYRM_TUNDRA), SpawnGroup.MONSTER, ModEntities.DIRE_WOLF, 24, 2, 4);

        // Orcish Badlands: Ogre Brutes, Dire Wolves, rare Wyverns
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.OGRE_BRUTE, 18, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.DIRE_WOLF, 12, 2, 3);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ORCISH_BADLANDS), SpawnGroup.MONSTER, ModEntities.WYVERN, 8, 1, 1);

        // Arcane Highlands: Arcane Golems, Griffins, Wyverns, rare Storm Dragons
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.ARCANE_GOLEM, 14, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.GRIFFIN, 16, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.WYVERN, 10, 1, 2);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ARCANE_HIGHLANDS), SpawnGroup.MONSTER, ModEntities.STORM_DRAGON, 1, 1, 1);

        // Elven Silverwood & Frontier Plains
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ELVEN_SILVERWOOD), SpawnGroup.MONSTER, ModEntities.DIRE_WOLF, 14, 2, 3);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.ELVEN_SILVERWOOD), SpawnGroup.MONSTER, ModEntities.GRIFFIN, 6, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.includeByKey(ModBiomes.FRONTIER_PLAINS), SpawnGroup.MONSTER, ModEntities.GRIFFIN, 4, 1, 1);

        IronAndWyrmMod.LOGGER.debug("Registered biome spawns for Stage 4 fantasy bestiary");
    }
}
