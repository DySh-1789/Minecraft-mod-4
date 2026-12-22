package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionManager;
import com.dysh.ironandwyrm.faction.FactionRank;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.village.Merchant;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Base class for trading NPCs (Human Citizen, Human Gunsmith, Elf Citizen).
 * Scales emerald prices by player's faction rank and refuses trade when HOSTILE.
 */
public abstract class AbstractTraderNpcEntity extends AbstractFactionNpcEntity implements Merchant {
    @Nullable
    private PlayerEntity customer;
    @Nullable
    private TradeOfferList offers;
    private FactionRank lastOfferRank = FactionRank.NEUTRAL;

    protected AbstractTraderNpcEntity(EntityType<? extends AbstractTraderNpcEntity> type, World world) {
        super(type, world);
    }

    @Override
    public boolean isCombatNpc() {
        return false;
    }

    protected abstract void populateOffers(TradeOfferList list, float priceMultiplier);

    protected int scalePrice(int basePrice, float multiplier) {
        return Math.max(1, Math.min(64, Math.round(basePrice * multiplier)));
    }

    protected boolean handleSpecialInteract(ServerPlayerEntity player) {
        return false;
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayerEntity sp)) {
            return ActionResult.PASS;
        }
        FactionRank rank = FactionManager.getRank(sp, getFaction());
        if (!FactionDiplomacy.canTradeWithRank(rank)) {
            sp.sendMessage(Text.translatable("message.iron_and_wyrm.faction_hostile",
                Text.translatable(getFaction().getTranslationKey())), true);
            return ActionResult.CONSUME;
        }
        if (sp.isSneaking() && handleSpecialInteract(sp)) {
            return ActionResult.CONSUME;
        }
        if (this.customer == null && this.isAlive()) {
            this.lastOfferRank = rank;
            this.offers = new TradeOfferList();
            populateOffers(this.offers, FactionDiplomacy.getPriceMultiplier(rank));
            this.setCustomer(sp);
            this.sendOffers(sp, this.getDisplayName(), 1);
            return ActionResult.CONSUME;
        }
        return super.interactMob(player, hand);
    }

    @Override
    public void setCustomer(@Nullable PlayerEntity customer) {
        this.customer = customer;
    }

    @Nullable
    @Override
    public PlayerEntity getCustomer() {
        return customer;
    }

    @Override
    public TradeOfferList getOffers() {
        if (this.offers == null) {
            this.offers = new TradeOfferList();
            populateOffers(this.offers, FactionDiplomacy.getPriceMultiplier(lastOfferRank));
        }
        return this.offers;
    }

    @Override
    public void setOffersFromServer(TradeOfferList offers) {
        this.offers = offers;
    }

    @Override
    public void trade(TradeOffer offer) {
        offer.use();
        if (!this.getWorld().isClient) {
            this.getWorld().playSound(null, getBlockPos(), SoundEvents.ENTITY_VILLAGER_YES, getSoundCategory(), 0.7f, 1.0f);
        }
    }

    @Override
    public void onSellingItem(ItemStack stack) {
    }

    @Override
    public int getExperience() {
        return 0;
    }

    @Override
    public void setExperienceFromServer(int experience) {
    }

    @Override
    public boolean isLeveledMerchant() {
        return false;
    }

    @Override
    public SoundEvent getYesSound() {
        return SoundEvents.ENTITY_VILLAGER_YES;
    }

    @Override
    public boolean isClient() {
        return this.getWorld().isClient;
    }

    @Override
    public void onDeath(net.minecraft.entity.damage.DamageSource damageSource) {
        this.setCustomer(null);
        super.onDeath(damageSource);
    }
}
