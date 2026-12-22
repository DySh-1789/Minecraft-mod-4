package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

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
            boolean breakBlocks = ModConfig.get().allowExplosiveBlockDestruction
                && serverWorld.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);
            serverWorld.createExplosion(
                this, getX(), getY(), getZ(),
                breakBlocks ? 2.6f : 0.0f,
                breakBlocks ? World.ExplosionSourceType.TNT : World.ExplosionSourceType.NONE
            );
            if (!breakBlocks) {
                serverWorld.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 4, 0.4, 0.4, 0.4, 0.02);
                serverWorld.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.5f, 1.0f);
                Box box = getBoundingBox().expand(4.0);
                for (Entity e : serverWorld.getOtherEntities(this, box, ent -> ent instanceof LivingEntity)) {
                    e.damage(getDamageSources().explosion(this, getOwner()), 28.0f);
                }
            }
        }
        this.discard();
    }
}
