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
import net.minecraft.world.World;

public class PlasmaBoltEntity extends ThrownEntity {
    private static final int MAX_AGE = 90;
    private float damage = 58.0f;

    public PlasmaBoltEntity(EntityType<? extends PlasmaBoltEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public PlasmaBoltEntity(World world, LivingEntity owner, float damage) {
        super(ModEntities.PLASMA_BOLT, owner, world);
        this.setNoGravity(true);
        this.damage = damage;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.getWorld().addParticle(ParticleTypes.PORTAL, getX(), getY(), getZ(), 0, 0, 0);
            this.getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
        } else if (this.age > MAX_AGE) {
            burst();
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            float dmg = (float) (damage * ModConfig.get().firearmDamageMultiplier);
            if (target instanceof DamageTargetPart part) {
                part.applyPartDamage(getDamageSources().magic(), dmg * part.getDamageMultiplier(), 0.85f);
                if (part.getOwnerEntity() != null) {
                    part.getOwnerEntity().setOnFireFor(5);
                }
            } else {
                target.damage(getDamageSources().magic(), dmg);
                target.setOnFireFor(5);
            }
            burst();
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            burst();
        }
    }

    private void burst() {
        if (this.getWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.DRAGON_BREATH, getX(), getY(), getZ(), 24, 0.8, 0.8, 0.8, 0.05);
            serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 18, 0.6, 0.6, 0.6, 0.15);
            serverWorld.playSound(null, getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.PLAYERS, 1.4f, 0.7f);
            float aoeDmg = (float) (damage * 0.5 * ModConfig.get().firearmDamageMultiplier);
            Box box = getBoundingBox().expand(4.0);
            for (Entity e : serverWorld.getOtherEntities(this, box, ent -> ent instanceof LivingEntity && ent != getOwner())) {
                e.damage(getDamageSources().magic(), aoeDmg);
                e.setOnFireFor(4);
            }
        }
        this.discard();
    }
}
