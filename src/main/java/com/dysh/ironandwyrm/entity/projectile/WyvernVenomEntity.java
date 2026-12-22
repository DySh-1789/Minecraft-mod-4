package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.entity.creature.WyvernEntity;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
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
 * Venom spit projectile used by Wyverns.
 * Fixes M-14 (poison only if damage succeeds), M-16 (no friendly-fire on wyverns), and Age NBT.
 */
public class WyvernVenomEntity extends ThrownEntity {
    private static final int MAX_AGE = 70;
    private float damage = 8.0f;

    public WyvernVenomEntity(EntityType<? extends WyvernVenomEntity> type, World world) {
        super(type, world);
    }

    public WyvernVenomEntity(World world, LivingEntity owner, float damage) {
        super(ModEntities.WYVERN_VENOM, owner, world);
        this.damage = damage;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected float getGravity() {
        return 0.02f;
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putFloat("VenomDamage", damage);
        nbt.putInt("VenomAge", age);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("VenomDamage")) {
            float d = nbt.getFloat("VenomDamage");
            if (Float.isFinite(d) && d >= 0.0f) damage = d;
        }
        if (nbt.contains("VenomAge")) {
            age = Math.max(0, nbt.getInt("VenomAge"));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.ITEM_SLIME, getX(), getY(), getZ(), 0, 0, 0);
        } else if (this.age > MAX_AGE) {
            this.discard();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            if (target != getOwner() && !(target instanceof WyvernEntity)) {
                if (target instanceof LivingEntity living) {
                    if (living.damage(getDamageSources().mobProjectile(this, getOwner() instanceof LivingEntity l ? l : null), damage)) {
                        living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 120, 1));
                    }
                }
                splash();
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            splash();
        }
    }

    private void splash() {
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.ITEM_SLIME, getX(), getY(), getZ(), 12, 0.4, 0.3, 0.4, 0.08);
            sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_LLAMA_SPIT, SoundCategory.HOSTILE, 0.9f, 0.7f);
        }
        this.discard();
    }
}
