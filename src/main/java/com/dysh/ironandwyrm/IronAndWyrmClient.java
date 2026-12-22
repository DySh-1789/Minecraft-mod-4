package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.client.ClientTracerManager;
import com.dysh.ironandwyrm.client.FirearmInputHandler;
import com.dysh.ironandwyrm.client.ModClientPackets;
import com.dysh.ironandwyrm.client.ModKeybinds;
import com.dysh.ironandwyrm.client.gui.CraftingStationScreen;
import com.dysh.ironandwyrm.client.gui.FirearmHudOverlay;
import com.dysh.ironandwyrm.client.gui.ProgressHudOverlay;
import com.dysh.ironandwyrm.client.render.AutoTurretGeoRenderer;
import com.dysh.ironandwyrm.client.render.FirearmGeoRenderer;
import com.dysh.ironandwyrm.client.render.SimpleProjectileRenderer;
import com.dysh.ironandwyrm.registry.ModBlockEntities;
import com.dysh.ironandwyrm.registry.ModBlocks;
import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.registry.ModScreenHandlers;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import software.bernie.geckolib.animatable.client.RenderProvider;

@Environment(EnvType.CLIENT)
public class IronAndWyrmClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AbstractFirearmItem.setClientRendererFactory((modelGroup, consumer) ->
            consumer.accept(new RenderProvider() {
                private FirearmGeoRenderer renderer;

                @Override
                public BuiltinModelItemRenderer getCustomRenderer() {
                    if (this.renderer == null) {
                        this.renderer = new FirearmGeoRenderer(modelGroup);
                    }
                    return this.renderer;
                }
            })
        );

        ModClientPackets.register();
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

        // Stage 4 multi-part dragons, projectiles & fantasy bestiary
        EntityRendererRegistry.register(ModEntities.DRAGON_PART, com.dysh.ironandwyrm.client.render.EmptyPartRenderer::new);
        EntityRendererRegistry.register(ModEntities.DRAGON_BREATH, com.dysh.ironandwyrm.client.render.DragonBreathRenderer::new);
        EntityRendererRegistry.register(ModEntities.TROLL_BOULDER, ctx -> new SimpleProjectileRenderer<>(ctx, 0.72f, 0xFF70757A));
        EntityRendererRegistry.register(ModEntities.WYVERN_VENOM, ctx -> new SimpleProjectileRenderer<>(ctx, 0.42f, 0xFF66E04D));

        EntityRendererRegistry.register(ModEntities.FIRE_DRAGON, ctx -> new com.dysh.ironandwyrm.client.render.DragonGeoRenderer(ctx, com.dysh.ironandwyrm.entity.creature.dragon.DragonElement.FIRE));
        EntityRendererRegistry.register(ModEntities.ICE_DRAGON, ctx -> new com.dysh.ironandwyrm.client.render.DragonGeoRenderer(ctx, com.dysh.ironandwyrm.entity.creature.dragon.DragonElement.ICE));
        EntityRendererRegistry.register(ModEntities.STORM_DRAGON, ctx -> new com.dysh.ironandwyrm.client.render.DragonGeoRenderer(ctx, com.dysh.ironandwyrm.entity.creature.dragon.DragonElement.STORM));

        EntityRendererRegistry.register(ModEntities.MOUNTAIN_TROLL, ctx -> new com.dysh.ironandwyrm.client.render.CreatureGeoRenderer<>(ctx, "mountain_troll", true, 0.95f));
        EntityRendererRegistry.register(ModEntities.GRIFFIN, ctx -> new com.dysh.ironandwyrm.client.render.CreatureGeoRenderer<>(ctx, "griffin", true, 0.8f));
        EntityRendererRegistry.register(ModEntities.OGRE_BRUTE, ctx -> new com.dysh.ironandwyrm.client.render.CreatureGeoRenderer<>(ctx, "ogre_brute", true, 0.85f));
        EntityRendererRegistry.register(ModEntities.ARCANE_GOLEM, ctx -> new com.dysh.ironandwyrm.client.render.CreatureGeoRenderer<>(ctx, "arcane_golem", true, 0.95f));
        EntityRendererRegistry.register(ModEntities.WYVERN, ctx -> new com.dysh.ironandwyrm.client.render.CreatureGeoRenderer<>(ctx, "wyvern", true, 1.0f));
        EntityRendererRegistry.register(ModEntities.DIRE_WOLF, ctx -> new com.dysh.ironandwyrm.client.render.CreatureGeoRenderer<>(ctx, "dire_wolf", true, 0.6f));

        // Stage 5 sentient faction NPCs & magic bolts
        EntityRendererRegistry.register(ModEntities.FACTION_BOLT, com.dysh.ironandwyrm.client.render.FactionBoltRenderer::new);
        EntityRendererRegistry.register(ModEntities.ELF_CITIZEN, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "elf_citizen", 0.98f));
        EntityRendererRegistry.register(ModEntities.ELF_ARCHER, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "elf_archer", 0.98f));
        EntityRendererRegistry.register(ModEntities.ELF_MAGE, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "elf_mage", 0.98f));
        EntityRendererRegistry.register(ModEntities.HUMAN_CITIZEN, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "human_citizen", 1.0f));
        EntityRendererRegistry.register(ModEntities.HUMAN_GUARD, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "human_guard", 1.02f));
        EntityRendererRegistry.register(ModEntities.HUMAN_GUNSMITH, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "human_gunsmith", 1.0f));
        EntityRendererRegistry.register(ModEntities.ORC_GRUNT, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "orc_grunt", 1.12f));
        EntityRendererRegistry.register(ModEntities.ORC_BERSERKER, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "orc_berserker", 1.14f));
        EntityRendererRegistry.register(ModEntities.ORC_SHAMAN, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "orc_shaman", 1.08f));
        EntityRendererRegistry.register(ModEntities.ORC_WARLORD, ctx -> new com.dysh.ironandwyrm.client.render.NpcGeoRenderer<>(ctx, "orc_warlord", 1.38f));

        BlockRenderLayerMap.INSTANCE.putBlocks(
            RenderLayer.getCutout(),
            ModBlocks.SILVERWOOD_SAPLING,
            ModBlocks.CHARRED_SAPLING,
            ModBlocks.SILVERWOOD_LEAVES,
            ModBlocks.CHARRED_LEAVES
        );
    }
}
