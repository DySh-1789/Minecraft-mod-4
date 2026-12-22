package com.dysh.ironandwyrm.weapon.ballistics;

import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.network.packet.TracerEffectPacket;
import com.dysh.ironandwyrm.registry.ModDamageTypes;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.ShapeContext;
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
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Server-side hitscan raycaster with zero projectile entity overhead.
 * - Safe when shooter == null (uses ShapeContext.absent() for Auto-Turret shots)
 * - Uses bypasses_armor ballistic DamageType so armor/AP is applied exactly once
 * - Applies dragonBonus strictly to DamageTargetPart or entities in ModDamageTypes.DRAGONS tag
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
        float dragonBonusMultiplier,
        int pierceCount,
        int tracerColor
    ) {}

    public record ShotResult(boolean hitEntity, boolean criticalHit, Vec3d endPos) {}

    private record RayCandidate(Entity entity, @Nullable DamageTargetPart part, double distance, Vec3d hitPos) {}

    public static BlockHitResult raycastBlocks(ServerWorld world, Vec3d start, Vec3d end, @Nullable Entity shooter) {
        RaycastContext ctx = shooter != null
            ? new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, shooter)
            : new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, ShapeContext.absent());
        return world.raycast(ctx);
    }

    public static ShotResult fire(ServerWorld world, ShotRequest req) {
        if (req == null || req.origin() == null || req.direction() == null) {
            return new ShotResult(false, false, Vec3d.ZERO);
        }
        if (!Double.isFinite(req.origin().x) || !Double.isFinite(req.origin().y) || !Double.isFinite(req.origin().z)
            || !Double.isFinite(req.maxRange()) || req.maxRange() <= 0.0) {
            return new ShotResult(false, false, req.origin());
        }
        double lenSq = req.direction().lengthSquared();
        if (!Double.isFinite(lenSq) || lenSq < 1e-10) {
            return new ShotResult(false, false, req.origin());
        }
        double safeMaxRange = Math.min(512.0, req.maxRange());
        Vec3d dir = req.direction().normalize();
        Vec3d maxEnd = req.origin().add(dir.multiply(safeMaxRange));

        BlockHitResult blockHit = raycastBlocks(world, req.origin(), maxEnd, req.shooter());
        double maxDist = blockHit.getType() == HitResult.Type.BLOCK
            ? req.origin().distanceTo(blockHit.getPos())
            : safeMaxRange;
        Vec3d finalEnd = blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getPos() : maxEnd;

        Box searchBox = new Box(req.origin(), maxEnd).expand(2.5);
        List<Entity> potential = world.getOtherEntities(req.shooter(), searchBox, entity ->
            !entity.isSpectator()
                && entity.isAlive()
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

        DamageSource damageSource = ModDamageTypes.ballistic(world, req.shooter());
        float scaledBase = (float) (req.baseDamage() * ModConfig.get().firearmDamageMultiplier);

        for (RayCandidate candidate : candidates) {
            if (remainingHits <= 0) {
                break;
            }
            Entity targetOwner = candidate.part() != null ? candidate.part().getOwnerEntity() : candidate.entity();
            if (targetOwner == null || !targetOwner.isAlive() || targetOwner == req.shooter() || damagedOwners.contains(targetOwner)) {
                continue;
            }
            // Prevent NPC friendly-fire (e.g. Human guards hitting citizens or allied Elves)
            if (req.shooter() instanceof com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity shooterNpc
                && targetOwner instanceof com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity hitNpc
                && !com.dysh.ironandwyrm.faction.FactionDiplomacy.areEnemies(shooterNpc.getFaction(), hitNpc.getFaction())) {
                continue;
            }

            boolean hitIsCrit = false;
            boolean applied = false;

            if (candidate.part() != null) {
                DamageTargetPart part = candidate.part();
                double armor = (targetOwner instanceof LivingEntity living)
                    ? living.getAttributeValue(EntityAttributes.GENERIC_ARMOR) * part.getArmorMultiplier()
                    : 0.0;
                hitIsCrit = part.isWeakSpot();
                float bonus = targetOwner.getType().isIn(ModDamageTypes.DRAGONS) ? req.dragonBonusMultiplier() : 1.0f;
                float dmg = BallisticsMath.computePartDamage(
                    scaledBase,
                    candidate.distance(),
                    req.effectiveRange(),
                    req.maxRange(),
                    armor,
                    req.armorPenetration(),
                    part.getDamageMultiplier(),
                    bonus
                );
                if (targetOwner instanceof BallisticReactive reactive) {
                    dmg = Math.max(0.0f, reactive.modifyBallisticDamage(damageSource, dmg, req.armorPenetration()));
                }
                if (Float.isFinite(dmg) && dmg > 0.0f) {
                    applied = part.applyHitscanPartDamage(damageSource, dmg);
                }
                if (applied) {
                    if (targetOwner instanceof BallisticReactive reactive) {
                        reactive.onBallisticImpact(damageSource, dmg, req.armorPenetration());
                    }
                    if (hitIsCrit) {
                        world.playSound(null, targetOwner.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                            SoundCategory.PLAYERS, 0.45f, 1.95f);
                    }
                }
            } else if (candidate.entity() instanceof LivingEntity living) {
                double armor = living.getAttributeValue(EntityAttributes.GENERIC_ARMOR);
                hitIsCrit = candidate.hitPos().y >= living.getEyeY() - 0.18 && living.getHeight() >= 1.2f;
                float bonus = living.getType().isIn(ModDamageTypes.DRAGONS) ? req.dragonBonusMultiplier() : 1.0f;

                float dmg = BallisticsMath.computeEffectiveDamage(
                    scaledBase,
                    candidate.distance(),
                    req.effectiveRange(),
                    req.maxRange(),
                    armor,
                    req.armorPenetration(),
                    hitIsCrit,
                    req.headshotMultiplier(),
                    bonus
                );
                if (living instanceof BallisticReactive reactive) {
                    dmg = Math.max(0.0f, reactive.modifyBallisticDamage(damageSource, dmg, req.armorPenetration()));
                }
                if (Float.isFinite(dmg) && dmg > 0.0f) {
                    int prevRegen = living.timeUntilRegen;
                    living.timeUntilRegen = 0;
                    applied = living.damage(damageSource, dmg);
                    if (!applied) {
                        living.timeUntilRegen = prevRegen;
                    } else {
                        if (living instanceof BallisticReactive reactive) {
                            reactive.onBallisticImpact(damageSource, dmg, req.armorPenetration());
                        }
                        if (hitIsCrit) {
                            world.playSound(null, living.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                                SoundCategory.PLAYERS, 0.35f, 1.85f);
                        }
                    }
                }
            }

            if (applied) {
                damagedOwners.add(targetOwner);
                anyHit = true;
                if (hitIsCrit) anyCrit = true;
                remainingHits--;
                world.spawnParticles(ParticleTypes.CRIT,
                    candidate.hitPos().x, candidate.hitPos().y, candidate.hitPos().z,
                    hitIsCrit ? 6 : 2, 0.1, 0.1, 0.1, 0.08);
                if (remainingHits <= 0) {
                    finalEnd = candidate.hitPos();
                }
            }
        }

        boolean hitBlock = !anyHit && blockHit.getType() == HitResult.Type.BLOCK;
        if (hitBlock) {
            world.spawnParticles(ParticleTypes.SMOKE,
                finalEnd.x, finalEnd.y, finalEnd.z, 2, 0.04, 0.04, 0.04, 0.01);
        }

        TracerEffectPacket tracerPacket = new TracerEffectPacket(
            req.origin().x, req.origin().y, req.origin().z,
            finalEnd.x, finalEnd.y, finalEnd.z,
            req.tracerColor(),
            hitBlock
        );
        BlockPos originBlock = BlockPos.ofFloored(req.origin());
        Collection<ServerPlayerEntity> tracking = PlayerLookup.tracking(world, originBlock);
        boolean sentToShooter = false;
        for (ServerPlayerEntity player : tracking) {
            ServerPlayNetworking.send(player, tracerPacket);
            if (player == req.shooter()) {
                sentToShooter = true;
            }
        }
        if (req.shooter() instanceof ServerPlayerEntity sp && !sentToShooter) {
            ServerPlayNetworking.send(sp, tracerPacket);
        }

        return new ShotResult(anyHit, anyCrit, finalEnd);
    }
}
