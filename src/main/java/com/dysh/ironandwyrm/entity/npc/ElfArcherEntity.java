package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionId;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

/**
 * Elf Archer ranged defender with allied-faction friendly-fire guard (fixes H-3).
 */
public class ElfArcherEntity extends AbstractFactionNpcEntity implements RangedAttackMob {
    public ElfArcherEntity(EntityType<? extends ElfArcherEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(46.0, 4.0, 6.0, 0.30);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.ELVES;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(2, new ProjectileAttackGoal(this, 1.0, 26, 20.0f));
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        ArrowEntity arrow = new ArrowEntity(this.getWorld(), this, new net.minecraft.item.ItemStack(net.minecraft.item.Items.ARROW)) {
            @Override
            protected void onEntityHit(EntityHitResult entityHitResult) {
                Entity hit = entityHitResult.getEntity();
                if (hit instanceof AbstractFactionNpcEntity npc && !FactionDiplomacy.areEnemies(FactionId.ELVES, npc.getFaction())) {
                    return;
                }
                super.onEntityHit(entityHitResult);
            }
        };
        double dx = target.getX() - this.getX();
        double dy = target.getBodyY(0.33) - arrow.getY();
        double dz = target.getZ() - this.getZ();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        arrow.setDamage(4.5);
        arrow.setVelocity(dx, dy + horiz * 0.2, dz, 1.85f, 3.0f);
        this.playSound(SoundEvents.ENTITY_SKELETON_SHOOT, 0.9f, 1.25f);
        this.getWorld().spawnEntity(arrow);
        if (!this.getWorld().isClient) {
            this.triggerAnim("main", "attack");
        }
    }
}
