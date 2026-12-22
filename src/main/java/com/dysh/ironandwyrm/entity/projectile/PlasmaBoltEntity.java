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

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Plasma Bolt projectile (Wyrm Plasma Cannon).
 * Fixes H-4 (part armor & AP), H-9 (multi-part AoE splash), M-14 (ignite only on successful damage), and Age NBT.
 */
public class PlasmaBoltEntity extends ThrownEntity {
    private static final int MAX_AGE = 90;
    private static final double BLAST_RADIUS = 4.0;
    private float damage = 58.0f;
    private float dragonBonus = 1.35f;

    public PlasmaBoltEntity(EntityType<? extends PlasmaBoltEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public PlasmaBoltEntity(World world, LivingEntity owner, float damage) {
        this(world, owner, damage, 1.35f);
    }

    public PlasmaBoltEntity(World world, LivingEntity owner, float damage, float dragonBonus) {
        super(ModEntities.PLASMA_BOLT, owner, world);
        this.setNoGravity(true);
        this.damage = damage;
        this.dragonBonus = dragonBonus;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putFloat("PlasmaDamage", damage);
        nbt.putFloat("DragonBonus", dragonBonus);
        nbt.putInt("PlasmaAge", age);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("PlasmaDamage")) {
            float d = nbt.getFloat("PlasmaDamage");
            if (Float.isFinite(d) && d >= 0.0f) damage = d;
        }
        if (nbt.contains("DragonBonus")) {
            float b = nbt.getFloat("DragonBonus");
            if (Float.isFinite(b) && b >= 0.0f) dragonBonus = b;
        }
        if (nbt.contains("PlasmaAge")) {
            age = Math.max(0, nbt.getInt("PlasmaAge"));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.PORTAL, getX(), getY(), getZ(), 0, 0, 0);
            this.getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
        } else if (this.age > MAX_AGE) {
            burst(null);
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
            float dmg = (float) (damage * ModConfig.get().firearmDamageMultiplier);
            if (target instanceof DamageTargetPart part) {
                ownerTarget = part.getOwnerEntity();
                float finalDmg = ownerTarget != null ? applyDragonBonus(ownerTarget, dmg) : dmg;
                if (part.applyPartDamage(getDamageSources().indirectMagic(this, shooter), finalDmg, 0.80f) && ownerTarget != null) {
                    ownerTarget.setOnFireFor(5);
                }
            } else {
                if (target.damage(getDamageSources().indirectMagic(this, shooter), applyDragonBonus(target, dmg))) {
                    target.setOnFireFor(5);
                }
            }
            burst(ownerTarget);
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            burst(null);
        }
    }

    private void burst(@Nullable Entity directHitOwner) {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.DRAGON_BREATH, getX(), getY(), getZ(), 24, 0.8, 0.8, 0.8, 0.05);
            serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 18, 0.6, 0.6, 0.6, 0.15);
            serverWorld.playSound(null, getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.PLAYERS, 1.4f, 0.7f);
            float aoeDmg = (float) (damage * 0.5 * ModConfig.get().firearmDamageMultiplier);
            Box box = getBoundingBox().expand(BLAST_RADIUS);

            Set<Entity> damagedOwners = new HashSet<>();
            if (directHitOwner != null) damagedOwners.add(directHitOwner);
            if (getOwner() != null) damagedOwners.add(getOwner());

            Map<Entity, DamageTargetPart> bestParts = new HashMap<>();
            Map<Entity, Double> bestPartDist = new HashMap<>();
            Map<LivingEntity, Double> dragonCoreFallback = new HashMap<>();

            for (Entity e : serverWorld.getOtherEntities(this, box, ent -> ent instanceof LivingEntity || ent instanceof DamageTargetPart)) {
                double dist = e.distanceTo(this);
                if (dist > BLAST_RADIUS) continue;
                if (e instanceof DamageTargetPart part) {
                    Entity owner = part.getOwnerEntity();
                    if (owner == null || damagedOwners.contains(owner)) continue;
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
                    float scale = (float) Math.max(0.25, 1.0 - (dist / 5.0));
                    if (living.damage(getDamageSources().indirectMagic(this, getOwner()), applyDragonBonus(living, aoeDmg * scale))) {
                        living.setOnFireFor(4);
                    }
                    damagedOwners.add(living);
                }
            }
            for (Map.Entry<Entity, DamageTargetPart> entry : bestParts.entrySet()) {
                if (damagedOwners.add(entry.getKey())) {
                    double dist = bestPartDist.get(entry.getKey());
                    float scale = (float) Math.max(0.25, 1.0 - (dist / 5.0));
                    if (entry.getValue().applyPartDamage(getDamageSources().indirectMagic(this, getOwner()),
                        applyDragonBonus(entry.getKey(), aoeDmg * scale), 0.80f)) {
                        entry.getKey().setOnFireFor(4);
                    }
                }
            }
            for (Map.Entry<LivingEntity, Double> entry : dragonCoreFallback.entrySet()) {
                if (damagedOwners.add(entry.getKey())) {
                    float scale = (float) Math.max(0.25, 1.0 - (entry.getValue() / 5.0));
                    if (entry.getKey().damage(getDamageSources().indirectMagic(this, getOwner()),
                        applyDragonBonus(entry.getKey(), aoeDmg * scale))) {
                        entry.getKey().setOnFireFor(4);
                    }
                }
            }
        }
        this.discard();
    }
}
