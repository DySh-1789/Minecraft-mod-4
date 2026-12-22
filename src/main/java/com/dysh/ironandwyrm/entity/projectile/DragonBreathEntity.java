package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.block.entity.AutoTurretBlockEntity;
import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.entity.creature.dragon.DragonElement;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

/**
 * Elemental dragon breath projectile (Fire, Ice, or Storm/EMP).
 * Storm breath disables nearby Auto-Turrets and Arcane Exo-Armor shields via EMP hooks.
 */
public class DragonBreathEntity extends ThrownEntity {
    private static final TrackedData<Byte> ELEMENT = DataTracker.registerData(DragonBreathEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final int MAX_AGE = 65;

    private float damage = 14.0f;

    public DragonBreathEntity(EntityType<? extends DragonBreathEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public DragonBreathEntity(World world, LivingEntity owner, DragonElement element, float damage) {
        super(ModEntities.DRAGON_BREATH, owner, world);
        this.setNoGravity(true);
        this.dataTracker.set(ELEMENT, element.getId());
        this.damage = damage;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(ELEMENT, DragonElement.FIRE.getId());
    }

    public DragonElement getElement() {
        return DragonElement.fromId(this.dataTracker.get(ELEMENT));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putByte("Element", this.dataTracker.get(ELEMENT));
        nbt.putFloat("BreathDamage", damage);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Element")) {
            this.dataTracker.set(ELEMENT, nbt.getByte("Element"));
        }
        if (nbt.contains("BreathDamage")) {
            this.damage = nbt.getFloat("BreathDamage");
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            DragonElement el = getElement();
            if (el == DragonElement.FIRE) {
                getWorld().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
                getWorld().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.02, 0);
            } else if (el == DragonElement.ICE) {
                getWorld().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
                getWorld().addParticle(ParticleTypes.CLOUD, getX(), getY(), getZ(), 0, 0.01, 0);
            } else {
                getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
                getWorld().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
            }
        } else if (this.age > MAX_AGE) {
            impact();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            if (target != getOwner() && !target.isPartOf(getOwner())) {
                if (target instanceof LivingEntity living) {
                    applyElementEffect(living, damage);
                }
                impact();
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            impact();
        }
    }

    private void applyElementEffect(LivingEntity target, float amount) {
        DragonElement el = getElement();
        if (el == DragonElement.FIRE) {
            target.damage(getDamageSources().onFire(), amount);
            target.setOnFireFor(5);
        } else if (el == DragonElement.ICE) {
            target.damage(getDamageSources().freeze(), amount);
            target.setFrozenTicks(Math.min(260, target.getFrozenTicks() + 120));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 90, 1));
        } else {
            target.damage(getDamageSources().lightningBolt(), amount);
            if (target instanceof PlayerEntity player) {
                ArcaneExoArmorItem.applyEmp(player, 120);
            }
        }
    }

    private void impact() {
        if (this.getWorld() instanceof ServerWorld sw) {
            DragonElement el = getElement();
            Box aoe = getBoundingBox().expand(3.2);
            for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, aoe, ent -> ent.isAlive() && ent != getOwner())) {
                if (e.squaredDistanceTo(this) <= 10.24) {
                    applyElementEffect(e, damage * 0.65f);
                }
            }
            BlockPos center = getBlockPos();
            boolean grief = ModConfig.get().allowDragonBlockDestruction && sw.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);

            if (el == DragonElement.FIRE) {
                sw.spawnParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 18, 0.7, 0.4, 0.7, 0.08);
                sw.playSound(null, center, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.HOSTILE, 0.9f, 0.8f);
                if (grief) {
                    if (sw.getBlockState(center).isAir() && sw.getBlockState(center.down()).isOpaque()) {
                        sw.setBlockState(center, Blocks.FIRE.getDefaultState());
                    }
                }
            } else if (el == DragonElement.ICE) {
                sw.spawnParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 20, 0.8, 0.5, 0.8, 0.06);
                sw.playSound(null, center, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.HOSTILE, 0.8f, 1.4f);
                if (grief) {
                    if (sw.getBlockState(center).isAir() && sw.getBlockState(center.down()).isOpaque()) {
                        sw.setBlockState(center, Blocks.SNOW.getDefaultState());
                    }
                }
            } else {
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 24, 1.0, 0.8, 1.0, 0.16);
                sw.playSound(null, center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 0.7f, 1.5f);
                // EMP disables Auto-Turrets within 10 blocks of breath impact
                for (BlockPos p : BlockPos.iterate(center.add(-8, -4, -8), center.add(8, 4, 8))) {
                    BlockEntity be = sw.getBlockEntity(p);
                    if (be instanceof AutoTurretBlockEntity turret) {
                        turret.applyEmp(120);
                    }
                }
            }
        }
        this.discard();
    }
}
