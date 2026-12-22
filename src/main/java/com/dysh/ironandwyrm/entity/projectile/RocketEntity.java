package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart;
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
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class RocketEntity extends ThrownEntity {
    private static final int MAX_AGE = 120;
    private float directDamage = 75.0f;

    public RocketEntity(EntityType<? extends RocketEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public RocketEntity(World world, LivingEntity owner, float directDamage) {
        super(ModEntities.ROCKET, owner, world);
        this.setNoGravity(true);
        this.directDamage = directDamage;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putFloat("DirectDamage", directDamage);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("DirectDamage")) {
            directDamage = nbt.getFloat("DirectDamage");
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY(), getZ(), 0, 0.01, 0);
            this.getWorld().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
        } else if (this.age > MAX_AGE) {
            detonate(null);
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            Entity ownerTarget = target;
            float dmg = (float) (directDamage * ModConfig.get().firearmDamageMultiplier);
            if (target instanceof DamageTargetPart part) {
                ownerTarget = part.getOwnerEntity();
                part.applyPartDamage(getDamageSources().explosion(this, getOwner()), dmg * part.getDamageMultiplier(), 0.85f);
            } else {
                target.damage(getDamageSources().explosion(this, getOwner()), dmg);
            }
            detonate(ownerTarget);
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            detonate(null);
        }
    }

    private void detonate(@Nullable Entity directHitOwner) {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            boolean breakBlocks = ModConfig.get().allowExplosiveBlockDestruction;
            if (breakBlocks) {
                serverWorld.createExplosion(this, getX(), getY(), getZ(), 3.5f, World.ExplosionSourceType.TNT);
            } else {
                serverWorld.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
                serverWorld.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 2.0f, 0.85f);
                Box blast = getBoundingBox().expand(5.5);
                float splash = (float) (directDamage * 0.65 * ModConfig.get().firearmDamageMultiplier);
                for (Entity e : serverWorld.getOtherEntities(this, blast, ent -> ent instanceof LivingEntity && ent != directHitOwner)) {
                    double dist = e.distanceTo(this);
                    if (dist <= 5.5) {
                        float scale = (float) Math.max(0.15, 1.0 - (dist / 6.5));
                        e.damage(getDamageSources().explosion(this, getOwner()), splash * scale);
                    }
                }
            }
        }
        this.discard();
    }
}
