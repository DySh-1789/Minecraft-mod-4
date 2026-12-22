package com.dysh.ironandwyrm.datagen;

import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;

public class ModLootTableProvider extends FabricBlockLootTableProvider {
    public ModLootTableProvider(FabricDataOutput dataOutput) {
        super(dataOutput);
    }

    @Override
    public void generate() {
        addDrop(ModBlocks.SULFUR_ORE, oreDrops(ModBlocks.SULFUR_ORE, ModItems.SULFUR));
        addDrop(ModBlocks.DEEPSLATE_SULFUR_ORE, oreDrops(ModBlocks.DEEPSLATE_SULFUR_ORE, ModItems.SULFUR));

        addDrop(ModBlocks.SALTPETER_ORE, oreDrops(ModBlocks.SALTPETER_ORE, ModItems.SALTPETER));
        addDrop(ModBlocks.DEEPSLATE_SALTPETER_ORE, oreDrops(ModBlocks.DEEPSLATE_SALTPETER_ORE, ModItems.SALTPETER));

        addDrop(ModBlocks.OIL_SHALE_ORE, oreDrops(ModBlocks.OIL_SHALE_ORE, ModItems.CRUDE_OIL));
        addDrop(ModBlocks.DEEPSLATE_OIL_SHALE_ORE, oreDrops(ModBlocks.DEEPSLATE_OIL_SHALE_ORE, ModItems.CRUDE_OIL));

        addDrop(ModBlocks.TUNGSTEN_ORE, oreDrops(ModBlocks.TUNGSTEN_ORE, ModItems.RAW_TUNGSTEN));
        addDrop(ModBlocks.DEEPSLATE_TUNGSTEN_ORE, oreDrops(ModBlocks.DEEPSLATE_TUNGSTEN_ORE, ModItems.RAW_TUNGSTEN));

        addDrop(ModBlocks.MYTHRIL_ORE, oreDrops(ModBlocks.MYTHRIL_ORE, ModItems.RAW_MYTHRIL));
        addDrop(ModBlocks.DEEPSLATE_MYTHRIL_ORE, oreDrops(ModBlocks.DEEPSLATE_MYTHRIL_ORE, ModItems.RAW_MYTHRIL));

        addDrop(ModBlocks.MANA_CRYSTAL_CLUSTER, oreDrops(ModBlocks.MANA_CRYSTAL_CLUSTER, ModItems.MANA_CRYSTAL));

        addDrop(ModBlocks.SULFUR_BLOCK);
        addDrop(ModBlocks.TUNGSTEN_BLOCK);
        addDrop(ModBlocks.MYTHRIL_BLOCK);
        addDrop(ModBlocks.MANA_CRYSTAL_BLOCK);

        addDrop(ModBlocks.GUNSMITH_BENCH);
        addDrop(ModBlocks.FABRICATOR);
        addDrop(ModBlocks.ARCANE_REPLICATOR);
        addDrop(ModBlocks.AUTO_TURRET);
    }
}
