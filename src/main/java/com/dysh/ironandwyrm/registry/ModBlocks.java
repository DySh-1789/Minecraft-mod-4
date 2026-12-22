package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.block.CraftingStationBlock;
import com.dysh.ironandwyrm.recipe.StationType;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModBlocks {
    private static final List<Block> ALL_BLOCKS = new ArrayList<>();

    // Ores
    public static final Block SULFUR_ORE = register("sulfur_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(1, 3), FabricBlockSettings.copyOf(Blocks.IRON_ORE).strength(3.0f, 3.0f)));
    public static final Block DEEPSLATE_SULFUR_ORE = register("deepslate_sulfur_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(1, 3), FabricBlockSettings.copyOf(Blocks.DEEPSLATE_IRON_ORE).strength(4.5f, 3.0f)));

    public static final Block SALTPETER_ORE = register("saltpeter_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(1, 2), FabricBlockSettings.copyOf(Blocks.COAL_ORE).strength(2.8f, 3.0f)));
    public static final Block DEEPSLATE_SALTPETER_ORE = register("deepslate_saltpeter_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(1, 2), FabricBlockSettings.copyOf(Blocks.DEEPSLATE_COAL_ORE).strength(4.2f, 3.0f)));

    public static final Block OIL_SHALE_ORE = register("oil_shale_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(2, 4), FabricBlockSettings.copyOf(Blocks.IRON_ORE).strength(3.5f, 4.0f)));
    public static final Block DEEPSLATE_OIL_SHALE_ORE = register("deepslate_oil_shale_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(2, 4), FabricBlockSettings.copyOf(Blocks.DEEPSLATE_IRON_ORE).strength(4.8f, 4.0f)));

    public static final Block TUNGSTEN_ORE = register("tungsten_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(3, 5), FabricBlockSettings.copyOf(Blocks.DIAMOND_ORE).strength(4.5f, 6.0f)));
    public static final Block DEEPSLATE_TUNGSTEN_ORE = register("deepslate_tungsten_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(3, 5), FabricBlockSettings.copyOf(Blocks.DEEPSLATE_DIAMOND_ORE).strength(5.5f, 6.0f)));

    public static final Block MYTHRIL_ORE = register("mythril_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(4, 7), FabricBlockSettings.copyOf(Blocks.DIAMOND_ORE).strength(5.0f, 7.0f).luminance(state -> 4)));
    public static final Block DEEPSLATE_MYTHRIL_ORE = register("deepslate_mythril_ore",
        new ExperienceDroppingBlock(UniformIntProvider.create(4, 7), FabricBlockSettings.copyOf(Blocks.DEEPSLATE_DIAMOND_ORE).strength(6.0f, 7.0f).luminance(state -> 4)));

    // Resource & Crystal Blocks
    public static final Block SULFUR_BLOCK = register("sulfur_block",
        new Block(FabricBlockSettings.copyOf(Blocks.COAL_BLOCK).strength(3.0f, 3.0f)));
    public static final Block TUNGSTEN_BLOCK = register("tungsten_block",
        new Block(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).strength(7.0f, 10.0f).sounds(BlockSoundGroup.NETHERITE)));
    public static final Block MYTHRIL_BLOCK = register("mythril_block",
        new Block(FabricBlockSettings.copyOf(Blocks.DIAMOND_BLOCK).strength(8.0f, 12.0f).luminance(state -> 6)));
    public static final Block MANA_CRYSTAL_BLOCK = register("mana_crystal_block",
        new Block(FabricBlockSettings.copyOf(Blocks.AMETHYST_BLOCK).strength(3.5f, 5.0f).luminance(state -> 10)));
    public static final Block MANA_CRYSTAL_CLUSTER = register("mana_crystal_cluster",
        new ExperienceDroppingBlock(UniformIntProvider.create(3, 6), FabricBlockSettings.copyOf(Blocks.AMETHYST_BLOCK).strength(2.5f, 4.0f).luminance(state -> 12)));

    // ARK-Style Production Stations
    public static final Block GUNSMITH_BENCH = register("gunsmith_bench",
        new CraftingStationBlock(StationType.GUNSMITH_BENCH, FabricBlockSettings.copyOf(Blocks.SMITHING_TABLE).strength(3.5f, 5.0f).nonOpaque()));
    public static final Block FABRICATOR = register("fabricator",
        new CraftingStationBlock(StationType.FABRICATOR, FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).strength(5.0f, 8.0f).luminance(state -> 5)));
    public static final Block ARCANE_REPLICATOR = register("arcane_replicator",
        new CraftingStationBlock(StationType.ARCANE_REPLICATOR, FabricBlockSettings.copyOf(Blocks.OBSIDIAN).strength(8.0f, 16.0f).luminance(state -> 11)));

    // Tactical Defense
    public static final Block AUTO_TURRET = register("auto_turret",
        new com.dysh.ironandwyrm.block.AutoTurretBlock(FabricBlockSettings.copyOf(Blocks.IRON_BLOCK).strength(6.0f, 12.0f).nonOpaque()));

    // === STAGE 3: FANTASY FLORA & WORLDGEN TERRAIN BLOCKS ===
    public static final Block SILVERWOOD_LOG = register("silverwood_log",
        new net.minecraft.block.PillarBlock(FabricBlockSettings.copyOf(Blocks.OAK_LOG).strength(2.2f)));
    public static final Block SILVERWOOD_PLANKS = register("silverwood_planks",
        new Block(FabricBlockSettings.copyOf(Blocks.OAK_PLANKS).strength(2.0f, 3.0f)));
    public static final Block SILVERWOOD_LEAVES = register("silverwood_leaves",
        new net.minecraft.block.LeavesBlock(FabricBlockSettings.copyOf(Blocks.OAK_LEAVES).luminance(state -> 2)));
    public static final Block SILVERWOOD_SAPLING = register("silverwood_sapling",
        new net.minecraft.block.SaplingBlock(
            new net.minecraft.block.SaplingGenerator(
                "silverwood",
                java.util.Optional.empty(),
                java.util.Optional.of(com.dysh.ironandwyrm.worldgen.ModConfiguredFeatures.SILVERWOOD_TREE_KEY),
                java.util.Optional.empty()
            ),
            FabricBlockSettings.copyOf(Blocks.OAK_SAPLING)
        ));

    public static final Block CHARRED_LOG = register("charred_log",
        new net.minecraft.block.PillarBlock(FabricBlockSettings.copyOf(Blocks.DARK_OAK_LOG).strength(2.4f)));
    public static final Block CHARRED_PLANKS = register("charred_planks",
        new Block(FabricBlockSettings.copyOf(Blocks.DARK_OAK_PLANKS).strength(2.2f, 3.5f)));
    public static final Block CHARRED_LEAVES = register("charred_leaves",
        new net.minecraft.block.LeavesBlock(FabricBlockSettings.copyOf(Blocks.DARK_OAK_LEAVES)));
    public static final Block CHARRED_SAPLING = register("charred_sapling",
        new net.minecraft.block.SaplingBlock(
            new net.minecraft.block.SaplingGenerator(
                "charred",
                java.util.Optional.empty(),
                java.util.Optional.of(com.dysh.ironandwyrm.worldgen.ModConfiguredFeatures.CHARRED_TREE_KEY),
                java.util.Optional.empty()
            ),
            FabricBlockSettings.copyOf(Blocks.DARK_OAK_SAPLING)
        ));

    public static final Block ELVEN_MOSS_BLOCK = register("elven_moss_block",
        new Block(FabricBlockSettings.copyOf(Blocks.MOSS_BLOCK).strength(0.4f).sounds(BlockSoundGroup.MOSS_BLOCK)));
    public static final Block VOLCANIC_ASH_BLOCK = register("volcanic_ash_block",
        new Block(FabricBlockSettings.copyOf(Blocks.SAND).strength(0.6f).sounds(BlockSoundGroup.GRAVEL)));
    public static final Block SCORCHED_EARTH_BLOCK = register("scorched_earth_block",
        new Block(FabricBlockSettings.copyOf(Blocks.COARSE_DIRT).strength(0.8f)));
    public static final Block ARCANE_TURF_BLOCK = register("arcane_turf_block",
        new Block(FabricBlockSettings.copyOf(Blocks.GRASS_BLOCK).strength(0.7f).luminance(state -> 1)));
    public static final Block FROSTED_SLATE_BLOCK = register("frosted_slate_block",
        new Block(FabricBlockSettings.copyOf(Blocks.DEEPSLATE).strength(2.8f, 5.0f)));

    private ModBlocks() {
    }

    private static Block register(String name, Block block) {
        Identifier id = new Identifier(IronAndWyrmMod.MOD_ID, name);
        Block registered = Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(registered, new Item.Settings()));
        ALL_BLOCKS.add(registered);
        return registered;
    }

    public static List<Block> getAll() {
        return Collections.unmodifiableList(ALL_BLOCKS);
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered {} blocks for {}", ALL_BLOCKS.size(), IronAndWyrmMod.MOD_ID);
    }
}
