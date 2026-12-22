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

public class HumanCitizenEntity extends AbstractTraderNpcEntity {
    public HumanCitizenEntity(EntityType<? extends HumanCitizenEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(30.0, 1.0, 3.0, 0.27);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.HUMANS;
    }

    @Override
    protected void populateOffers(TradeOfferList list, float priceMultiplier) {
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(2, priceMultiplier)), new ItemStack(Items.BREAD, 6), 16, 2, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(4, priceMultiplier)), new ItemStack(ModItems.SALTPETER, 6), 12, 3, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(4, priceMultiplier)), new ItemStack(ModItems.SULFUR, 6), 12, 3, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.IRON_INGOT, 6), new ItemStack(Items.EMERALD, 3), 16, 2, 0.05f));
        list.add(new TradeOffer(new ItemStack(ModItems.CRUDE_OIL, 4), new ItemStack(Items.EMERALD, 5), 12, 3, 0.05f));
    }
}
