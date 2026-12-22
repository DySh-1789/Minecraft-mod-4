package com.dysh.ironandwyrm.entity.projectile;

import com.dysh.ironandwyrm.block.entity.AutoTurretBlockEntity;
import com.dysh.ironandwyrm.config.ModConfig;
import com.dysh.ironandwyrm.entity.creature.dragon.DragonElement;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.registry.ModEntities;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Elemental dragon breath projectile (Fire, Ice, or Storm/EMP).
 * Fixes H-5 (loaded-chunk BE scan), H-6 (attributes source & owner), M-9 (excludes directHit from splash),
 * and notifies players when EMP disables Exo-Armor.
 */
public class DragonBreathEntity extends ThrownEntity {
    private static final TrackedData<Byte> ELEMENT = DataTracker.registerData(DragonBreathEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final int MAX_AGE = 65;
    private static final int EMP_RADIUS = 10;

    private float damage = 14.0f;

    public DragonBreathEntity(EntityType<? extends DragonBreathEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
    }

    public DragonBreathEntity(World world, LivingEntity owner, DragonElement element, float damage) {
        super(ModEntities.DRAGON_BREATH, owner, world);
        this.setNoGravity(true);
        this.dataTracker.set(ELEMENT, element.getId());
        this.damage = damage;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(ELEMENT, DragonElement.FIRE.getId());
    }

    public DragonElement getElement() {
        return DragonElement.fromId(this.dataTracker.get(ELEMENT));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putByte("Element", this.dataTracker.get(ELEMENT));
        nbt.putFloat("BreathDamage", damage);
        nbt.putInt("BreathAge", age);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Element")) {
            this.dataTracker.set(ELEMENT, DragonElement.fromId(nbt.getByte("Element")).getId());
        }
        if (nbt.contains("BreathDamage")) {
            float d = nbt.getFloat("BreathDamage");
            if (Float.isFinite(d) && d >= 0.0f) this.damage = d;
        }
        if (nbt.contains("BreathAge")) {
            this.age = Math.max(0, nbt.getInt("BreathAge"));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            DragonElement el = getElement();
            if (el == DragonElement.FIRE) {
                getWorld().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
                getWorld().addParticle(ParticleTypes.SMOKE, getX(), getY(), getZ(), 0, 0.02, 0);
            } else if (el == DragonElement.ICE) {
                getWorld().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
                getWorld().addParticle(ParticleTypes.CLOUD, getX(), getY(), getZ(), 0, 0.01, 0);
            } else {
                getWorld().addParticle(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
                getWorld().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX(), getY(), getZ(), 0, 0.01, 0);
            }
        } else if (this.age > MAX_AGE) {
            impact(null);
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult hitResult) {
        super.onEntityHit(hitResult);
        if (!this.getWorld().isClient) {
            Entity target = hitResult.getEntity();
            Entity owner = getOwner();
            if (owner == null || (target != owner && !target.isPartOf(owner))) {
                Entity directHit = null;
                if (target instanceof com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart part) {
                    Entity partOwner = part.getOwnerEntity();
                    if (partOwner != null && partOwner != owner) {
                        applyElementEffectToPart(part, partOwner, damage);
                        directHit = partOwner;
                    }
                } else if (target instanceof LivingEntity living) {
                    applyElementEffect(living, damage);
                    directHit = living;
                }
                impact(directHit);
            }
        }
    }

    @Override
    protected void onCollision(HitResult hitResult) {
        super.onCollision(hitResult);
        if (!this.getWorld().isClient && hitResult.getType() == HitResult.Type.BLOCK) {
            impact(null);
        }
    }

    private DamageSource createAttributedSource(RegistryKey<DamageType> key) {
        var entry = getWorld().getRegistryManager().get(RegistryKeys.DAMAGE_TYPE).getEntry(key);
        if (entry.isPresent()) {
            return new DamageSource(entry.get(), this, getOwner());
        }
        return getDamageSources().indirectMagic(this, getOwner());
    }

    private void applyElementEffectToPart(com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart part, Entity partOwner, float amount) {
        DragonElement el = getElement();
        if (el == DragonElement.FIRE) {
            if (part.applyPartDamage(createAttributedSource(DamageTypes.ON_FIRE), amount, 0.25f)) {
                partOwner.setOnFireFor(5);
            }
        } else if (el == DragonElement.ICE) {
            if (part.applyPartDamage(createAttributedSource(DamageTypes.FREEZE), amount, 0.25f)
                && partOwner instanceof LivingEntity living) {
                living.setFrozenTicks(Math.min(260, living.getFrozenTicks() + 120));
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 90, 1));
            }
        } else {
            part.applyPartDamage(createAttributedSource(DamageTypes.LIGHTNING_BOLT), amount, 0.35f);
        }
    }

    private void applyElementEffect(LivingEntity target, float amount) {
        DragonElement el = getElement();
        if (el == DragonElement.FIRE) {
            if (target.damage(createAttributedSource(DamageTypes.ON_FIRE), amount)) {
                target.setOnFireFor(5);
            }
        } else if (el == DragonElement.ICE) {
            if (target.damage(createAttributedSource(DamageTypes.FREEZE), amount)) {
                target.setFrozenTicks(Math.min(260, target.getFrozenTicks() + 120));
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 90, 1));
            }
        } else {
            boolean damaged = target.damage(createAttributedSource(DamageTypes.LIGHTNING_BOLT), amount);
            if (target instanceof PlayerEntity player && ArcaneExoArmorItem.hasFullSet(player)) {
                ArcaneExoArmorItem.applyEmp(player, 120);
                player.sendMessage(Text.translatable("hud.iron_and_wyrm.emp_offline"), true);
            } else if (!damaged && target instanceof PlayerEntity player) {
                ArcaneExoArmorItem.applyEmp(player, 60);
            }
        }
    }

    private void impact(@Nullable Entity directHit) {
        if (this.getWorld() instanceof ServerWorld sw) {
            DragonElement el = getElement();
            Box aoe = getBoundingBox().expand(3.2);
            java.util.Set<Entity> damaged = new java.util.HashSet<>();
            if (getOwner() != null) damaged.add(getOwner());
            if (directHit != null) damaged.add(directHit);
            java.util.Map<Entity, com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart> bestParts = new java.util.HashMap<>();
            java.util.Map<Entity, Double> bestPartDistSq = new java.util.HashMap<>();

            for (Entity e : sw.getOtherEntities(this, aoe, ent -> ent instanceof LivingEntity || ent instanceof com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart)) {
                double distSq = e.squaredDistanceTo(this);
                if (distSq > 10.24) continue;
                if (e instanceof com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart part) {
                    Entity owner = part.getOwnerEntity();
                    if (owner == null || damaged.contains(owner)) continue;
                    if (distSq < bestPartDistSq.getOrDefault(owner, Double.MAX_VALUE)) {
                        bestPartDistSq.put(owner, distSq);
                        bestParts.put(owner, part);
                    }
                } else if (e instanceof LivingEntity living && living.isAlive() && !damaged.contains(living)) {
                    if (living instanceof com.dysh.ironandwyrm.entity.creature.dragon.AbstractDragonEntity dragon && dragon.hasActiveParts()) {
                        continue;
                    }
                    float scale = (float) Math.max(0.25, 1.0 - (Math.sqrt(distSq) / 4.2));
                    applyElementEffect(living, damage * 0.65f * scale);
                    damaged.add(living);
                }
            }
            for (java.util.Map.Entry<Entity, com.dysh.ironandwyrm.weapon.ballistics.DamageTargetPart> entry : bestParts.entrySet()) {
                if (damaged.add(entry.getKey())) {
                    double distSq = bestPartDistSq.get(entry.getKey());
                    float scale = (float) Math.max(0.25, 1.0 - (Math.sqrt(distSq) / 4.2));
                    applyElementEffectToPart(entry.getValue(), entry.getKey(), damage * 0.65f * scale);
                }
            }
            BlockPos center = getBlockPos();
            boolean grief = ModConfig.get().allowDragonBlockDestruction && sw.getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING);

            if (el == DragonElement.FIRE) {
                sw.spawnParticles(ParticleTypes.FLAME, getX(), getY(), getZ(), 18, 0.7, 0.4, 0.7, 0.08);
                sw.playSound(null, center, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.HOSTILE, 0.9f, 0.8f);
                if (grief && sw.getBlockState(center).isAir() && sw.getBlockState(center.down()).isOpaque()) {
                    sw.setBlockState(center, Blocks.FIRE.getDefaultState());
                }
            } else if (el == DragonElement.ICE) {
                sw.spawnParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 20, 0.8, 0.5, 0.8, 0.06);
                sw.playSound(null, center, SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.HOSTILE, 0.8f, 1.4f);
                if (grief && sw.getBlockState(center).isAir() && sw.getBlockState(center.down()).isOpaque()) {
                    sw.setBlockState(center, Blocks.SNOW.getDefaultState());
                }
            } else {
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 24, 1.0, 0.8, 1.0, 0.16);
                sw.playSound(null, center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.HOSTILE, 0.7f, 1.5f);
                AutoTurretBlockEntity.disableTurretsInRadius(sw, center, EMP_RADIUS, 120);
            }
        }
        this.discard();
    }
}
