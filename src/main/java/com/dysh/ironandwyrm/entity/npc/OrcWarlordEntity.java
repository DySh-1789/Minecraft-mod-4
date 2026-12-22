package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Orc Warlord: Black Citadel faction boss with ServerBossBar, war-cry rallying nearby Orcs,
 * and high-tier industrial/arcane loot drops.
 */
public class OrcWarlordEntity extends AbstractFactionNpcEntity {
    private final ServerBossBar bossBar;
    private int rallyCooldown = 140;

    public OrcWarlordEntity(EntityType<? extends OrcWarlordEntity> type, World world) {
        super(type, world);
        this.bossBar = new ServerBossBar(this.getDisplayName(), BossBar.Color.GREEN, BossBar.Style.NOTCHED_6);
        this.experiencePoints = 120;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(280.0, 12.0, 17.0, 0.29)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.85)
            .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.8);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.ORCS;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15, false));
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld sw) {
            if (!this.isAlive()) {
                this.bossBar.setPercent(0.0f);
                return;
            }
            this.bossBar.setPercent(net.minecraft.util.math.MathHelper.clamp(this.getHealth() / Math.max(1.0f, this.getMaxHealth()), 0.0f, 1.0f));
            if (!this.isAiDisabled()) {
                net.minecraft.entity.LivingEntity target = getTarget();
                if (target != null && target.isAlive() && !target.isRemoved() && --rallyCooldown <= 0) {
                    rallyCooldown = 220;
                    emitWarCry(sw);
                }
            }
        }
    }

    @Override
    public void setCustomName(@org.jetbrains.annotations.Nullable net.minecraft.text.Text name) {
        super.setCustomName(name);
        this.bossBar.setName(this.getDisplayName());
    }

    private void emitWarCry(ServerWorld sw) {
        sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_RAVAGER_ROAR, SoundCategory.HOSTILE, 1.8f, 0.65f);
        sw.spawnParticles(ParticleTypes.FLAME, getX(), getY() + 1.8, getZ(), 24, 2.0, 0.8, 2.0, 0.12);
        Box box = getBoundingBox().expand(18.0);
        for (AbstractFactionNpcEntity ally : sw.getEntitiesByClass(AbstractFactionNpcEntity.class, box,
            e -> e.isAlive() && e.getFaction() == FactionId.ORCS)) {
            ally.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 140, 0));
            ally.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 140, 0));
        }
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(damageSource, causedByPlayer);
        if (causedByPlayer) {
            this.dropStack(new ItemStack(ModItems.TUNGSTEN_INGOT, 4 + this.random.nextInt(5)));
            this.dropStack(new ItemStack(ModItems.GUN_RECEIVER, 1));
            this.dropStack(new ItemStack(ModItems.ADVANCED_OPTICS, 1));
        }
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossBar.clearPlayers();
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("RallyCooldown", rallyCooldown);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("RallyCooldown", net.minecraft.nbt.NbtElement.INT_TYPE)) {
            this.rallyCooldown = Math.max(0, Math.min(600, nbt.getInt("RallyCooldown")));
        }
    }
}
