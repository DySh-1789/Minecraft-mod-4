package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.entity.creature.MountainTrollEntity;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Heavy gravity-affected stone projectile thrown by Mountain Trolls.
 * Fixes M-16 (no friendly-fire on fellow trolls, distance falloff on splash) and Age NBT.
 */
public class TrollBoulderEntity extends ThrownEntity {
    private static final int MAX_AGE = 120;
    private float damage = 16.0f;

    public TrollBoulderEntity(EntityType<? extends TrollBoulderEntity> type, World world) {
        super(type, world);
    }

    public TrollBoulderEntity(World world, LivingEntity owner, float damage) {
        super(ModEntities.TROLL_BOULDER, owner, world);
        this.damage = damage;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected float getGravity() {
        return 0.045f;
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putFloat("BoulderDamage", damage);
        nbt.putInt("BoulderAge", age);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("BoulderDamage")) {
            float d = nbt.getFloat("BoulderDamage");
            if (Float.isFinite(d) && d >= 0.0f) damage = d;
        }
        if (nbt.contains("BoulderAge")) {
            age = Math.max(0, nbt.getInt("BoulderAge"));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.CLOUD, getX(), getY(), getZ(), 0, 0.01, 0);
        } else if (this.age > MAX_AGE) {
            shatter(null);
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            if (target != getOwner() && !(target instanceof MountainTrollEntity)) {
                if (target.damage(getDamageSources().thrown(this, getOwner()), damage)) {
                    Vec3d knock = this.getVelocity().normalize().multiply(0.95);
                    target.addVelocity(knock.x, 0.35, knock.z);
                    target.velocityModified = true;
                }
                shatter(target);
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            shatter(null);
        }
    }

    private void shatter(Entity directTarget) {
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 2, 0.3, 0.3, 0.3, 0.02);
            sw.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 10, 0.5, 0.4, 0.5, 0.05);
            sw.playSound(null, getBlockPos(), SoundEvents.BLOCK_STONE_BREAK, SoundCategory.HOSTILE, 1.4f, 0.65f);
            Box splash = getBoundingBox().expand(2.5);
            for (LivingEntity e : sw.getEntitiesByClass(LivingEntity.class, splash,
                ent -> ent.isAlive() && ent != getOwner() && ent != directTarget && !(ent instanceof MountainTrollEntity))) {
                double dist = e.distanceTo(this);
                if (dist <= 2.5) {
                    float scale = (float) Math.max(0.25, 1.0 - (dist / 3.0));
                    e.damage(getDamageSources().thrown(this, getOwner()), damage * 0.45f * scale);
                }
            }
        }
        this.discard();
    }
}
