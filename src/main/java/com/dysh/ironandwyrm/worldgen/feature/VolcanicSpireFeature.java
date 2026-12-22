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

public class VolcanicSpireFeature extends Feature<DefaultFeatureConfig> {
    public VolcanicSpireFeature(Codec<DefaultFeatureConfig> codec) {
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
        int height = 6 + random.nextInt(10);
        int baseRadius = 1 + random.nextInt(2);
        BlockState basalt = Blocks.BASALT.getDefaultState();
        BlockState obsidian = Blocks.OBSIDIAN.getDefaultState();
        BlockState magma = Blocks.MAGMA_BLOCK.getDefaultState();

        for (int y = -2; y < height; y++) {
            float progress = (float) Math.max(0, y) / height;
            int radius = Math.max(0, Math.round(baseRadius * (1.0f - progress * 0.9f)));
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dx * dx + dz * dz > radius * radius + 1) continue;
                    BlockPos pos = origin.add(dx, y, dz);
                    if (!canReplace(world, pos)) continue;
                    if (y > 0 && !world.isAir(pos) && !world.getBlockState(pos).isReplaceable()) continue;
                    int roll = random.nextInt(10);
                    BlockState chosen = roll == 0 && y < height - 2
                        ? magma
                        : (roll <= 2 ? obsidian : basalt);
                    this.setBlockState(world, pos, chosen);
                }
            }
        }
        return true;
    }
}
