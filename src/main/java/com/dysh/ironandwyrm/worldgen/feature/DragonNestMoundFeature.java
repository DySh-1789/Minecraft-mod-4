package com.dysh.ironandwyrm.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class DragonNestMoundFeature extends Feature<DefaultFeatureConfig> {
    public DragonNestMoundFeature(Codec<DefaultFeatureConfig> codec) {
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
        int radius = 4 + random.nextInt(2);
        BlockState blackstone = Blocks.POLISHED_BLACKSTONE.getDefaultState();
        BlockState cobbled = Blocks.BLACKSTONE.getDefaultState();
        BlockState goldOre = Blocks.GILDED_BLACKSTONE.getDefaultState();
        BlockState magma = Blocks.MAGMA_BLOCK.getDefaultState();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > radius + 0.3) continue;

                // Extend foundation downwards up to 4 blocks so nest rims never float on slopes
                for (int fy = -2; fy >= -5; fy--) {
                    BlockPos fPos = origin.add(dx, fy, dz);
                    if (world.isOutOfHeightLimit(fPos) || world.getBlockState(fPos).isSolidBlock(world, fPos)) {
                        break;
                    }
                    if (canReplace(world, fPos)) {
                        this.setBlockState(world, fPos, cobbled);
                    }
                }

                int rimHeight = dist >= radius - 1.3 ? 1 + (random.nextInt(3) == 0 ? 1 : 0) : 0;
                for (int y = -1; y <= rimHeight; y++) {
                    BlockPos pos = origin.add(dx, y, dz);
                    if (!canReplace(world, pos)) continue;
                    if (y == 0 && dist < radius - 1.8) {
                        BlockState floor = random.nextInt(4) == 0 ? goldOre
                            : (random.nextInt(5) == 0 ? magma : cobbled);
                        this.setBlockState(world, pos, floor);
                    } else if (y > 0 && dist < radius - 1.5) {
                        this.setBlockState(world, pos, Blocks.AIR.getDefaultState());
                    } else {
                        this.setBlockState(world, pos, random.nextInt(3) == 0 ? blackstone : cobbled);
                    }
                }
            }
        }
        BlockPos center = origin.up();
        if (canReplace(world, center)) {
            this.setBlockState(world, center, Blocks.RAW_GOLD_BLOCK.getDefaultState());
        }
        return true;
    }
}
