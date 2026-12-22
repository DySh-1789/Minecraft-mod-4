package com.dysh.ironandwyrm.item.armor;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TacticalArmorItem extends ArmorItem {
    public TacticalArmorItem(Type type, Settings settings) {
        super(ModArmorMaterials.TACTICAL_KEVLAR, type, settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.iron_and_wyrm.tactical_armor").formatted(Formatting.GRAY));
    }
}
