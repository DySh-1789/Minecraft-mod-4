package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Base class for all 10 autonomous sentient faction NPCs (Humans, Elves, Orcs).
 * Fixes M-11 (excludes CreeperEntity to prevent settlement explosions) and removes dead rangedCooldown field.
 */
public abstract class AbstractFactionNpcEntity extends PathAwareEntity implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop("walk");
    private static final RawAnimation ANIM_ATTACK = RawAnimation.begin().thenPlay("attack");
    private static final double HOME_RETURN_DIST_SQ = 36.0 * 36.0;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Nullable
    private BlockPos homePos = null;

    protected AbstractFactionNpcEntity(EntityType<? extends AbstractFactionNpcEntity> type, World world) {
        super(type, world);
        this.setCanPickUpLoot(false);
    }

    public abstract FactionId getFaction();

    public boolean isCombatNpc() {
        return true;
    }

    public boolean isTurretTarget() {
        return getFaction() == FactionId.ORCS;
    }

    public void setHomePos(@Nullable BlockPos homePos) {
        this.homePos = homePos;
    }

    @Nullable
    public BlockPos getHomePos() {
        return homePos;
    }

    public boolean isHostileToPlayer(PlayerEntity player) {
        return FactionDiplomacy.isHostileToRank(FactionManager.getRank(player, getFaction()));
    }

    public static DefaultAttributeContainer.Builder createNpcAttributes(double health, double armor, double damage, double speed) {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
            .add(EntityAttributes.GENERIC_ARMOR, armor)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(6, new WanderAroundFarGoal(this, 0.78));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 12.0f));
        this.goalSelector.add(8, new LookAroundGoal(this));

        if (isCombatNpc()) {
            this.targetSelector.add(1, new RevengeGoal(this));
            this.targetSelector.add(2, new ActiveTargetGoal<>(
                this,
                PlayerEntity.class,
                10,
                true,
                false,
                entity -> entity instanceof PlayerEntity player && !player.isCreative() && !player.isSpectator() && isHostileToPlayer(player)
            ));
            this.targetSelector.add(3, new ActiveTargetGoal<>(
                this,
                AbstractFactionNpcEntity.class,
                10,
                true,
                false,
                entity -> entity instanceof AbstractFactionNpcEntity other && FactionDiplomacy.areEnemies(this.getFaction(), other.getFaction())
            ));
            this.targetSelector.add(4, new ActiveTargetGoal<>(
                this,
                HostileEntity.class,
                10,
                true,
                false,
                entity -> !(entity instanceof CreeperEntity)
            ));
        }
    }

    @Override
    public boolean damage(net.minecraft.entity.damage.DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && !this.getWorld().isClient && this.isAlive()
            && source.getAttacker() instanceof LivingEntity attacker
            && attacker != this
            && !(attacker instanceof CreeperEntity)
            && !(attacker instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))) {
            if (!(attacker instanceof AbstractFactionNpcEntity other && !FactionDiplomacy.areEnemies(this.getFaction(), other.getFaction()))) {
                alertSameFactionDefenders(attacker);
            }
        }
        return hurt;
    }

    private void alertSameFactionDefenders(LivingEntity attacker) {
        net.minecraft.util.math.Box alertBox = this.getBoundingBox().expand(20.0, 8.0, 20.0);
        for (AbstractFactionNpcEntity ally : this.getWorld().getEntitiesByClass(
            AbstractFactionNpcEntity.class,
            alertBox,
            e -> e != this && e.isAlive() && e.isCombatNpc() && e.getFaction() == this.getFaction() && e.getTarget() == null
        )) {
            if (ally.canTarget(attacker)) {
                ally.setTarget(attacker);
            }
        }
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        if (target instanceof CreeperEntity) {
            return false;
        }
        if (target instanceof AbstractFactionNpcEntity other && !FactionDiplomacy.areEnemies(this.getFaction(), other.getFaction())) {
            return false;
        }
        return super.canTarget(target);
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
    public void tickMovement() {
        super.tickMovement();
        if (!this.getWorld().isClient && this.isAlive() && !this.isAiDisabled()) {
            if (homePos != null && getTarget() == null && this.age % 40 == 0
                && this.getBlockPos().getSquaredDistance(homePos) > HOME_RETURN_DIST_SQ) {
                this.getNavigation().startMovingTo(homePos.getX() + 0.5, homePos.getY(), homePos.getZ() + 0.5, 0.95);
            }
        }
    }

    @Override
    public boolean isDisallowedInPeaceful() {
        return this.getFaction() == FactionId.ORCS;
    }

    @Override
    public boolean cannotDespawn() {
        return this.homePos != null || this.isPersistent();
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (homePos != null) {
            nbt.putLong("HomePos", homePos.asLong());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("HomePos")) {
            this.homePos = BlockPos.fromLong(nbt.getLong("HomePos"));
        }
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
