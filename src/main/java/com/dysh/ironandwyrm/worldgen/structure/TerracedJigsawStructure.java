package com.dysh.ironandwyrm.worldgen.structure;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolBasedGenerator;
import net.minecraft.structure.pool.alias.StructurePoolAliasLookup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.heightprovider.HeightProvider;
import net.minecraft.world.gen.noise.NoiseConfig;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.Optional;

/**
 * Relief-safe Jigsaw structure that validates ground slope and fluid hazards across a 9-point
 * footprint before placing modular templates with deep foundations and beard_box/beard_thin adaptation.
 */
public class TerracedJigsawStructure extends Structure {
    public static final int MAX_SIZE = 7;
    public static final int MIN_SAFE_SURFACE_Y = 58;

    public static final Codec<TerracedJigsawStructure> CODEC = RecordCodecBuilder.<TerracedJigsawStructure>mapCodec(instance ->
            instance.group(
                    configCodecBuilder(instance),
                    StructurePool.REGISTRY_CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
                    Identifier.CODEC.optionalFieldOf("start_jigsaw_name").forGetter(s -> s.startJigsawName),
                    Codec.intRange(0, MAX_SIZE).fieldOf("size").forGetter(s -> s.size),
                    HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.startHeight),
                    Heightmap.Type.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter(s -> s.projectStartToHeightmap),
                    Codec.intRange(1, 128).fieldOf("max_distance_from_center").forGetter(s -> s.maxDistanceFromCenter),
                    Codec.intRange(0, 32).optionalFieldOf("max_allowed_slope", 8).forGetter(s -> s.maxAllowedSlope),
                    Codec.intRange(0, 64).optionalFieldOf("sample_radius", 20).forGetter(s -> s.sampleRadius),
                    Codec.BOOL.optionalFieldOf("avoid_fluids", true).forGetter(s -> s.avoidFluids)
            ).apply(instance, TerracedJigsawStructure::new)
    ).flatXmap(TerracedJigsawStructure::validate, TerracedJigsawStructure::validate).codec();

    private final RegistryEntry<StructurePool> startPool;
    private final Optional<Identifier> startJigsawName;
    private final int size;
    private final HeightProvider startHeight;
    private final Optional<Heightmap.Type> projectStartToHeightmap;
    private final int maxDistanceFromCenter;
    private final int maxAllowedSlope;
    private final int sampleRadius;
    private final boolean avoidFluids;

    public TerracedJigsawStructure(
            Config config,
            RegistryEntry<StructurePool> startPool,
            Optional<Identifier> startJigsawName,
            int size,
            HeightProvider startHeight,
            Optional<Heightmap.Type> projectStartToHeightmap,
            int maxDistanceFromCenter,
            int maxAllowedSlope,
            int sampleRadius,
            boolean avoidFluids
    ) {
        super(config);
        this.startPool = startPool;
        this.startJigsawName = startJigsawName;
        this.size = size;
        this.startHeight = startHeight;
        this.projectStartToHeightmap = projectStartToHeightmap;
        this.maxDistanceFromCenter = maxDistanceFromCenter;
        this.maxAllowedSlope = maxAllowedSlope;
        this.sampleRadius = sampleRadius;
        this.avoidFluids = avoidFluids;
    }

    private static DataResult<TerracedJigsawStructure> validate(TerracedJigsawStructure structure) {
        int border = switch (structure.getTerrainAdaptation()) {
            case NONE -> 0;
            case BURY, BEARD_THIN, BEARD_BOX -> 12;
        };
        if (structure.maxDistanceFromCenter + border > 128) {
            return DataResult.error(() -> "Iron & Wyrm structure size + terrain_adaptation border exceeds 128 blocks");
        }
        return DataResult.success(structure);
    }

    /**
     * Computes vertical height spread (max - min) across sampled terrain points.
     */
    public static int computeSlope(int[] heights) {
        return StructureValidationMath.computeSlope(heights);
    }

    /**
     * Pure check determining whether sampled ground heights are flat enough for the structure.
     */
    public static boolean isSlopeAcceptable(int[] heights, int maxAllowedSlope) {
        return StructureValidationMath.isSlopeAcceptable(heights, maxAllowedSlope);
    }

    /**
     * Samples the 9-point footprint (center, 4 corners, 4 edge midpoints) to prevent cliff clipping,
     * floating castles, and settlements spawning over oceans or lava pools.
     */
    private boolean isSuitableTerrain(Context context, BlockPos centerPos) {
        ChunkGenerator generator = context.chunkGenerator();
        HeightLimitView world = context.world();
        NoiseConfig noiseConfig = context.noiseConfig();

        int r = this.sampleRadius;
        int[] offsetsX = r == 0 ? new int[]{0} : new int[]{0, -r, r, -r, r, 0, 0, -r, r};
        int[] offsetsZ = r == 0 ? new int[]{0} : new int[]{0, -r, -r, r, r, -r, r, 0, 0};
        int[] heights = new int[offsetsX.length];

        for (int i = 0; i < offsetsX.length; i++) {
            int sx = centerPos.getX() + offsetsX[i];
            int sz = centerPos.getZ() + offsetsZ[i];
            int sy = generator.getHeightInGround(sx, sz, Heightmap.Type.WORLD_SURFACE_WG, world, noiseConfig);
            heights[i] = sy;

            if (sy < MIN_SAFE_SURFACE_Y) {
                return false;
            }
        }

        if (!isSlopeAcceptable(heights, this.maxAllowedSlope)) {
            return false;
        }

        if (this.avoidFluids) {
            for (int i = 0; i < offsetsX.length; i++) {
                int sx = centerPos.getX() + offsetsX[i];
                int sz = centerPos.getZ() + offsetsZ[i];
                int sy = heights[i];
                VerticalBlockSample column = generator.getColumnSample(sx, sz, world, noiseConfig);
                int clampedY = Math.max(world.getBottomY(), Math.min(world.getTopY() - 1, sy));
                BlockState atSurface = column.getState(clampedY);
                BlockState belowSurface = column.getState(Math.max(world.getBottomY(), clampedY - 1));
                if (!atSurface.getFluidState().isEmpty() || !belowSurface.getFluidState().isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    protected Optional<StructurePosition> getStructurePosition(Context context) {
        ChunkPos chunkPos = context.chunkPos();
        int startY = this.startHeight.get(context.random(), new net.minecraft.world.gen.HeightContext(context.chunkGenerator(), context.world()));
        BlockPos startPos = new BlockPos(chunkPos.getCenterX(), startY, chunkPos.getCenterZ());

        if (!isSuitableTerrain(context, startPos)) {
            return Optional.empty();
        }

        Optional<StructurePosition> position = StructurePoolBasedGenerator.generate(
                context,
                this.startPool,
                this.startJigsawName,
                this.size,
                startPos,
                false,
                this.projectStartToHeightmap,
                this.maxDistanceFromCenter,
                StructurePoolAliasLookup.EMPTY
        );

        if (position.isPresent()) {
            IronAndWyrmMod.LOGGER.debug("Placed terraced structure from pool {} at {}",
                    this.startPool.getKey().map(k -> k.getValue().toString()).orElse("unknown"),
                    startPos);
        }
        return position;
    }

    @Override
    public StructureType<?> getType() {
        return ModStructures.TERRACED_JIGSAW;
    }

    public RegistryEntry<StructurePool> getStartPool() {
        return startPool;
    }

    public int getSize() {
        return size;
    }

    public int getMaxAllowedSlope() {
        return maxAllowedSlope;
    }

    public int getSampleRadius() {
        return sampleRadius;
    }
}
