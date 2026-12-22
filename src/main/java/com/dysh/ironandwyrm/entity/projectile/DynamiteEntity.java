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

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Thrown dynamite explosive (Tier 2).
 * Fixes M-3 (excludes owner, selects nearest DamageTargetPart per dragon), attributes breakBlock to owner, and validates NBT.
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
            fuse = Math.max(0, nbt.getInt("Fuse"));
        }
        if (nbt.contains("DynamiteAge")) {
            age = Math.max(0, nbt.getInt("DynamiteAge"));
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
                Entity breaker = getOwner() != null ? getOwner() : this;
                for (BlockPos p : BlockPos.iterate(center.add(-2, -1, -2), center.add(2, 2, 2))) {
                    if (p.getSquaredDistance(center) <= 4.0 && serverWorld.isChunkLoaded(p)) {
                        BlockState state = serverWorld.getBlockState(p);
                        if (!state.isAir() && !state.hasBlockEntity() && state.getHardness(serverWorld, p) >= 0.0f && state.getBlock().getBlastResistance() < 60.0f) {
                            serverWorld.breakBlock(p, serverWorld.random.nextFloat() < 0.4f, breaker);
                        }
                    }
                }
            }
            Box box = getBoundingBox().expand(4.0);
            float baseDmg = (float) (28.0 * ModConfig.get().firearmDamageMultiplier);
            Set<Entity> damaged = new HashSet<>();
            if (getOwner() != null) {
                damaged.add(getOwner());
            }
            Map<Entity, DamageTargetPart> bestParts = new HashMap<>();
            Map<Entity, Double> bestPartDist = new HashMap<>();
            Map<LivingEntity, Double> dragonCoreFallback = new HashMap<>();

            for (Entity e : serverWorld.getOtherEntities(this, box, ent -> ent instanceof LivingEntity || ent instanceof DamageTargetPart)) {
                double dist = e.distanceTo(this);
                if (dist > 4.0) continue;
                if (e instanceof DamageTargetPart part) {
                    Entity owner = part.getOwnerEntity();
                    if (owner == null || damaged.contains(owner)) continue;
                    double prev = bestPartDist.getOrDefault(owner, Double.MAX_VALUE);
                    if (dist < prev) {
                        bestPartDist.put(owner, dist);
                        bestParts.put(owner, part);
                    }
                } else if (e instanceof LivingEntity living && living.isAlive() && !damaged.contains(living)) {
                    if (living instanceof com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity dragon && dragon.hasActiveParts()) {
                        dragonCoreFallback.put(living, dist);
                        continue;
                    }
                    if (damaged.add(living)) {
                        float scale = (float) Math.max(0.2, 1.0 - (dist / 4.8));
                        living.damage(getDamageSources().explosion(this, getOwner()), baseDmg * scale);
                    }
                }
            }
            for (Map.Entry<Entity, DamageTargetPart> entry : bestParts.entrySet()) {
                if (damaged.add(entry.getKey())) {
                    double dist = bestPartDist.get(entry.getKey());
                    float scale = (float) Math.max(0.2, 1.0 - (dist / 4.8));
                    entry.getValue().applyPartDamage(getDamageSources().explosion(this, getOwner()), baseDmg * scale, 0.45f);
                }
            }
            for (Map.Entry<LivingEntity, Double> entry : dragonCoreFallback.entrySet()) {
                if (damaged.add(entry.getKey())) {
                    float scale = (float) Math.max(0.2, 1.0 - (entry.getValue() / 4.8));
                    entry.getKey().damage(getDamageSources().explosion(this, getOwner()), baseDmg * scale);
                }
            }
        }
        this.discard();
    }
}
