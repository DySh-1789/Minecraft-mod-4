package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.entity.projectile.FactionBoltEntity;
import com.dysh.ironandwyrm.faction.FactionId;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class OrcShamanEntity extends AbstractFactionNpcEntity implements RangedAttackMob {
    public OrcShamanEntity(EntityType<? extends OrcShamanEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(56.0, 3.0, 7.0, 0.27);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.ORCS;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(2, new ProjectileAttackGoal(this, 0.95, 38, 22.0f));
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        if (!(this.getWorld() instanceof ServerWorld sw)) {
            return;
        }
        FactionBoltEntity bolt = new FactionBoltEntity(sw, this, FactionBoltEntity.KIND_SHAMAN_HEX, 9.5f);
        bolt.setPosition(this.getX(), this.getEyeY() - 0.1, this.getZ());
        Vec3d rawDir = target.getEyePos().subtract(bolt.getPos());
        Vec3d dir = rawDir.lengthSquared() >= 1e-6 ? rawDir.normalize() : this.getRotationVec(1.0f);
        bolt.setVelocity(dir.x, dir.y, dir.z, 1.25f, 2.5f);
        sw.spawnEntity(bolt);
        sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 0.85f, 0.78f);
        this.triggerAnim("main", "attack");
    }
}
