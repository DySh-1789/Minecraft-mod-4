package com.dysh.ironandwyrm.worldgen.structure;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.processor.StructureProcessorType;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.structure.StructureType;

/**
 * Registers custom Stage 6 structure types and processors.
 */
public final class ModStructures {
    public static final StructureType<TerracedJigsawStructure> TERRACED_JIGSAW = Registry.register(
            Registries.STRUCTURE_TYPE,
            new Identifier(IronAndWyrmMod.MOD_ID, "terraced_jigsaw"),
            () -> TerracedJigsawStructure.CODEC
    );

    public static final StructureProcessorType<FactionNpcStructureProcessor> FACTION_NPC_SPAWN = Registry.register(
            Registries.STRUCTURE_PROCESSOR,
            new Identifier(IronAndWyrmMod.MOD_ID, "faction_npc_spawn"),
            () -> FactionNpcStructureProcessor.CODEC
    );

    private ModStructures() {
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered custom structure types and processors: {}, {}",
                TERRACED_JIGSAW, FACTION_NPC_SPAWN);
    }
}
