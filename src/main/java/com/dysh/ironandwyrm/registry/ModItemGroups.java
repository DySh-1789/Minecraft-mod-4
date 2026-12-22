package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class ModItemGroups {
    public static final ItemGroup IRON_AND_WYRM_GROUP = Registry.register(
        Registries.ITEM_GROUP,
        new Identifier(IronAndWyrmMod.MOD_ID, "main"),
        FabricItemGroup.builder()
            .icon(() -> new ItemStack(ModItems.MYTHRIL_INGOT))
            .displayName(Text.translatable("itemGroup.iron_and_wyrm.main"))
            .entries((context, entries) -> {
                for (Block block : ModBlocks.getAll()) {
                    entries.add(block);
                }
                for (Item item : ModItems.getAll()) {
                    entries.add(item);
                }
            })
            .build()
    );

    private ModItemGroups() {
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered creative item group for {}", IronAndWyrmMod.MOD_ID);
    }
}
