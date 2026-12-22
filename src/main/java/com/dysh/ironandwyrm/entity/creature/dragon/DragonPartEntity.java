package com.dysh.ironandwyrm.entity.creature.dragon;

import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Non-persistent articulated hitbox entity belonging to an {@link AbstractDragonEntity}.
 * Registered with {@code disableSaving()} so parts are never orphaned or duplicated in region files.
 */
public class DragonPartEntity extends Entity implements DamageTargetPart {
    private static final TrackedData<Integer> OWNER_ID = DataTracker.registerData(DragonPartEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<String> PART_NAME = DataTracker.registerData(DragonPartEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Float> PART_WIDTH = DataTracker.registerData(DragonPartEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Float> PART_HEIGHT = DataTracker.registerData(DragonPartEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Boolean> BREATHING = DataTracker.registerData(DragonPartEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    @Nullable
    private AbstractDragonEntity owner;
    private DragonPartType partType = DragonPartType.BODY;

    public DragonPartEntity(EntityType<? extends DragonPartEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.intersectionChecked = true;
    }

    public DragonPartEntity(AbstractDragonEntity owner, DragonPartType partType) {
        this(ModEntities.DRAGON_PART, owner.getWorld());
        this.owner = owner;
        this.partType = partType;
        this.dataTracker.set(OWNER_ID, owner.getId());
        this.dataTracker.set(PART_NAME, partType.getPartName());
        this.dataTracker.set(PART_WIDTH, partType.getWidth());
        this.dataTracker.set(PART_HEIGHT, partType.getHeight());
        this.calculateDimensions();
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER_ID, -1);
        this.dataTracker.startTracking(PART_NAME, DragonPartType.BODY.getPartName());
        this.dataTracker.startTracking(PART_WIDTH, DragonPartType.BODY.getWidth());
        this.dataTracker.startTracking(PART_HEIGHT, DragonPartType.BODY.getHeight());
        this.dataTracker.startTracking(BREATHING, false);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (PART_NAME.equals(data)) {
            this.partType = DragonPartType.byName(this.dataTracker.get(PART_NAME));
        } else if (PART_WIDTH.equals(data) || PART_HEIGHT.equals(data)) {
            this.calculateDimensions();
        }
    }

    public void setBreathing(boolean breathing) {
        this.dataTracker.set(BREATHING, breathing);
    }

    public boolean isBreathing() {
        return this.dataTracker.get(BREATHING);
    }

    public DragonPartType getPartType() {
        return this.partType;
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        float w = Math.max(0.5f, this.dataTracker.get(PART_WIDTH));
        float h = Math.max(0.5f, this.dataTracker.get(PART_HEIGHT));
        return EntityDimensions.fixed(w, h);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient) {
            if (this.owner == null || !this.owner.isAlive() || this.owner.isRemoved()) {
                this.discard();
            }
        } else if (this.owner == null) {
            int id = this.dataTracker.get(OWNER_ID);
            if (id >= 0 && this.getWorld().getEntityById(id) instanceof AbstractDragonEntity dragon) {
                this.owner = dragon;
            }
        }
    }

    @Nullable
    @Override
    public Entity getOwnerEntity() {
        if (this.owner != null && !this.owner.isRemoved()) {
            return this.owner;
        }
        int id = this.dataTracker.get(OWNER_ID);
        if (id >= 0 && this.getWorld().getEntityById(id) instanceof AbstractDragonEntity dragon) {
            this.owner = dragon;
            return dragon;
        }
        return null;
    }

    @Override
    public String getPartName() {
        return this.partType.getPartName();
    }

    @Override
    public float getDamageMultiplier() {
        return DragonPartMath.computeEffectivePartMultiplier(this.partType, this.isBreathing());
    }

    @Override
    public float getArmorMultiplier() {
        return this.partType.getArmorMultiplier();
    }

    @Override
    public boolean isWeakSpot() {
        return this.partType.isWeakSpot();
    }

    @Override
    public boolean applyPartDamage(DamageSource source, float rawDamage, float armorPenetration) {
        AbstractDragonEntity dragon = (AbstractDragonEntity) getOwnerEntity();
        if (dragon == null || !dragon.isAlive() || source.getAttacker() == dragon) {
            return false;
        }
        return dragon.damageFromPart(this, source, rawDamage, armorPenetration, false);
    }

    @Override
    public boolean applyHitscanPartDamage(DamageSource source, float precomputedDamage) {
        AbstractDragonEntity dragon = (AbstractDragonEntity) getOwnerEntity();
        if (dragon == null || !dragon.isAlive() || source.getAttacker() == dragon) {
            return false;
        }
        return dragon.damageFromPart(this, source, precomputedDamage, 1.0f, true);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || this.getWorld().isClient) {
            return false;
        }
        return applyPartDamage(source, amount, 0.0f);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        Entity ownerEntity = getOwnerEntity();
        if (source.isIn(DamageTypeTags.IS_FALL) || (ownerEntity != null && source.getAttacker() == ownerEntity)) {
            return true;
        }
        if (ownerEntity != null && source.isOf(net.minecraft.entity.damage.DamageTypes.IN_WALL)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean isPartOf(Entity entity) {
        return this == entity || this.owner == entity;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
