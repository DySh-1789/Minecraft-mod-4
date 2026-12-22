package com.dysh.ironandwyrm.worldgen;

import com.dysh.ironandwyrm.registry.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.world.gen.surfacebuilder.MaterialRules;

public final class ModSurfaceRules {
    private ModSurfaceRules() {
    }

    private static MaterialRules.MaterialRule block(Block block) {
        return MaterialRules.block(block.getDefaultState());
    }

    public static MaterialRules.MaterialRule makeRules() {
        MaterialRules.MaterialRule elvenMoss = block(ModBlocks.ELVEN_MOSS_BLOCK);
        MaterialRules.MaterialRule grassBlock = block(Blocks.GRASS_BLOCK);
        MaterialRules.MaterialRule dirt = block(Blocks.DIRT);
        MaterialRules.MaterialRule volcanicAsh = block(ModBlocks.VOLCANIC_ASH_BLOCK);
        MaterialRules.MaterialRule scorchedEarth = block(ModBlocks.SCORCHED_EARTH_BLOCK);
        MaterialRules.MaterialRule basalt = block(Blocks.BASALT);
        MaterialRules.MaterialRule arcaneTurf = block(ModBlocks.ARCANE_TURF_BLOCK);
        MaterialRules.MaterialRule frostedSlate = block(ModBlocks.FROSTED_SLATE_BLOCK);
        MaterialRules.MaterialRule snowBlock = block(Blocks.SNOW_BLOCK);

        MaterialRules.MaterialCondition isAtOrAboveWater = MaterialRules.water(-1, 0);

        MaterialRules.MaterialRule elvenSilverwood = MaterialRules.condition(
            MaterialRules.biome(ModBiomes.ELVEN_SILVERWOOD),
            MaterialRules.sequence(
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR, MaterialRules.condition(isAtOrAboveWater, elvenMoss)),
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR_WITH_SURFACE_DEPTH, dirt)
            )
        );

        MaterialRules.MaterialRule orcishBadlands = MaterialRules.condition(
            MaterialRules.biome(ModBiomes.ORCISH_BADLANDS),
            MaterialRules.sequence(
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR, MaterialRules.condition(isAtOrAboveWater, scorchedEarth)),
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR_WITH_SURFACE_DEPTH, volcanicAsh)
            )
        );

        MaterialRules.MaterialRule dragonPeaks = MaterialRules.condition(
            MaterialRules.biome(ModBiomes.DRAGON_PEAKS),
            MaterialRules.sequence(
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR, MaterialRules.condition(isAtOrAboveWater, volcanicAsh)),
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR_WITH_SURFACE_DEPTH, basalt)
            )
        );

        MaterialRules.MaterialRule frostwyrmTundra = MaterialRules.condition(
            MaterialRules.biome(ModBiomes.FROSTWYRM_TUNDRA),
            MaterialRules.sequence(
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR, MaterialRules.condition(isAtOrAboveWater, snowBlock)),
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR_WITH_SURFACE_DEPTH, frostedSlate)
            )
        );

        MaterialRules.MaterialRule arcaneHighlands = MaterialRules.condition(
            MaterialRules.biome(ModBiomes.ARCANE_HIGHLANDS),
            MaterialRules.sequence(
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR, MaterialRules.condition(isAtOrAboveWater, arcaneTurf)),
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR_WITH_SURFACE_DEPTH, dirt)
            )
        );

        MaterialRules.MaterialRule frontierPlains = MaterialRules.condition(
            MaterialRules.biome(ModBiomes.FRONTIER_PLAINS),
            MaterialRules.sequence(
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR, MaterialRules.condition(isAtOrAboveWater, grassBlock)),
                MaterialRules.condition(MaterialRules.STONE_DEPTH_FLOOR_WITH_SURFACE_DEPTH, dirt)
            )
        );

        return MaterialRules.condition(
            MaterialRules.surface(),
            MaterialRules.sequence(
                elvenSilverwood,
                orcishBadlands,
                dragonPeaks,
                frostwyrmTundra,
                arcaneHighlands,
                frontierPlains
            )
        );
    }
}
