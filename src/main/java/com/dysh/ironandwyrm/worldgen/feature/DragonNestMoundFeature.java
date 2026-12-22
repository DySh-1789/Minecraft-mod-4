package com.dysh.ironandwyrm.worldgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * Generates rare volcanic/gold-flecked dragon nest crater mounds on Dragon Peaks.
 */
public class DragonNestMoundFeature extends Feature<DefaultFeatureConfig> {
    public DragonNestMoundFeature(Codec<DefaultFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
        StructureWorldAccess world = context.getWorld();
        BlockPos origin = context.getOrigin();
        Random random = context.getRandom();

        if (!world.getBlockState(origin.down()).isSolidBlock(world, origin.down())) {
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
                int rimHeight = dist >= radius - 1.3 ? 1 + (random.nextInt(3) == 0 ? 1 : 0) : 0;
                for (int y = -1; y <= rimHeight; y++) {
                    BlockPos pos = origin.add(dx, y, dz);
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
        // Small hoard marker in center
        this.setBlockState(world, origin.up(), Blocks.RAW_GOLD_BLOCK.getDefaultState());
        return true;
    }
}
