package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionId;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.world.World;

/**
 * Orc Berserker: fast shock trooper entering a frenzy below 50% HP.
 */
public class OrcBerserkerEntity extends AbstractFactionNpcEntity {
    public OrcBerserkerEntity(EntityType<? extends OrcBerserkerEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(60.0, 3.0, 11.0, 0.34);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.ORCS;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.22, false));
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!this.getWorld().isClient && this.age % 20 == 0 && this.getHealth() < this.getMaxHealth() * 0.5f) {
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 0, false, false));
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 0, false, false));
        }
    }

    @Override
    public boolean tryAttack(Entity target) {
        return super.tryAttack(target);
    }
}
