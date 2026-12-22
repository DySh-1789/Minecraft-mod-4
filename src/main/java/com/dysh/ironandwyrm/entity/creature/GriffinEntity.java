package com.dysh.ironandwyrm.entity.creature;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Griffin: soaring aerial predator that circles targets and executes fast swoop dives.
 */
public class GriffinEntity extends HostileEntity implements GeoEntity {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_FLY = RawAnimation.begin().thenLoop("fly");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private float orbitAngle = 0.0f;
    private int swoopCooldown = 40;

    public GriffinEntity(EntityType<? extends GriffinEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.experiencePoints = 25;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 85.0)
            .add(EntityAttributes.GENERIC_ARMOR, 4.0)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 44.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 32.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.getWorld().isClient) {
            return;
        }
        if (this.swoopCooldown > 0) this.swoopCooldown--;

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            this.orbitAngle += 0.04f;
            Vec3d patrol = new Vec3d(Math.cos(orbitAngle) * 0.2, Math.sin(age * 0.06) * 0.05, Math.sin(orbitAngle) * 0.2);
            this.setVelocity(patrol);
            this.setYaw((float) (MathHelper.atan2(-patrol.x, patrol.z) * (180.0 / Math.PI)));
            this.bodyYaw = this.getYaw();
            return;
        }

        Vec3d goal;
        double speed;
        if (this.swoopCooldown <= 0) {
            goal = target.getPos().add(0, 1.0, 0);
            speed = 0.62;
            if (this.squaredDistanceTo(target) < 9.0) {
                this.tryAttack(target);
                this.swoopCooldown = 65;
            }
        } else {
            this.orbitAngle += 0.055f;
            goal = new Vec3d(
                target.getX() + Math.cos(orbitAngle) * 10.0,
                target.getY() + 6.5,
                target.getZ() + Math.sin(orbitAngle) * 10.0
            );
            speed = 0.42;
        }

        Vec3d delta = goal.subtract(this.getPos());
        if (delta.lengthSquared() > 0.04) {
            Vec3d vel = this.getVelocity().lerp(delta.normalize().multiply(speed), 0.18);
            this.setVelocity(vel);
            float yaw = (float) (MathHelper.atan2(-vel.x, vel.z) * (180.0 / Math.PI));
            this.setYaw(MathHelper.lerpAngleDegrees(0.2f, this.getYaw(), yaw));
            this.bodyYaw = this.getYaw();
            this.headYaw = this.getYaw();
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PHANTOM_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state ->
            state.setAndContinue(this.isOnGround() && !state.isMoving() ? ANIM_IDLE : ANIM_FLY)
        ));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
