package com.dysh.ironandwyrm.weapon.ballistics;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.network.packet.TracerEffectPacket;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Server-side hitscan raycaster with zero projectile entity overhead.
 * Checks blocks, vanilla living entities, and multi-part DamageTargetPart hitboxes (Stage 4 Dragons).
 * Dispatches compact S2C TracerEffectPacket to tracking players for client-side visuals.
 */
public final class HitscanBallistics {
    private HitscanBallistics() {
    }

    public record ShotRequest(
        Vec3d origin,
        Vec3d direction,
        @Nullable Entity shooter,
        float baseDamage,
        double effectiveRange,
        double maxRange,
        float armorPenetration,
        float headshotMultiplier,
        float bonusMultiplier,
        int pierceCount,
        int tracerColor
    ) {}

    public record ShotResult(boolean hitEntity, boolean criticalHit, Vec3d endPos) {}

    private record RayCandidate(Entity entity, @Nullable DamageTargetPart part, double distance, Vec3d hitPos) {}

    public static ShotResult fire(ServerWorld world, ShotRequest req) {
        Vec3d dir = req.direction().normalize();
        Vec3d maxEnd = req.origin().add(dir.multiply(req.maxRange()));

        BlockHitResult blockHit = world.raycast(new RaycastContext(
            req.origin(),
            maxEnd,
            RaycastContext.ShapeType.COLLIDER,
            RaycastContext.FluidHandling.NONE,
            req.shooter()
        ));

        double maxDist = blockHit.getType() == HitResult.Type.BLOCK
            ? req.origin().distanceTo(blockHit.getPos())
            : req.maxRange();
        Vec3d finalEnd = blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getPos() : maxEnd;

        Box searchBox = new Box(req.origin(), maxEnd).expand(2.5);
        List<Entity> potential = world.getOtherEntities(req.shooter(), searchBox, entity ->
            !entity.isSpectator()
                && entity.canHit()
                && (entity instanceof LivingEntity || entity instanceof DamageTargetPart)
        );

        List<RayCandidate> candidates = new ArrayList<>();
        for (Entity entity : potential) {
            Box box = entity.getBoundingBox().expand(0.12);
            double t = BallisticsMath.intersectRayAabb(
                req.origin().x, req.origin().y, req.origin().z,
                dir.x, dir.y, dir.z,
                maxDist,
                box.minX, box.minY, box.minZ,
                box.maxX, box.maxY, box.maxZ
            );
            if (t >= 0.0) {
                DamageTargetPart part = (entity instanceof DamageTargetPart p) ? p : null;
                candidates.add(new RayCandidate(entity, part, t, req.origin().add(dir.multiply(t))));
            }
        }
        candidates.sort(Comparator.comparingDouble(RayCandidate::distance));

        boolean anyHit = false;
        boolean anyCrit = false;
        int remainingHits = Math.max(1, req.pierceCount());
        Set<Entity> damagedOwners = new HashSet<>();

        DamageSource damageSource = createDamageSource(world, req.shooter());
        float scaledBase = (float) (req.baseDamage() * ModConfig.get().firearmDamageMultiplier);

        for (RayCandidate candidate : candidates) {
            if (remainingHits <= 0) {
                break;
            }
            Entity targetOwner = candidate.part() != null ? candidate.part().getOwnerEntity() : candidate.entity();
            if (targetOwner == null || targetOwner == req.shooter() || !damagedOwners.add(targetOwner)) {
                continue;
            }

            anyHit = true;
            remainingHits--;

            boolean applied;
            if (candidate.part() != null) {
                DamageTargetPart part = candidate.part();
                double armor = (targetOwner instanceof LivingEntity living)
                    ? living.getArmor() * part.getArmorMultiplier()
                    : 0.0;
                boolean weak = part.isWeakSpot();
                if (weak) anyCrit = true;

                float dmg = BallisticsMath.computeEffectiveDamage(
                    scaledBase,
                    candidate.distance(),
                    req.effectiveRange(),
                    req.maxRange(),
                    armor,
                    req.armorPenetration(),
                    weak,
                    part.getDamageMultiplier(),
                    req.bonusMultiplier()
                );
                applied = part.applyPartDamage(damageSource, dmg, req.armorPenetration());
            } else if (candidate.entity() instanceof LivingEntity living) {
                double armor = living.getAttributeValue(EntityAttributes.GENERIC_ARMOR);
                boolean headshot = candidate.hitPos().y >= living.getEyeY() - 0.18
                    && living.getHeight() >= 1.2f;
                if (headshot) anyCrit = true;

                float dmg = BallisticsMath.computeEffectiveDamage(
                    scaledBase,
                    candidate.distance(),
                    req.effectiveRange(),
                    req.maxRange(),
                    armor,
                    req.armorPenetration(),
                    headshot,
                    req.headshotMultiplier(),
                    req.bonusMultiplier()
                );
                living.timeUntilRegen = 0;
                applied = living.damage(damageSource, dmg);
                if (applied && headshot) {
                    world.playSound(null, living.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                        SoundCategory.PLAYERS, 0.35f, 1.85f);
                }
            } else {
                applied = false;
            }

            if (applied) {
                world.spawnParticles(ParticleTypes.CRIT,
                    candidate.hitPos().x, candidate.hitPos().y, candidate.hitPos().z,
                    anyCrit ? 6 : 2, 0.1, 0.1, 0.1, 0.08);
            }

            if (remainingHits <= 0) {
                finalEnd = candidate.hitPos();
            }
        }

        boolean hitBlock = !anyHit && blockHit.getType() == HitResult.Type.BLOCK;
        if (hitBlock) {
            world.spawnParticles(ParticleTypes.SMOKE,
                finalEnd.x, finalEnd.y, finalEnd.z, 2, 0.04, 0.04, 0.04, 0.01);
        }

        // Send compact tracer effect packet to all nearby tracking players
        TracerEffectPacket tracerPacket = new TracerEffectPacket(
            req.origin().x, req.origin().y, req.origin().z,
            finalEnd.x, finalEnd.y, finalEnd.z,
            req.tracerColor(),
            hitBlock
        );
        BlockPos originBlock = BlockPos.ofFloored(req.origin());
        for (ServerPlayerEntity tracking : PlayerLookup.tracking(world, originBlock)) {
            ServerPlayNetworking.send(tracking, tracerPacket);
        }
        if (req.shooter() instanceof ServerPlayerEntity sp && !PlayerLookup.tracking(world, originBlock).contains(sp)) {
            ServerPlayNetworking.send(sp, tracerPacket);
        }

        return new ShotResult(anyHit, anyCrit, finalEnd);
    }

    private static DamageSource createDamageSource(ServerWorld world, @Nullable Entity shooter) {
        if (shooter instanceof ServerPlayerEntity player) {
            return world.getDamageSources().playerAttack(player);
        }
        if (shooter instanceof LivingEntity living) {
            return world.getDamageSources().mobAttack(living);
        }
        return world.getDamageSources().generic();
    }
}
