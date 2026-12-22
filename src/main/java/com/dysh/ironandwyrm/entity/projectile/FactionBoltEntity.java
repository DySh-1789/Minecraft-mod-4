package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity;
import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/**
 * Magic bolt fired by Elf Mages (arcane cyan/purple) and Orc Shamans (fiery hex).
 * Attributes owner, prevents friendly-fire against same/allied factions, and persists NBT cleanly.
 */
public class FactionBoltEntity extends ThrownEntity {
    public static final byte KIND_ARCANE = 0;
    public static final byte KIND_SHAMAN_HEX = 1;

    private static final TrackedData<Byte> KIND = DataTracker.registerData(FactionBoltEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final int MAX_AGE = 65;

    private float damage = 9.0f;

    public FactionBoltEntity(EntityType<? extends FactionBoltEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public FactionBoltEntity(World world, LivingEntity owner, byte kind, float damage) {
        super(ModEntities.FACTION_BOLT, owner, world);
        this.setNoGravity(true);
        this.dataTracker.set(KIND, kind);
        this.damage = damage;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, KIND_ARCANE);
    }

    public byte getKind() {
        return this.dataTracker.get(KIND);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putByte("BoltKind", getKind());
        nbt.putFloat("BoltDamage", damage);
        nbt.putInt("BoltAge", age);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("BoltKind")) {
            this.dataTracker.set(KIND, nbt.getByte("BoltKind"));
        }
        if (nbt.contains("BoltDamage")) {
            this.damage = nbt.getFloat("BoltDamage");
        }
        if (nbt.contains("BoltAge")) {
            this.age = nbt.getInt("BoltAge");
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            if (getKind() == KIND_ARCANE) {
                getWorld().addParticle(ParticleTypes.ENCHANT, getX(), getY(), getZ(), 0, 0.01, 0);
                getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
            } else {
                getWorld().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
                getWorld().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.01, 0);
            }
        } else if (this.age > MAX_AGE) {
            this.discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            Entity owner = getOwner();
            if (target == owner) {
                return;
            }
            if (owner instanceof AbstractFactionNpcEntity shooter && target instanceof AbstractFactionNpcEntity hitNpc) {
                FactionId sf = shooter.getFaction();
                FactionId tf = hitNpc.getFaction();
                if (!FactionDiplomacy.areEnemies(sf, tf)) {
                    return;
                }
            }
            if (target instanceof LivingEntity living) {
                if (living.damage(getDamageSources().indirectMagic(this, owner), damage)) {
                    if (getKind() == KIND_SHAMAN_HEX) {
                        living.setOnFireFor(3);
                        living.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0));
                    } else {
                        living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 0));
                    }
                }
            }
            impact();
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            impact();
        }
    }

    private void impact() {
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(getKind() == KIND_ARCANE ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.FLAME,
                getX(), getY(), getZ(), 10, 0.3, 0.3, 0.3, 0.08);
            sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.NEUTRAL, 0.6f,
                getKind() == KIND_ARCANE ? 1.5f : 0.85f);
        }
        this.discard();
    }
}
