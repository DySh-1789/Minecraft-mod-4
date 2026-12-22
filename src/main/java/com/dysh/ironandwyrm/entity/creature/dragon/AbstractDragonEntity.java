package com.dysh.ironandwyrm.entity.creature.dragon;

import com.dysh.ironandwyrm.entity.projectile.DragonBreathEntity;
import com.dysh.ironandwyrm.registry.ModDamageTypes;
import com.dysh.ironandwyrm.weapon.ballistics.BallisticsMath;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Multi-Part Dragon Boss base class (6 articulated {@link DragonPartEntity} hitboxes,
 * GeckoLib 4.4.4 animations, aerial/dive/breath/grounded state machine, wing knockdown,
 * terrain clearance &amp; home leash, full NBT persistence, and Looting-aware drops).
 */
public abstract class AbstractDragonEntity extends HostileEntity implements GeoEntity {
    private static final TrackedData<Byte> DRAGON_STATE = DataTracker.registerData(AbstractDragonEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final double HOME_LEASH_SQ = 96.0 * 96.0;

    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation ANIM_FLY = RawAnimation.begin().thenLoop("fly");
    private static final RawAnimation ANIM_DIVE = RawAnimation.begin().thenLoop("dive");
    private static final RawAnimation ANIM_BREATH = RawAnimation.begin().thenLoop("breath");
    private static final RawAnimation ANIM_GROUND_MELEE = RawAnimation.begin().thenLoop("ground_melee");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final DragonPartEntity[] parts = new DragonPartEntity[DragonPartType.values().length];
    private final ServerBossBar bossBar;

    private float wingDamageAccumulated = 0.0f;
    private int groundedTicks = 0;
    private int stateTicks = 0;
    private int meleeCooldown = 0;
    private int breathCooldown = 40;
    private float orbitAngle = 0.0f;
    private float flapPhase = 0.0f;
    private boolean partsInitialized = false;
    @Nullable
    private BlockPos homePos = null;

    protected AbstractDragonEntity(EntityType<? extends AbstractDragonEntity> type, World world, BossBar.Color barColor) {
        super(type, world);
        this.bossBar = new ServerBossBar(this.getDisplayName(), barColor, BossBar.Style.NOTCHED_10);
        this.experiencePoints = 150;
        this.ignoreCameraFrustum = true;
        this.setNoGravity(true);
    }

    public abstract DragonElement getElement();

    protected abstract Item getScaleItem();

    protected abstract Item getHeartItem();

    protected abstract float getBreathDamage();

    protected void onSpecialAbilityTick(ServerWorld world, LivingEntity target) {
    }

    public static DefaultAttributeContainer.Builder createBaseDragonAttributes(double maxHealth, double armor, double attackDamage) {
        return HostileEntity.createHostileAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, maxHealth)
            .add(EntityAttributes.GENERIC_ARMOR, armor)
            .add(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, 6.0)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, attackDamage)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.92);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(DRAGON_STATE, DragonState.PERCHED.getId());
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new LookAtEntityGoal(this, PlayerEntity.class, 48.0f));
        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.add(3, new ActiveTargetGoal<>(this, MerchantEntity.class, true));
    }

    public DragonState getDragonState() {
        return DragonState.fromId(this.dataTracker.get(DRAGON_STATE));
    }

    public void setHomePos(@Nullable BlockPos homePos) {
        this.homePos = homePos;
    }

    public void setDragonState(DragonState state) {
        if (getDragonState() != state) {
            this.dataTracker.set(DRAGON_STATE, state.getId());
            this.stateTicks = 0;
        }
    }

    public boolean isBreathing() {
        return getDragonState() == DragonState.BREATH_ATTACK;
    }

    public boolean hasActiveParts() {
        for (DragonPartEntity part : parts) {
            if (part != null && part.isAlive() && !part.isRemoved()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canHit() {
        return !partsInitialized && super.canHit();
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    public boolean isFireImmune() {
        return getElement() == DragonElement.FIRE;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!this.getWorld().isClient) {
            if (!this.isAlive()) {
                discardParts();
                this.bossBar.setPercent(0.0f);
                return;
            }
            if (this.homePos == null) {
                this.homePos = this.getBlockPos();
            }
            ensurePartsSpawned();
            updatePartPositions();
            if (!this.isAiDisabled()) {
                runDragonAi((ServerWorld) this.getWorld());
            }
            this.bossBar.setPercent(MathHelper.clamp(this.getHealth() / Math.max(1.0f, this.getMaxHealth()), 0.0f, 1.0f));
            this.bossBar.setName(this.getDisplayName());
        } else {
            this.flapPhase = (this.flapPhase + ((getDragonState() == DragonState.GROUND_MELEE || getDragonState() == DragonState.PERCHED) ? 0.08f : 0.28f)) % MathHelper.TAU;
        }
    }

    private void discardParts() {
        for (int i = 0; i < parts.length; i++) {
            DragonPartEntity part = parts[i];
            if (part != null && !part.isRemoved()) {
                part.discard();
            }
            parts[i] = null;
        }
        this.partsInitialized = false;
    }

    private void ensurePartsSpawned() {
        if (!(this.getWorld() instanceof ServerWorld sw)) {
            return;
        }
        DragonPartType[] types = DragonPartType.values();
        for (int i = 0; i < types.length; i++) {
            DragonPartEntity part = parts[i];
            if (part == null || part.isRemoved() || !part.isAlive()) {
                part = new DragonPartEntity(this, types[i]);
                parts[i] = part;
                updateSinglePartPosition(part, types[i]);
                sw.spawnEntity(part);
            }
        }
        this.partsInitialized = true;
    }

    private void updatePartPositions() {
        this.flapPhase = (this.flapPhase + ((getDragonState() == DragonState.GROUND_MELEE || getDragonState() == DragonState.PERCHED) ? 0.08f : 0.28f)) % MathHelper.TAU;
        DragonPartType[] types = DragonPartType.values();
        for (int i = 0; i < types.length; i++) {
            DragonPartEntity part = parts[i];
            if (part != null && part.isAlive()) {
                updateSinglePartPosition(part, types[i]);
            }
        }
    }

    private void updateSinglePartPosition(DragonPartEntity part, DragonPartType type) {
        part.prevX = part.getX();
        part.prevY = part.getY();
        part.prevZ = part.getZ();
        double[] offset = DragonPartMath.computePartOffset(type, this.bodyYaw, this.getPitch(), getDragonState(), this.flapPhase);
        part.setPosition(this.getX() + offset[0], this.getY() + offset[1], this.getZ() + offset[2]);
        part.setBreathing(this.isBreathing());
    }

    private void runDragonAi(ServerWorld sw) {
        this.stateTicks++;
        if (this.meleeCooldown > 0) this.meleeCooldown--;
        if (this.breathCooldown > 0) this.breathCooldown--;

        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || target.isRemoved()
            || (target instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))
            || this.squaredDistanceTo(target) > 64.0 * 64.0)) {
            this.setTarget(null);
            target = null;
        }

        if (this.groundedTicks > 0) {
            this.groundedTicks--;
            this.setNoGravity(false);
            setDragonState(DragonState.GROUND_MELEE);
            if (target != null) {
                faceTarget(target.getPos());
                double distSq = this.squaredDistanceTo(target);
                if (distSq > 25.0) {
                    Vec3d dir = target.getPos().subtract(this.getPos()).normalize();
                    this.setVelocity(dir.x * 0.28, this.getVelocity().y, dir.z * 0.28);
                } else if (this.meleeCooldown <= 0) {
                    performMeleeStrike(sw, target);
                }
            }
            if (this.groundedTicks == 0) {
                this.wingDamageAccumulated = 0.0f;
                this.setNoGravity(true);
                setDragonState(DragonState.SOARING);
                this.addVelocity(0.0, 0.65, 0.0);
                sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP, SoundCategory.HOSTILE, 2.0f, 0.8f);
            }
            return;
        }

        this.setNoGravity(true);
        if (target == null) {
            // Respect home leash when patrolling
            if (this.homePos != null && this.getBlockPos().getSquaredDistance(this.homePos) > HOME_LEASH_SQ) {
                setDragonState(DragonState.SOARING);
                steerToward(new Vec3d(homePos.getX() + 0.5, homePos.getY() + 14.0, homePos.getZ() + 0.5), 0.36);
                return;
            }
            DragonState currentState = getDragonState();
            if (this.isOnGround() && currentState == DragonState.PERCHED && this.stateTicks < 200) {
                this.setVelocity(this.getVelocity().multiply(0.8));
            } else {
                boolean takingOff = this.isOnGround();
                setDragonState(DragonState.SOARING);
                this.orbitAngle = (this.orbitAngle + 0.03f) % MathHelper.TAU;
                int groundY = sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, getBlockPos().getX(), getBlockPos().getZ());
                double vy = takingOff ? 0.45 : ((this.getY() < groundY + 7.0) ? 0.14 : Math.sin(age * 0.05) * 0.06);
                double vx = Math.cos(orbitAngle) * 0.28;
                double vz = Math.sin(orbitAngle) * 0.28;
                this.setVelocity(vx, vy, vz);
                this.setYaw((float) (MathHelper.atan2(-vx, vz) * (180.0 / Math.PI)));
                this.bodyYaw = this.getYaw();
                this.headYaw = this.getYaw();
            }
            return;
        }

        onSpecialAbilityTick(sw, target);
        DragonState state = getDragonState();
        if (state == DragonState.PERCHED) {
            setDragonState(DragonState.SOARING);
            this.addVelocity(0.0, 0.48, 0.0);
            state = DragonState.SOARING;
        }

        Vec3d targetPos = target.getPos();
        if (state == DragonState.SOARING) {
            this.orbitAngle = (this.orbitAngle + 0.045f) % MathHelper.TAU;
            Vec3d desired = new Vec3d(
                targetPos.x + Math.cos(orbitAngle) * 14.0,
                targetPos.y + 9.5 + Math.sin(age * 0.06) * 2.0,
                targetPos.z + Math.sin(orbitAngle) * 14.0
            );
            steerToward(desired, 0.48);
            if (this.breathCooldown <= 0 && this.stateTicks > 60 && this.squaredDistanceTo(target) < 42.0 * 42.0) {
                setDragonState(DragonState.BREATH_ATTACK);
            } else if (this.stateTicks > 150) {
                setDragonState(DragonState.DIVE_BOMB);
            }
        } else if (state == DragonState.BREATH_ATTACK) {
            Vec3d hover = new Vec3d(
                targetPos.x + Math.cos(orbitAngle) * 13.0,
                targetPos.y + 7.5,
                targetPos.z + Math.sin(orbitAngle) * 13.0
            );
            steerToward(hover, 0.22);
            faceTarget(target.getEyePos());
            if (this.stateTicks % 7 == 0 && this.stateTicks <= 52) {
                fireBreathProjectile(sw, target);
            }
            if (this.stateTicks >= 58) {
                this.breathCooldown = 110;
                setDragonState(DragonState.SOARING);
            }
        } else if (state == DragonState.DIVE_BOMB) {
            Vec3d diveGoal = targetPos.add(0, 1.5, 0);
            steerToward(diveGoal, 0.72);
            if (this.squaredDistanceTo(target) < 28.0) {
                if (this.meleeCooldown <= 0) {
                    performMeleeStrike(sw, target);
                }
                setDragonState(DragonState.SOARING);
            } else if (this.stateTicks > 75) {
                setDragonState(DragonState.SOARING);
            }
        }
    }

    private void steerToward(Vec3d goal, double speed) {
        if (this.getWorld() instanceof ServerWorld sw) {
            int groundY = sw.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, MathHelper.floor(goal.x), MathHelper.floor(goal.z));
            if (getDragonState() != DragonState.DIVE_BOMB && goal.y < groundY + 4.5) {
                goal = new Vec3d(goal.x, groundY + 4.5, goal.z);
            }
        }
        Vec3d delta = goal.subtract(this.getPos());
        double len = delta.length();
        if (len > 0.1) {
            Vec3d vel = this.getVelocity().lerp(delta.multiply(speed / len), 0.16);
            this.setVelocity(vel);
            if (vel.horizontalLengthSquared() > 1e-4) {
                float targetYaw = (float) (MathHelper.atan2(-vel.x, vel.z) * (180.0 / Math.PI));
                this.setYaw(MathHelper.lerpAngleDegrees(0.18f, this.getYaw(), targetYaw));
                this.bodyYaw = this.getYaw();
                this.headYaw = this.getYaw();
            }
            float targetPitch = (float) (-MathHelper.atan2(vel.y, vel.horizontalLength()) * (180.0 / Math.PI));
            this.setPitch(MathHelper.clamp(targetPitch, -45.0f, 45.0f));
        }
    }

    private void faceTarget(Vec3d targetPos) {
        Vec3d delta = targetPos.subtract(this.getPos());
        if (delta.horizontalLengthSquared() > 1e-4) {
            float targetYaw = (float) (MathHelper.atan2(-delta.x, delta.z) * (180.0 / Math.PI));
            this.setYaw(MathHelper.lerpAngleDegrees(0.28f, this.getYaw(), targetYaw));
            this.bodyYaw = this.getYaw();
            this.headYaw = this.getYaw();
        }
        float targetPitch = (float) (-MathHelper.atan2(delta.y, delta.horizontalLength()) * (180.0 / Math.PI));
        this.setPitch(MathHelper.clamp(targetPitch, -45.0f, 45.0f));
    }

    private void fireBreathProjectile(ServerWorld sw, LivingEntity target) {
        DragonPartEntity head = parts[DragonPartType.HEAD.ordinal()];
        Vec3d origin = head != null ? head.getPos().add(0, 1.0, 0) : this.getEyePos();
        Vec3d rawDir = target.getEyePos().subtract(origin);
        Vec3d dir = rawDir.lengthSquared() >= 1e-6 ? rawDir.normalize() : this.getRotationVec(1.0f);

        DragonBreathEntity breath = new DragonBreathEntity(sw, this, getElement(), getBreathDamage());
        breath.setPosition(origin.x, origin.y, origin.z);
        breath.setVelocity(dir.x, dir.y, dir.z, 1.55f, 4.5f);
        sw.spawnEntity(breath);
        sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_SHOOT, SoundCategory.HOSTILE, 1.6f, 0.85f);
    }

    private void performMeleeStrike(ServerWorld sw, LivingEntity target) {
        this.meleeCooldown = 28;
        if (this.tryAttack(target)) {
            Vec3d delta = target.getPos().subtract(this.getPos());
            Vec3d push = (delta.lengthSquared() >= 1e-6 ? delta.normalize() : this.getRotationVec(1.0f)).multiply(0.95);
            target.addVelocity(push.x, 0.45, push.z);
            target.velocityModified = true;
            sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 1.4f, 0.9f);
        }
    }

    public boolean damageFromPart(DragonPartEntity part, DamageSource source, float incomingDamage, float armorPenetration, boolean alreadyArmorReduced) {
        if (!this.isAlive() || this.isRemoved() || this.getWorld().isClient
            || !Float.isFinite(incomingDamage) || incomingDamage <= 0.0f) {
            return false;
        }
        float finalDamage = incomingDamage;
        if (!alreadyArmorReduced) {
            // Avoid double armor reduction: super.damage() applies vanilla dragon armor unless source bypasses armor.
            boolean bypassesArmor = source.isIn(net.minecraft.registry.tag.DamageTypeTags.BYPASSES_ARMOR);
            if (bypassesArmor) {
                finalDamage = incomingDamage * part.getDamageMultiplier();
            } else {
                double baseArmor = Math.max(0.0, this.getAttributeValue(EntityAttributes.GENERIC_ARMOR));
                double ap = Float.isFinite(armorPenetration) ? Math.max(0.0, Math.min(1.0, armorPenetration)) : 0.0;
                double baseFactor = 1.0 - Math.min(0.75, baseArmor * 0.028);
                double partEffectiveArmor = Math.max(0.0, baseArmor * part.getArmorMultiplier() * (1.0 - ap));
                double partFactor = 1.0 - Math.min(0.75, partEffectiveArmor * 0.028);
                double armorRatio = baseFactor > 0.0 ? (partFactor / baseFactor) : 1.0;
                finalDamage = (float) (incomingDamage * part.getDamageMultiplier() * armorRatio);
            }
        }

        boolean isBallistic = source.isOf(ModDamageTypes.BALLISTIC);
        int prevRegen = this.timeUntilRegen;
        if (isBallistic) {
            this.timeUntilRegen = 0;
        }
        float beforeHp = this.getHealth();
        boolean applied = super.damage(source, finalDamage);
        if (!applied && isBallistic) {
            this.timeUntilRegen = prevRegen;
        }
        if (!applied) {
            return false;
        }

        if (part.getPartType().isWing() && this.groundedTicks <= 0) {
            float hpDelta = Math.max(0.0f, beforeHp - this.getHealth());
            this.wingDamageAccumulated += hpDelta;
            if (DragonPartMath.shouldKnockDown(this.wingDamageAccumulated, DragonPartMath.WING_KNOCKDOWN_THRESHOLD)) {
                this.groundedTicks = DragonPartMath.WING_KNOCKDOWN_TICKS;
                this.setDragonState(DragonState.GROUND_MELEE);
                this.setNoGravity(false);
                if (this.getWorld() instanceof ServerWorld sw) {
                    sw.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY() + 1.5, getZ(), 3, 2.0, 0.8, 2.0, 0.05);
                    sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 2.2f, 0.55f);
                }
                for (ServerPlayerEntity p : this.bossBar.getPlayers()) {
                    p.sendMessage(Text.translatable("message.iron_and_wyrm.dragon_knocked_down", this.getDisplayName()), true);
                }
            }
        }
        return true;
    }

    @Override
    protected void dropLoot(DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(damageSource, causedByPlayer);
        int looting = (damageSource.getAttacker() instanceof LivingEntity attacker)
            ? Math.max(0, EnchantmentHelper.getLooting(attacker))
            : 0;
        int scaleCount = 6 + this.random.nextInt(7) + this.random.nextInt(looting * 2 + 1);
        this.dropStack(new ItemStack(getScaleItem(), scaleCount));
        if (causedByPlayer || this.random.nextFloat() < 0.75f) {
            this.dropStack(new ItemStack(getHeartItem(), 1));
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
        discardParts();
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putByte("DragonState", getDragonState().getId());
        nbt.putInt("GroundedTicks", groundedTicks);
        nbt.putFloat("WingDamage", wingDamageAccumulated);
        nbt.putInt("StateTicks", stateTicks);
        nbt.putInt("MeleeCooldown", meleeCooldown);
        nbt.putInt("BreathCooldown", breathCooldown);
        nbt.putFloat("OrbitAngle", orbitAngle);
        nbt.putFloat("FlapPhase", flapPhase);
        if (homePos != null) {
            nbt.putLong("HomePos", homePos.asLong());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("DragonState")) {
            this.dataTracker.set(DRAGON_STATE, DragonState.fromId(nbt.getByte("DragonState")).getId());
        }
        this.groundedTicks = Math.max(0, nbt.getInt("GroundedTicks"));
        float wd = nbt.getFloat("WingDamage");
        this.wingDamageAccumulated = Float.isFinite(wd) ? Math.max(0.0f, wd) : 0.0f;
        this.stateTicks = Math.max(0, nbt.getInt("StateTicks"));
        this.meleeCooldown = Math.max(0, nbt.getInt("MeleeCooldown"));
        this.breathCooldown = Math.max(0, nbt.getInt("BreathCooldown"));
        float oa = nbt.getFloat("OrbitAngle");
        this.orbitAngle = Float.isFinite(oa) ? (oa % MathHelper.TAU) : 0.0f;
        float fp = nbt.getFloat("FlapPhase");
        this.flapPhase = Float.isFinite(fp) ? (fp % MathHelper.TAU) : 0.0f;
        if (nbt.contains("HomePos")) {
            this.homePos = BlockPos.fromLong(nbt.getLong("HomePos"));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ENDER_DRAGON_DEATH;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            DragonState ds = getDragonState();
            return switch (ds) {
                case PERCHED -> state.setAndContinue(ANIM_IDLE);
                case DIVE_BOMB -> state.setAndContinue(ANIM_DIVE);
                case BREATH_ATTACK -> state.setAndContinue(ANIM_BREATH);
                case GROUND_MELEE -> state.setAndContinue(ANIM_GROUND_MELEE);
                default -> state.setAndContinue(ANIM_FLY);
            };
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
