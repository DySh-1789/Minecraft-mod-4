package com.dysh.ironandwyrm.entity.creature.dragon;

import com.dysh.ironandwyrm.block.entity.AutoTurretBlockEntity;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.registry.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/**
 * Storm Dragon — apex predator that counters high-tech defenses with periodic EMP pulses,
 * temporarily shutting down Auto-Turrets (via loaded-chunk BE scan) and Arcane Exo-Armor shields.
 */
public class StormDragonEntity extends AbstractDragonEntity {
    private static final int EMP_PULSE_INTERVAL = 160;
    private static final int EMP_DISABLE_TICKS = 120;
    private static final int EMP_TURRET_RADIUS = 18;
    private int empTimer = 90;

    public StormDragonEntity(EntityType<? extends StormDragonEntity> type, World world) {
        super(type, world, BossBar.Color.PURPLE);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createBaseDragonAttributes(380.0, 11.0, 19.0);
    }

    @Override
    public DragonElement getElement() {
        return DragonElement.STORM;
    }

    @Override
    protected Item getScaleItem() {
        return ModItems.STORM_DRAGON_SCALE;
    }

    @Override
    protected Item getHeartItem() {
        return ModItems.STORM_DRAGON_HEART;
    }

    @Override
    protected float getBreathDamage() {
        return 15.0f;
    }

    @Override
    protected void onSpecialAbilityTick(ServerWorld world, LivingEntity target) {
        if (--empTimer <= 0) {
            empTimer = EMP_PULSE_INTERVAL;
            emitEmpPulse(world);
        }
    }

    private void emitEmpPulse(ServerWorld world) {
        BlockPos center = this.getBlockPos();
        world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2.0, getZ(), 48, 6.0, 3.0, 6.0, 0.25);
        world.playSound(null, center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 2.0f, 1.35f);

        AutoTurretBlockEntity.disableTurretsInRadius(world, center, EMP_TURRET_RADIUS, EMP_DISABLE_TICKS);

        Box box = this.getBoundingBox().expand(16.0);
        for (PlayerEntity player : world.getEntitiesByClass(PlayerEntity.class, box, PlayerEntity::isAlive)) {
            if (ArcaneExoArmorItem.hasFullSet(player)) {
                ArcaneExoArmorItem.applyEmp(player, EMP_DISABLE_TICKS);
                player.sendMessage(Text.translatable("hud.iron_and_wyrm.emp_offline"), true);
            }
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("EmpTimer", empTimer);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("EmpTimer")) {
            empTimer = Math.max(1, Math.min(EMP_PULSE_INTERVAL, nbt.getInt("EmpTimer")));
        }
    }
}
