package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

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
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY(), getZ(), 0, 0.01, 0);
            this.getWorld().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
        } else if (this.age > MAX_AGE) {
            detonate();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            float dmg = (float) (directDamage * ModConfig.get().firearmDamageMultiplier);
            if (target instanceof DamageTargetPart part) {
                part.applyPartDamage(getDamageSources().explosion(this, getOwner()), dmg * part.getDamageMultiplier(), 0.85f);
            } else {
                target.damage(getDamageSources().explosion(this, getOwner()), dmg);
            }
            detonate();
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            detonate();
        }
    }

    private void detonate() {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            boolean breakBlocks = ModConfig.get().allowExplosiveBlockDestruction
                && serverWorld.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);
            serverWorld.createExplosion(
                this,
                getX(), getY(), getZ(),
                breakBlocks ? 3.5f : 0.0f,
                breakBlocks ? World.ExplosionSourceType.TNT : World.ExplosionSourceType.NONE
            );
            if (!breakBlocks) {
                serverWorld.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
                serverWorld.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 2.0f, 0.85f);
                Box blast = getBoundingBox().expand(5.5);
                float splash = (float) (directDamage * 0.65 * ModConfig.get().firearmDamageMultiplier);
                for (Entity e : serverWorld.getOtherEntities(this, blast, ent -> ent instanceof LivingEntity)) {
                    double dist = e.distanceTo(this);
                    if (dist <= 5.5) {
                        float scale = (float) (1.0 - (dist / 6.5));
                        e.damage(getDamageSources().explosion(this, getOwner()), splash * scale);
                    }
                }
            }
        }
        this.discard();
    }
}
