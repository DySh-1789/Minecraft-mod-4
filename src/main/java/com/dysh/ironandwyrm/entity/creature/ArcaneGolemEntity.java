package com.dysh.ironandwyrm.entity.creature;

import com.dysh.ironandwyrm.registry.ModItems;
import com.dysh.ironandwyrm.weapon.ballistics.BallisticReactive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Arcane Golem: armored sentinel of Arcane Highlands &amp; Obelisks.
 * Fixes H-10 (triggers attack animation) and M-5 (throttles ricochet VFX/SFX after damage succeeds).
 */
public class ArcaneGolemEntity extends HostileEntity implements GeoEntity, BallisticReactive {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("attack");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private long lastRicochetTick = Long.MIN_VALUE;

    public ArcaneGolemEntity(EntityType<? extends ArcaneGolemEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 45;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 180.0)
            .add(EntityAttributes.GENERIC_ARMOR, 16.0)
            .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 8.0)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 18.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.21)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 28.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.75));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && !this.getWorld().isClient) {
            this.triggerAnim("main", "attack");
        }
        return hit;
    }

    @Override
    public float modifyBallisticDamage(DamageSource source, float incomingDamage, float armorPenetration) {
        return armorPenetration < 0.35f ? incomingDamage * 0.25f : incomingDamage;
    }

    @Override
    public void onBallisticImpact(DamageSource source, float appliedDamage, float armorPenetration) {
        if (armorPenetration < 0.35f && this.getWorld() instanceof ServerWorld sw) {
            long now = sw.getTime();
            if (now != lastRicochetTick) {
                lastRicochetTick = now;
                sw.playSound(null, getBlockPos(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.HOSTILE, 0.45f, 1.85f);
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1.5, getZ(), 8, 0.5, 0.7, 0.5, 0.14);
            }
        }
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(damageSource, causedByPlayer);
        if (this.random.nextFloat() < 0.65f) {
            this.dropStack(new ItemStack(ModItems.MANA_CRYSTAL, 1 + this.random.nextInt(3)));
        }
        if (this.random.nextFloat() < 0.25f) {
            this.dropStack(new ItemStack(ModItems.MYTHRIL_INGOT, 1));
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_IRON_GOLEM_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state ->
            state.setAndContinue(state.isMoving() ? ANIM_WALK : ANIM_IDLE)
        ).triggerableAnim("attack", ANIM_ATTACK));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
