package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.attachment.AttachmentSyncHandler;
import com.dysh.ironandwyrm.attachment.ModAttachments;
import com.dysh.ironandwyrm.command.ModCommands;
import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.network.ModPackets;
import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.dysh.ironandwyrm.progression.ProgressEventHandler;
import com.dysh.ironandwyrm.recipe.StationRecipeManager;
import com.dysh.ironandwyrm.registry.ModBlockEntities;
import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.registry.ModItemGroups;
import com.dysh.ironandwyrm.registry.ModItems;
import com.dysh.ironandwyrm.registry.ModScreenHandlers;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.GeckoLib;

public class IronAndWyrmMod implements ModInitializer {
    public static final String MOD_ID = "iron_and_wyrm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Iron & Wyrm (Stage 3: TerraBlender Biomes, Surface Rules, Flora & Ores)");

        ModConfig.load();
        GeckoLib.initialize();

        ModAttachments.register();
        ModBlocks.register();
        ModItems.register();
        ModItemGroups.register();
        ModBlockEntities.register();
        com.dysh.ironandwyrm.registry.ModEntities.register();
        ModScreenHandlers.register();

        com.dysh.ironandwyrm.worldgen.feature.ModFeatures.register();
        com.dysh.ironandwyrm.worldgen.ModOreGeneration.register();

        EngramRegistry.register();
        StationRecipeManager.register();

        ModPackets.registerServer();
        AttachmentSyncHandler.register();
        ProgressEventHandler.register();
        ModCommands.register();
    }
}
