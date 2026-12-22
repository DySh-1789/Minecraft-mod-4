package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.attachment.AttachmentSyncHandler;
import com.dysh.ironandwyrm.attachment.ModAttachments;
import com.dysh.ironandwyrm.command.ModCommands;
import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.network.ModPackets;
import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.dysh.ironandwyrm.progression.ProgressEventHandler;
import com.dysh.ironandwyrm.recipe.StationRecipeManager;
import com.dysh.ironandwyrm.registry.ModBlockEntities;
import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.registry.ModItemGroups;
import com.dysh.ironandwyrm.registry.ModItems;
import com.dysh.ironandwyrm.registry.ModLootModifiers;
import com.dysh.ironandwyrm.registry.ModScreenHandlers;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import com.dysh.ironandwyrm.worldgen.ModOreGeneration;
import com.dysh.ironandwyrm.worldgen.feature.ModFeatures;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.GeckoLib;

public class IronAndWyrmMod implements ModInitializer {
    public static final String MOD_ID = "iron_and_wyrm";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Iron & Wyrm (0.6.0-alpha: Stage 6 Relief-Safe Structures & Settlements)");

        ModConfig.load();
        GeckoLib.initialize();

        ModAttachments.register();
        ModBlocks.register();
        ModItems.register();
        ModItemGroups.register();
        ModBlockEntities.register();
        ModEntities.register();
        ModScreenHandlers.register();
        ModLootModifiers.register();

        // Register flammable custom wood blocks
        FlammableBlockRegistry flammable = FlammableBlockRegistry.getDefaultInstance();
        flammable.add(ModBlocks.SILVERWOOD_LOG, 5, 5);
        flammable.add(ModBlocks.SILVERWOOD_PLANKS, 5, 20);
        flammable.add(ModBlocks.SILVERWOOD_LEAVES, 30, 60);
        flammable.add(ModBlocks.CHARRED_LOG, 5, 5);
        flammable.add(ModBlocks.CHARRED_PLANKS, 5, 20);
        flammable.add(ModBlocks.CHARRED_LEAVES, 30, 60);

        ModFeatures.register();
        com.dysh.ironandwyrm.worldgen.structure.ModStructures.register();
        ModOreGeneration.register();
        com.dysh.ironandwyrm.worldgen.ModEntitySpawns.register();

        EngramRegistry.register();
        StationRecipeManager.register();

        ModPackets.registerServer();
        AttachmentSyncHandler.register();
        ProgressEventHandler.register();
        ArcaneExoArmorItem.registerEvents();
        ModCommands.register();

        // Cleanup per-player cooldown/rate-limit maps on disconnect
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            AbstractFirearmItem.clearPlayerCooldown(handler.getPlayer().getUuid());
            ArcaneExoArmorItem.clearPlayerCooldown(handler.getPlayer().getUuid());
            ModPackets.clearPlayerState(handler.getPlayer().getUuid());
        });
    }
}
