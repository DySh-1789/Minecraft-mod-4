package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.World;

public class ElfCitizenEntity extends AbstractTraderNpcEntity {
    public ElfCitizenEntity(EntityType<? extends ElfCitizenEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(32.0, 2.0, 4.0, 0.28);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.ELVES;
    }

    @Override
    protected void populateOffers(TradeOfferList list, float priceMultiplier) {
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(8, priceMultiplier)), new ItemStack(ModItems.MYTHRIL_INGOT, 1), 12, 4, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(5, priceMultiplier)), new ItemStack(ModItems.MANA_CRYSTAL, 2), 16, 3, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(12, priceMultiplier)), new ItemStack(ModItems.AMMO_50_MYTHRIL, 8), 8, 6, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(16, priceMultiplier)), new ItemStack(ModItems.MANA_CELL, 1), 6, 8, 0.05f));
        list.add(new TradeOffer(new ItemStack(ModItems.RAW_MYTHRIL, 3), new ItemStack(Items.EMERALD, 6), 12, 3, 0.05f));
    }
}
