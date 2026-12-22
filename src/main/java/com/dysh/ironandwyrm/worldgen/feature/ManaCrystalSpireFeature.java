package com.dysh.ironandwyrm.worldgen.feature;

import com.dysh.ironandwyrm.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class ManaCrystalSpireFeature extends Feature<DefaultFeatureConfig> {
    public ManaCrystalSpireFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    private static boolean canReplace(StructureWorldAccess world, BlockPos pos) {
        if (world.isOutOfHeightLimit(pos)) return false;
        BlockState existing = world.getBlockState(pos);
        return !existing.isIn(BlockTags.FEATURES_CANNOT_REPLACE) && !existing.hasBlockEntity();
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();

        if (world.isOutOfHeightLimit(origin.down()) || !world.getBlockState(origin.down()).isSolidBlock(world, origin.down())) {
            return false;
        }
        int height = 4 + random.nextInt(6);
        BlockState core = ModBlocks.MANA_CRYSTAL_BLOCK.getDefaultState();
        BlockState cluster = ModBlocks.MANA_CRYSTAL_CLUSTER.getDefaultState();

        for (int y = -1; y < height; y++) {
            BlockPos pos = origin.up(y);
            if (!canReplace(world, pos)) continue;
            this.setBlockState(world, pos, y == height - 1 ? cluster : core);
            if (y >= 0 && y < height - 2) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if ((Math.abs(dx) + Math.abs(dz)) == 1 && random.nextInt(3) == 0) {
                            BlockPos side = pos.add(dx, 0, dz);
                            if (canReplace(world, side) && world.isAir(side)) {
                                this.setBlockState(world, side, cluster);
                            }
                        }
                    }
                }
            }
        }
        return true;
    }
}
