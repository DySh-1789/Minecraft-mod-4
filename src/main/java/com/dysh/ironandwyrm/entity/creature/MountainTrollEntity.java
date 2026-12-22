package com.dysh.ironandwyrm.entity.creature;

import com.dysh.ironandwyrm.entity.projectile.TrollBoulderEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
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
 * Mountain Troll: regenerates health unless burned/suppressed by fire damage,
 * and hurls heavy {@link TrollBoulderEntity} projectiles.
 * Fixes M-12 (melee attack animation + NBT persistence for cooldowns).
 */
public class MountainTrollEntity extends HostileEntity implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("attack");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int regenSuppressTicks = 0;
    private int boulderCooldown = 50;

    public MountainTrollEntity(EntityType<? extends MountainTrollEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 35;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 140.0)
            .add(EntityAttributes.GENERIC_ARMOR, 6.0)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 14.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.75);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.05, false));
        this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.85));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16.0f));
        this.goalSelector.add(7, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.add(3, new ActiveTargetGoal<>(this, MerchantEntity.class, true));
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
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && (source.isIn(DamageTypeTags.IS_FIRE) || source.isIn(DamageTypeTags.IS_EXPLOSION))) {
            this.regenSuppressTicks = 160;
        }
        return hurt;
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!this.getWorld().isClient && this.getWorld() instanceof ServerWorld sw && this.isAlive()) {
            if (this.isOnFire()) {
                this.regenSuppressTicks = Math.max(this.regenSuppressTicks, 60);
            }
            if (this.regenSuppressTicks > 0) {
                this.regenSuppressTicks--;
            } else if (this.age % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
                this.heal(2.5f);
                sw.spawnParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1.8, getZ(), 3, 0.4, 0.4, 0.4, 0.02);
            }

            if (this.boulderCooldown > 0) {
                this.boulderCooldown--;
            } else if (!this.isAiDisabled()) {
                LivingEntity target = this.getTarget();
                if (target != null && target.isAlive() && !target.isRemoved()
                    && !(target instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))
                    && this.canSee(target)) {
                    double distSq = this.squaredDistanceTo(target);
                    if (distSq >= 49.0 && distSq <= 484.0) {
                        throwBoulder(sw, target);
                        this.boulderCooldown = 90;
                    }
                }
            }
        }
    }

    private void throwBoulder(ServerWorld sw, LivingEntity target) {
        TrollBoulderEntity boulder = new TrollBoulderEntity(sw, this, 16.0f);
        double dx = target.getX() - this.getX();
        double dy = target.getBodyY(0.5) - (this.getY() + 2.2);
        double dz = target.getZ() - this.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        boulder.setPosition(this.getX(), this.getY() + 2.2, this.getZ());
        boulder.setVelocity(dx, dy + horiz * 0.22, dz, 1.35f, 3.0f);
        sw.spawnEntity(boulder);
        sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_IRON_GOLEM_ATTACK, SoundCategory.HOSTILE, 1.1f, 0.6f);
        this.triggerAnim("main", "attack");
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("RegenSuppressTicks", regenSuppressTicks);
        nbt.putInt("BoulderCooldown", boulderCooldown);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.regenSuppressTicks = Math.max(0, nbt.getInt("RegenSuppressTicks"));
        this.boulderCooldown = Math.max(0, nbt.getInt("BoulderCooldown"));
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_RAVAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_RAVAGER_DEATH;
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
