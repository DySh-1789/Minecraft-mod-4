package com.dysh.ironandwyrm.entity.npc;

import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.weapon.ballistics.BallisticReactive;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

/**
 * Orc Grunt: frontline warrior whose iron-rimmed shield cuts low-AP Tier 1–2 bullet damage in half.
 */
public class OrcGruntEntity extends AbstractFactionNpcEntity implements BallisticReactive {
    private long lastBlockTick = Long.MIN_VALUE;

    public OrcGruntEntity(EntityType<? extends OrcGruntEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createNpcAttributes(68.0, 7.0, 8.0, 0.27)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.35);
    }

    @Override
    public FactionId getFaction() {
        return FactionId.ORCS;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false));
    }

    @Override
    public float modifyBallisticDamage(DamageSource source, float incomingDamage, float armorPenetration) {
        return armorPenetration < 0.35f ? incomingDamage * 0.50f : incomingDamage;
    }

    @Override
    public void onBallisticImpact(DamageSource source, float appliedDamage, float armorPenetration) {
        if (armorPenetration < 0.35f && this.getWorld() instanceof ServerWorld sw) {
            long now = sw.getTime();
            if (now != lastBlockTick) {
                lastBlockTick = now;
                sw.playSound(null, getBlockPos(), SoundEvents.ITEM_SHIELD_BLOCK, SoundCategory.HOSTILE, 0.6f, 0.9f);
                sw.spawnParticles(ParticleTypes.CRIT, getX(), getY() + 1.2, getZ(), 4, 0.3, 0.3, 0.3, 0.08);
            }
        }
    }
}
