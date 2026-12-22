package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity;
import com.dysh.ironandwyrm.faction.FactionDiplomacy;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.registry.ModEntities;
import com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Magic bolt fired by Elf Mages and Orc Shamans.
 * Fixes H-2 (damages DamageTargetPart/DragonPartEntity) and M-7 (persists BoltFaction in NBT
 * so friendly-fire protection holds even if the shooter dies or unloads), plus NBT validation.
 */
public class FactionBoltEntity extends ThrownEntity {
    public static final byte KIND_ARCANE = 0;
    public static final byte KIND_SHAMAN_HEX = 1;

    private static final TrackedData<Byte> KIND = DataTracker.registerData(FactionBoltEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final int MAX_AGE = 65;

    private float damage = 9.0f;
    @Nullable
    private FactionId shooterFaction = null;

    public FactionBoltEntity(EntityType<? extends FactionBoltEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public FactionBoltEntity(World world, LivingEntity owner, byte kind, float damage) {
        super(ModEntities.FACTION_BOLT, owner, world);
        this.setNoGravity(true);
        this.dataTracker.set(KIND, kind);
        this.damage = damage;
        if (owner instanceof AbstractFactionNpcEntity npc) {
            this.shooterFaction = npc.getFaction();
        }
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(KIND, KIND_ARCANE);
    }

    public byte getKind() {
        return this.dataTracker.get(KIND);
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putByte("BoltKind", getKind());
        nbt.putFloat("BoltDamage", damage);
        nbt.putInt("BoltAge", age);
        if (shooterFaction != null) {
            nbt.putString("BoltFaction", shooterFaction.getId());
        }
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("BoltKind", net.minecraft.nbt.NbtElement.BYTE_TYPE)) {
            byte k = nbt.getByte("BoltKind");
            this.dataTracker.set(KIND, (k == KIND_ARCANE || k == KIND_SHAMAN_HEX) ? k : KIND_ARCANE);
        }
        if (nbt.contains("BoltDamage", net.minecraft.nbt.NbtElement.FLOAT_TYPE)) {
            float d = nbt.getFloat("BoltDamage");
            if (Float.isFinite(d) && d >= 0.0f) {
                this.damage = Math.min(200.0f, d);
            }
        }
        if (nbt.contains("BoltAge", net.minecraft.nbt.NbtElement.INT_TYPE)) {
            this.age = Math.max(0, nbt.getInt("BoltAge"));
        }
        if (nbt.contains("BoltFaction", net.minecraft.nbt.NbtElement.STRING_TYPE)) {
            this.shooterFaction = FactionId.fromId(nbt.getString("BoltFaction"));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            if (getKind() == KIND_ARCANE) {
                getWorld().addParticle(ParticleTypes.ENCHANT, getX(), getY(), getZ(), 0, 0.01, 0);
                getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
            } else {
                getWorld().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
                getWorld().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.01, 0);
            }
        } else if (this.age > MAX_AGE) {
            this.discard();
        }
    }

    private void applyHexEffects(LivingEntity target) {
        if (getKind() == KIND_SHAMAN_HEX) {
            target.setOnFireFor(3);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 80, 0));
        } else {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 0));
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            Entity owner = getOwner();
            if (owner != null && (target == owner || target.isPartOf(owner))) {
                return;
            }
            FactionId resolvedFaction = this.shooterFaction != null
                ? this.shooterFaction
                : (owner instanceof AbstractFactionNpcEntity s ? s.getFaction() : null);

            if (resolvedFaction != null && target instanceof AbstractFactionNpcEntity hitNpc
                && !FactionDiplomacy.areEnemies(resolvedFaction, hitNpc.getFaction())) {
                return;
            }

            if (target instanceof DamageTargetPart part) {
                Entity partOwner = part.getOwnerEntity();
                if (resolvedFaction != null && partOwner instanceof AbstractFactionNpcEntity hitNpc
                    && !FactionDiplomacy.areEnemies(resolvedFaction, hitNpc.getFaction())) {
                    return;
                }
                if (part.applyPartDamage(getDamageSources().indirectMagic(this, owner), damage, 0.4f)
                    && partOwner instanceof LivingEntity livingOwner) {
                    applyHexEffects(livingOwner);
                }
            } else if (target instanceof LivingEntity living) {
                if (living.damage(getDamageSources().indirectMagic(this, owner), damage)) {
                    applyHexEffects(living);
                }
            }
            impact();
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            impact();
        }
    }

    private void impact() {
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(getKind() == KIND_ARCANE ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.FLAME,
                getX(), getY(), getZ(), 10, 0.3, 0.3, 0.3, 0.08);
            sw.playSound(null, getBlockPos(), SoundEvents.ENTITY_EVOKER_CAST_SPELL, SoundCategory.NEUTRAL, 0.6f,
                getKind() == KIND_ARCANE ? 1.5f : 0.85f);
        }
        this.discard();
    }
}
