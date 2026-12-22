package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.Set;

/**
 * Thrown dynamite explosive (Tier 2).
 * Fixes M-15 (applies firearmDamageMultiplier, avoids double-hit via blast-safe block breaking),
 * supports multi-part dragon splash, and persists age in NBT.
 */
public class DynamiteEntity extends ThrownEntity {
    private int fuse = 40;

    public DynamiteEntity(EntityType<? extends DynamiteEntity> type, World world) {
        super(type, world);
    }

    public DynamiteEntity(World world, LivingEntity owner) {
        super(ModEntities.DYNAMITE, owner, world);
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Fuse", fuse);
        nbt.putInt("DynamiteAge", age);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Fuse")) {
            fuse = nbt.getInt("Fuse");
        }
        if (nbt.contains("DynamiteAge")) {
            age = nbt.getInt("DynamiteAge");
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.1, getZ(), 0, 0.02, 0);
        } else {
            fuse--;
            if (fuse <= 0) {
                explode();
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient) {
            this.setVelocity(this.getVelocity().multiply(0.25, -0.15, 0.25));
            this.fuse = Math.min(this.fuse, 12);
        }
    }

    private void explode() {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 4, 0.4, 0.4, 0.4, 0.02);
            serverWorld.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.5f, 1.0f);
            if (ModConfig.get().allowExplosiveBlockDestruction) {
                BlockPos center = getBlockPos();
                for (BlockPos p : BlockPos.iterate(center.add(-2, -1, -2), center.add(2, 2, 2))) {
                    if (p.getSquaredDistance(center) <= 4.0 && serverWorld.isChunkLoaded(p)) {
                        BlockState state = serverWorld.getBlockState(p);
                        if (!state.isAir() && !state.hasBlockEntity() && state.getBlock().getBlastResistance() < 60.0f) {
                            serverWorld.breakBlock(p, serverWorld.random.nextFloat() < 0.4f, this);
                        }
                    }
                }
            }
            Box box = getBoundingBox().expand(4.0);
            float baseDmg = (float) (28.0 * ModConfig.get().firearmDamageMultiplier);
            Set<Entity> damaged = new HashSet<>();
            for (Entity e : serverWorld.getOtherEntities(this, box, ent -> ent instanceof LivingEntity || ent instanceof DamageTargetPart)) {
                double dist = e.distanceTo(this);
                if (dist > 4.0) continue;
                float scale = (float) Math.max(0.2, 1.0 - (dist / 4.8));
                if (e instanceof DamageTargetPart part) {
                    Entity owner = part.getOwnerEntity();
                    if (owner != null && damaged.add(owner)) {
                        part.applyPartDamage(getDamageSources().explosion(this, getOwner()), baseDmg * scale, 0.45f);
                    }
                } else if (e instanceof LivingEntity living && living.isAlive() && damaged.add(living)) {
                    living.damage(getDamageSources().explosion(this, getOwner()), baseDmg * scale);
                }
            }
        }
        this.discard();
    }
}
