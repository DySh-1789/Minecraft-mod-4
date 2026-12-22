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
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Rocket projectile (RPG).
 * Fixes H-4 (part armor & AP), H-8 (no double damage when block destruction enabled),
 * H-9 (splash includes multi-part dragons deduplicated by owner), and M-15 (owner excluded from splash).
 */
public class RocketEntity extends ThrownEntity {
    private static final int MAX_AGE = 120;
    private static final double BLAST_RADIUS = 5.5;
    private float directDamage = 75.0f;
    private float dragonBonus = 1.35f;

    public RocketEntity(EntityType<? extends RocketEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public RocketEntity(World world, LivingEntity owner, float directDamage) {
        this(world, owner, directDamage, 1.35f);
    }

    public RocketEntity(World world, LivingEntity owner, float directDamage, float dragonBonus) {
        super(ModEntities.ROCKET, owner, world);
        this.setNoGravity(true);
        this.directDamage = directDamage;
        this.dragonBonus = dragonBonus;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putFloat("DirectDamage", directDamage);
        nbt.putFloat("DragonBonus", dragonBonus);
        nbt.putInt("RocketAge", age);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("DirectDamage")) {
            float d = nbt.getFloat("DirectDamage");
            if (Float.isFinite(d) && d >= 0.0f) directDamage = d;
        }
        if (nbt.contains("DragonBonus")) {
            float b = nbt.getFloat("DragonBonus");
            if (Float.isFinite(b) && b >= 0.0f) dragonBonus = b;
        }
        if (nbt.contains("RocketAge")) {
            age = Math.max(0, nbt.getInt("RocketAge"));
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

    private float applyDragonBonus(Entity target, float baseDmg) {
        return target.getType().isIn(com.dysh.ironandwyrm.registry.ModDamageTypes.DRAGONS) ? baseDmg * dragonBonus : baseDmg;
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            Entity shooter = getOwner();
            if (shooter != null && (target == shooter || target.isPartOf(shooter))) {
                return;
            }
            Entity ownerTarget = target;
            float dmg = (float) (directDamage * ModConfig.get().firearmDamageMultiplier);
            if (target instanceof DamageTargetPart part) {
                ownerTarget = part.getOwnerEntity();
                float finalDmg = ownerTarget != null ? applyDragonBonus(ownerTarget, dmg) : dmg;
                part.applyPartDamage(getDamageSources().explosion(this, shooter), finalDmg, 0.85f);
            } else {
                target.damage(getDamageSources().explosion(this, shooter), applyDragonBonus(target, dmg));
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
            serverWorld.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
            serverWorld.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 2.0f, 0.85f);

            if (ModConfig.get().allowExplosiveBlockDestruction) {
                BlockPos center = getBlockPos();
                Entity breaker = getOwner() != null ? getOwner() : this;
                for (BlockPos p : BlockPos.iterate(center.add(-2, -2, -2), center.add(2, 2, 2))) {
                    if (p.getSquaredDistance(center) <= 6.25 && serverWorld.isChunkLoaded(p)) {
                        BlockState state = serverWorld.getBlockState(p);
                        if (!state.isAir() && !state.hasBlockEntity() && state.getHardness(serverWorld, p) >= 0.0f && state.getBlock().getBlastResistance() < 100.0f) {
                            serverWorld.breakBlock(p, serverWorld.random.nextFloat() < 0.35f, breaker);
                        }
                    }
                }
            }

            // Single deterministic splash pass covering both LivingEntity and DamageTargetPart (deduplicated by owner)
            Box blast = getBoundingBox().expand(BLAST_RADIUS);
            float splash = (float) (directDamage * 0.65 * ModConfig.get().firearmDamageMultiplier);
            Set<Entity> damagedOwners = new HashSet<>();
            if (directHitOwner != null) {
                damagedOwners.add(directHitOwner);
            }
            if (getOwner() != null) {
                damagedOwners.add(getOwner());
            }

            Map<Entity, DamageTargetPart> bestParts = new HashMap<>();
            Map<Entity, Double> bestPartDist = new HashMap<>();
            Map<LivingEntity, Double> dragonCoreFallback = new HashMap<>();
            for (Entity e : serverWorld.getOtherEntities(this, blast, ent -> ent instanceof LivingEntity || ent instanceof DamageTargetPart)) {
                double dist = e.distanceTo(this);
                if (dist > BLAST_RADIUS) {
                    continue;
                }
                if (e instanceof DamageTargetPart part) {
                    Entity owner = part.getOwnerEntity();
                    if (owner == null || damagedOwners.contains(owner)) {
                        continue;
                    }
                    double prevDist = bestPartDist.getOrDefault(owner, Double.MAX_VALUE);
                    if (dist < prevDist) {
                        bestPartDist.put(owner, dist);
                        bestParts.put(owner, part);
                    }
                } else if (e instanceof LivingEntity living && living.isAlive() && !damagedOwners.contains(living)) {
                    if (living instanceof com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity dragon && dragon.hasActiveParts()) {
                        dragonCoreFallback.put(living, dist);
                        continue;
                    }
                    float scale = (float) Math.max(0.15, 1.0 - (dist / 6.5));
                    living.damage(getDamageSources().explosion(this, getOwner()), applyDragonBonus(living, splash * scale));
                    damagedOwners.add(living);
                }
            }
            for (Map.Entry<Entity, DamageTargetPart> entry : bestParts.entrySet()) {
                if (damagedOwners.add(entry.getKey())) {
                    double dist = bestPartDist.get(entry.getKey());
                    float scale = (float) Math.max(0.15, 1.0 - (dist / 6.5));
                    entry.getValue().applyPartDamage(getDamageSources().explosion(this, getOwner()),
                        applyDragonBonus(entry.getKey(), splash * scale), 0.85f);
                }
            }
            for (Map.Entry<LivingEntity, Double> entry : dragonCoreFallback.entrySet()) {
                if (damagedOwners.add(entry.getKey())) {
                    float scale = (float) Math.max(0.15, 1.0 - (entry.getValue() / 6.5));
                    entry.getKey().damage(getDamageSources().explosion(this, getOwner()),
                        applyDragonBonus(entry.getKey(), splash * scale));
                }
            }
        }
        this.discard();
    }
}
