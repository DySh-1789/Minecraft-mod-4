package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.weapon.AmmoType;
import com.dysh.ironandwyrm.weapon.ballistics.HitscanBallistics;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Human Guard / Musketeer: defends settlements using server-side HitscanBallistics
 * with visual tracer packets (zero BulletEntity spam!).
 */
public class HumanGuardEntity extends AbstractFactionNpcEntity implements RangedAttackMob {
    public HumanGuardEntity(EntityType<? extends HumanGuardEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(56.0, 6.0, 7.0, 0.28);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.HUMANS;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(2, new ProjectileAttackGoal(this, 0.95, 36, 24.0f));
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        if (!(this.getWorld() instanceof ServerWorld sw)) {
            return;
        }
        Vec3d origin = this.getEyePos();
        Vec3d aim = new Vec3d(target.getX(), target.getBodyY(0.6), target.getZ());
        if (HitscanBallistics.raycastBlocks(sw, origin, aim, this).getType() != HitResult.Type.MISS) {
            return;
        }
        Vec3d rawDir = aim.subtract(origin);
        Vec3d dir = rawDir.lengthSquared() >= 1e-6 ? rawDir.normalize() : this.getRotationVec(1.0f);
        HitscanBallistics.fire(sw, new HitscanBallistics.ShotRequest(
            origin.add(dir.multiply(0.5)),
            dir,
            this,
            13.0f,
            20.0,
            32.0,
            0.22f,
            1.35f,
            1.0f,
            1,
            AmmoType.LEAD_BALL.getTracerColor()
        ));
        sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.NEUTRAL, 0.85f, 0.72f);
        this.triggerAnim("main", "attack");
    }
}
