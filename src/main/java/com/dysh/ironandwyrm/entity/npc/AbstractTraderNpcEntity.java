package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionManager;
import com.dysh.ironandwyrm.faction.FactionRank;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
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
 * Fixes H-1: persists TradeOfferList &amp; restock timestamp in NBT and adjusts prices via
 * {@link TradeOffer#setSpecialPrice(int)} without resetting {@code maxUses}.
 */
public abstract class AbstractTraderNpcEntity extends AbstractFactionNpcEntity implements Merchant {
    private static final long RESTOCK_INTERVAL_TICKS = 12000L;

    @Nullable
    private PlayerEntity customer;
    @Nullable
    private TradeOfferList offers;
    private long lastRestockTick = Long.MIN_VALUE;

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

    private void ensureOffersInitialized() {
        long now = this.getWorld().getTime();
        if (this.offers == null || this.offers.isEmpty()) {
            this.offers = new TradeOfferList();
            populateOffers(this.offers, 1.0f);
            this.lastRestockTick = now;
        } else if (now < this.lastRestockTick) {
            this.lastRestockTick = now;
        } else if (this.lastRestockTick != Long.MIN_VALUE && now - this.lastRestockTick >= RESTOCK_INTERVAL_TICKS) {
            for (TradeOffer offer : this.offers) {
                offer.resetUses();
            }
            this.lastRestockTick = now;
        }
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    private void applyRankPricing(TradeOfferList list, FactionRank rank) {
        float mult = FactionDiplomacy.getPriceMultiplier(rank);
        for (TradeOffer offer : list) {
            int base = offer.getOriginalFirstBuyItem().getCount();
            int adjusted = Math.max(1, Math.min(64, Math.round(base * mult)));
            // Keep selling-resource trades (emerald output) balanced cleanly too
            if (offer.getSellItem().isOf(net.minecraft.item.Items.EMERALD)) {
                offer.setSpecialPrice(0);
            } else {
                offer.setSpecialPrice(adjusted - base);
            }
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient) {
            return ActionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayerEntity sp) || !this.isAlive()) {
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
        if (this.customer != null && (!this.customer.isAlive() || this.customer.isRemoved())) {
            this.customer = null;
        }
        if (this.customer == null) {
            ensureOffersInitialized();
            applyRankPricing(this.offers, rank);
            this.setCustomer(sp);
            this.sendOffers(sp, this.getDisplayName(), 1);
            return ActionResult.CONSUME;
        }
        return super.interactMob(player, hand);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.offers != null && !this.offers.isEmpty()) {
            nbt.put("Offers", this.offers.toNbt());
        }
        if (this.lastRestockTick != Long.MIN_VALUE) {
            nbt.putLong("LastRestockTick", this.lastRestockTick);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Offers", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
            try {
                this.offers = new TradeOfferList(nbt.getCompound("Offers"));
            } catch (RuntimeException ex) {
                this.offers = null;
            }
        }
        if (nbt.contains("LastRestockTick", net.minecraft.nbt.NbtElement.LONG_TYPE)) {
            this.lastRestockTick = nbt.getLong("LastRestockTick");
        }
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
        ensureOffersInitialized();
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
    public void onDeath(DamageSource damageSource) {
        this.setCustomer(null);
        super.onDeath(damageSource);
    }

    @Override
    public void remove(RemovalReason reason) {
        this.setCustomer(null);
        super.remove(reason);
    }
}
