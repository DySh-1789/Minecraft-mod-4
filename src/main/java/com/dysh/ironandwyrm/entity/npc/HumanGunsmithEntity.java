package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.HunterContractManager;
import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.World;

/**
 * Human Gunsmith: trades firearm parts/ammo and issues Dragon/Beast Hunter Contracts on Shift+Right-Click.
 */
public class HumanGunsmithEntity extends AbstractTraderNpcEntity {
    public HumanGunsmithEntity(EntityType<? extends HumanGunsmithEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(42.0, 4.0, 5.0, 0.26);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.HUMANS;
    }

    @Override
    protected boolean handleSpecialInteract(ServerPlayerEntity player) {
        HunterContractManager.interactWithContractor(player);
        return true;
    }

    @Override
    protected void populateOffers(TradeOfferList list, float priceMultiplier) {
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(5, priceMultiplier)), new ItemStack(ModItems.SMOKELESS_POWDER, 6), 16, 4, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(6, priceMultiplier)), new ItemStack(ModItems.BRASS_CASING, 12), 16, 4, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(10, priceMultiplier)), new ItemStack(ModItems.STEEL_BARREL, 1), 8, 6, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(14, priceMultiplier)), new ItemStack(ModItems.GUN_RECEIVER, 1), 6, 8, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(8, priceMultiplier)), new ItemStack(ModItems.AMMO_556, 16), 12, 5, 0.05f));
        list.add(new TradeOffer(new ItemStack(Items.EMERALD, scalePrice(10, priceMultiplier)), new ItemStack(ModItems.AMMO_762, 12), 10, 5, 0.05f));
        list.add(new TradeOffer(new ItemStack(ModItems.TUNGSTEN_INGOT, 2), new ItemStack(Items.EMERALD, 6), 12, 4, 0.05f));
    }

    @Override
    public net.minecraft.util.ActionResult interactMob(net.minecraft.entity.player.PlayerEntity player, net.minecraft.util.Hand hand) {
        if (!this.getWorld().isClient && this.isAlive() && hand == net.minecraft.util.Hand.MAIN_HAND && !player.isSneaking()
            && this.getCustomer() == null
            && player instanceof ServerPlayerEntity sp
            && com.dysh.ironandwyrm.faction.FactionDiplomacy.canTradeWithRank(
                com.dysh.ironandwyrm.faction.FactionManager.getRank(sp, getFaction()))) {
            sp.sendMessage(Text.translatable("message.iron_and_wyrm.gunsmith_hint"), true);
        }
        return super.interactMob(player, hand);
    }
}
