package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.client.ClientTracerManager;
import com.dysh.ironandwyrm.client.FirearmInputHandler;
import com.dysh.ironandwyrm.client.ModKeybinds;
import com.dysh.ironandwyrm.client.gui.CraftingStationScreen;
import com.dysh.ironandwyrm.client.gui.FirearmHudOverlay;
import com.dysh.ironandwyrm.client.gui.ProgressHudOverlay;
import com.dysh.ironandwyrm.client.render.AutoTurretGeoRenderer;
import com.dysh.ironandwyrm.client.render.SimpleProjectileRenderer;
import com.dysh.ironandwyrm.network.ModPackets;
import com.dysh.ironandwyrm.registry.ModBlockEntities;
import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.registry.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;

@Environment(EnvType.CLIENT)
public class IronAndWyrmClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModPackets.registerClient();
        HandledScreens.register(ModScreenHandlers.CRAFTING_STATION, CraftingStationScreen::new);
        ModKeybinds.register();
        ProgressHudOverlay.register();
        FirearmHudOverlay.register();
        FirearmInputHandler.register();
        ClientTracerManager.register();

        BlockEntityRendererFactories.register(ModBlockEntities.AUTO_TURRET, ctx -> new AutoTurretGeoRenderer());
        EntityRendererRegistry.register(ModEntities.ROCKET, ctx -> new SimpleProjectileRenderer<>(ctx, 0.45f, 0xFFFF6B35));
        EntityRendererRegistry.register(ModEntities.PLASMA_BOLT, ctx -> new SimpleProjectileRenderer<>(ctx, 0.55f, 0xFFB85CFF));
        EntityRendererRegistry.register(ModEntities.DYNAMITE, ctx -> new SimpleProjectileRenderer<>(ctx, 0.32f, 0xFFCC3333));

        net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlocks(
            net.minecraft.client.render.RenderLayer.getCutout(),
            com.dysh.ironandwyrm.registry.ModBlocks.SILVERWOOD_SAPLING,
            com.dysh.ironandwyrm.registry.ModBlocks.CHARRED_SAPLING,
            com.dysh.ironandwyrm.registry.ModBlocks.SILVERWOOD_LEAVES,
            com.dysh.ironandwyrm.registry.ModBlocks.CHARRED_LEAVES
        );
    }
}
