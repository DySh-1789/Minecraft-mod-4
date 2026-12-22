package com.dysh.ironandwyrm.worldgen.structure;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity;
import com.mojang.serialization.Codec;
import net.minecraft.block.Blocks;
import net.minecraft.block.StructureBlock;
import net.minecraft.block.enums.StructureBlockMode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.processor.StructureProcessor;
import net.minecraft.structure.processor.StructureProcessorType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Converts DATA-mode structure blocks with metadata {@code iron_and_wyrm:spawn/<entity_id>}
 * into persistent NPCs, golems, or dragons at chunk generation time, avoiding raw entities in .nbt files.
 */
public class FactionNpcStructureProcessor extends StructureProcessor {
    public static final String SPAWN_PREFIX = StructureValidationMath.SPAWN_PREFIX;
    public static final FactionNpcStructureProcessor INSTANCE = new FactionNpcStructureProcessor();
    public static final Codec<FactionNpcStructureProcessor> CODEC = Codec.unit(() -> INSTANCE);

    private FactionNpcStructureProcessor() {
    }

    /**
     * Parses a DATA structure block metadata string into a mod entity Identifier.
     * Returns empty if metadata does not match {@code iron_and_wyrm:spawn/<valid_path>}.
     */
    public static Optional<Identifier> parseEntityId(@Nullable String metadata) {
        return StructureValidationMath.parseSpawnEntityPath(metadata)
                .map(path -> Identifier.tryParse(IronAndWyrmMod.MOD_ID + ":" + path))
                .filter(id -> IronAndWyrmMod.MOD_ID.equals(id.getNamespace()));
    }

    @Override
    public @Nullable StructureTemplate.StructureBlockInfo process(
            WorldView world,
            BlockPos pos,
            BlockPos pivot,
            StructureTemplate.StructureBlockInfo originalBlockInfo,
            StructureTemplate.StructureBlockInfo currentBlockInfo,
            StructurePlacementData data
    ) {
        // Keep DATA marker intact until reprocess(), which provides ServerWorldAccess for safe entity spawning.
        return currentBlockInfo;
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> reprocess(
            ServerWorldAccess world,
            BlockPos pos,
            BlockPos pivot,
            List<StructureTemplate.StructureBlockInfo> originalBlockInfos,
            List<StructureTemplate.StructureBlockInfo> currentBlockInfos,
            StructurePlacementData data
    ) {
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(currentBlockInfos.size());
        BlockBox box = data.getBoundingBox();
        ServerWorld serverWorld = world.toServerWorld();

        for (StructureTemplate.StructureBlockInfo info : currentBlockInfos) {
            if (isSpawnDataBlock(info)) {
                String metadata = info.nbt() != null ? info.nbt().getString("metadata") : "";
                if (box == null || box.contains(info.pos())) {
                    spawnFromMetadata(world, serverWorld, info.pos(), metadata);
                }
                // Replace the DATA marker with air so the structure block never remains in the world.
                result.add(new StructureTemplate.StructureBlockInfo(info.pos(), Blocks.AIR.getDefaultState(), null));
            } else {
                result.add(info);
            }
        }
        return result;
    }

    private static boolean isSpawnDataBlock(StructureTemplate.StructureBlockInfo info) {
        if (!info.state().isOf(Blocks.STRUCTURE_BLOCK)) {
            return false;
        }
        if (info.state().get(StructureBlock.MODE) != StructureBlockMode.DATA) {
            return false;
        }
        return info.nbt() != null && info.nbt().getString("metadata").startsWith(SPAWN_PREFIX);
    }

    private static void spawnFromMetadata(ServerWorldAccess world, ServerWorld serverWorld, BlockPos spawnPos, String metadata) {
        Optional<Identifier> entityIdOpt = parseEntityId(metadata);
        if (entityIdOpt.isEmpty()) {
            IronAndWyrmMod.LOGGER.warn("Invalid DATA spawn marker '{}' at {}", metadata, spawnPos);
            return;
        }
        Identifier entityId = entityIdOpt.get();
        Optional<EntityType<?>> entityTypeOpt = Registries.ENTITY_TYPE.getOrEmpty(entityId);
        if (entityTypeOpt.isEmpty()) {
            IronAndWyrmMod.LOGGER.warn("Unknown entity '{}' referenced by DATA spawn marker at {}", entityId, spawnPos);
            return;
        }

        Entity entity = entityTypeOpt.get().create(serverWorld);
        if (entity == null) {
            return;
        }

        float yaw = world.getRandom().nextFloat() * 360.0f;
        entity.refreshPositionAndAngles(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, yaw, 0.0f);

        if (entity instanceof MobEntity mob) {
            mob.setPersistent();
            net.minecraft.world.LocalDifficulty difficulty = world.isChunkLoaded(spawnPos.getX() >> 4, spawnPos.getZ() >> 4)
                    ? world.getLocalDifficulty(spawnPos)
                    : new net.minecraft.world.LocalDifficulty(world.getDifficulty(), 0L, 0L, 0.0f);
            mob.initialize(world, difficulty, SpawnReason.STRUCTURE, null, null);
        }
        if (entity instanceof AbstractFactionNpcEntity npc) {
            // Bind each NPC to its placed building/post so city guards hold districts instead of crowding one corner.
            npc.setHomePos(spawnPos.toImmutable());
        } else if (entity instanceof com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity dragon) {
            dragon.setHomePos(spawnPos.toImmutable());
        }

        world.spawnEntityAndPassengers(entity);
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModStructures.FACTION_NPC_SPAWN;
    }
}
