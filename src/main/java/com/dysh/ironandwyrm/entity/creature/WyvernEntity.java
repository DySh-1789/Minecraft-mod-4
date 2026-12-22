package com.dysh.ironandwyrm.entity.creature;

import com.dysh.ironandwyrm.entity.projectile.WyvernVenomEntity;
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
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Wyvern: agile medium flying predator that circles at mid-altitude and spits venom projectiles.
 * Fixes M-13 (ground clearance and NBT persistence).
 */
public class WyvernEntity extends HostileEntity implements GeoEntity {
    private static final RawAnimation ANIM_FLY = RawAnimation.begin().thenLoop("fly");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private float orbitAngle = 0.0f;
    private int spitCooldown = 45;

    public WyvernEntity(EntityType<? extends WyvernEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.experiencePoints = 32;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, 110.0)
            .add(EntityAttributes.GENERIC_ARMOR, 5.0)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 11.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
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
        if (this.getWorld().isClient || !(this.getWorld() instanceof ServerWorld sw) || !this.isAlive() || this.isAiDisabled()) {
            return;
        }
        if (this.spitCooldown > 0) this.spitCooldown--;

        int groundY = sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, getBlockPos().getX(), getBlockPos().getZ());
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || target.isRemoved()
            || (target instanceof PlayerEntity p && (p.isCreative() || p.isSpectator())))) {
            this.setTarget(null);
            target = null;
        }
        if (target == null) {
            this.orbitAngle = (this.orbitAngle + 0.035f) % MathHelper.TAU;
            double lift = this.getY() < groundY + 5.0 ? 0.14 : Math.sin(age * 0.05) * 0.05;
            Vec3d patrol = new Vec3d(Math.cos(orbitAngle) * 0.22, lift, Math.sin(orbitAngle) * 0.22);
            this.setVelocity(patrol);
            this.setYaw((float) (MathHelper.atan2(-patrol.x, patrol.z) * (180.0 / Math.PI)));
            this.bodyYaw = this.getYaw();
            this.headYaw = this.getYaw();
            return;
        }

        this.orbitAngle = (this.orbitAngle + 0.05f) % MathHelper.TAU;
        double orbitY = Math.max(target.getY() + 6.0 + Math.sin(age * 0.07) * 1.5, groundY + 4.5);
        Vec3d goal = new Vec3d(
            target.getX() + Math.cos(orbitAngle) * 11.5,
            orbitY,
            target.getZ() + Math.sin(orbitAngle) * 11.5
        );
        Vec3d delta = goal.subtract(this.getPos());
        if (delta.lengthSquared() > 0.04) {
            Vec3d vel = this.getVelocity().lerp(delta.normalize().multiply(0.42), 0.16);
            this.setVelocity(vel);
        }
        Vec3d look = target.getEyePos().subtract(this.getEyePos());
        if (look.horizontalLengthSquared() > 1e-4) {
            float yaw = (float) (MathHelper.atan2(-look.x, look.z) * (180.0 / Math.PI));
            this.setYaw(MathHelper.lerpAngleDegrees(0.24f, this.getYaw(), yaw));
            this.bodyYaw = this.getYaw();
            this.headYaw = this.getYaw();
        }

        if (this.spitCooldown <= 0 && this.squaredDistanceTo(target) < 34.0 * 34.0 && this.canSee(target)) {
            WyvernVenomEntity venom = new WyvernVenomEntity(sw, this, 8.0f);
            venom.setPosition(this.getX(), this.getEyeY(), this.getZ());
            Vec3d dir = look.lengthSquared() >= 1e-6 ? look.normalize() : this.getRotationVec(1.0f);
            venom.setVelocity(dir.x, dir.y + 0.08, dir.z, 1.4f, 3.0f);
            sw.spawnEntity(venom);
            sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_LLAMA_SPIT, SoundCategory.HOSTILE, 1.2f, 0.7f);
            this.spitCooldown = 70;
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("SpitCooldown", spitCooldown);
        nbt.putFloat("OrbitAngle", orbitAngle);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.spitCooldown = Math.max(0, nbt.getInt("SpitCooldown"));
        float angle = nbt.getFloat("OrbitAngle");
        this.orbitAngle = Float.isFinite(angle) ? (angle % MathHelper.TAU) : 0.0f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PHANTOM_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state ->
            state.setAndContinue(ANIM_FLY)
        ));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
