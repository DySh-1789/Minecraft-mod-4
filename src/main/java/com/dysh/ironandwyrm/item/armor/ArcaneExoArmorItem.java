package com.dysh.ironandwyrm.item.armor;

import com.dysh.ironandwyrm.registry.ModDamageTypes;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tier 4 Arcane Exo Armor (ARK Tek Suit counterpart).
 * - Energy Shield absorbs physical/projectile/ballistic/explosion/lightning hits
 *   while letting internal/periodic DoT damage (starve, drown, in_wall, poison/magic, wither, freeze, burn) bypass.
 * - Guards against i-frame shield drain and recursive ALLOW_DAMAGE execution.
 * - Avoids mutating empty ItemStack NBT on tick when idle and charged.
 */
public class ArcaneExoArmorItem extends ArmorItem {
    public static final String NBT_SHIELD = "ExoShield";
    public static final String NBT_EMP_TICKS = "EmpDisabledTicks";
    public static final float MAX_SHIELD = 40.0f;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Map<UUID, Long> DASH_LAST_TICK = new ConcurrentHashMap<>();
    private static final long DASH_COOLDOWN_TICKS = 36L;
    private static final ThreadLocal<Boolean> REENTRANT_REMAINDER = ThreadLocal.withInitial(() -> false);

    public ArcaneExoArmorItem(Type type, Settings settings) {
        super(ModArmorMaterials.ARCANE_EXO, type, settings);
    }

    /**
     * Determines whether the kinetic/energy shield should intercept a damage source.
     * Notably, iron_and_wyrm:ballistic is in minecraft:bypasses_armor, so we explicitly allow it
     * and exclude internal/environmental/DoT sources instead of checking BYPASSES_ARMOR.
     */
    public static boolean shouldShieldAbsorb(DamageSource source) {
        if (source.isOf(ModDamageTypes.BALLISTIC)) {
            return true;
        }
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)
            || source.isIn(DamageTypeTags.BYPASSES_EFFECTS)
            || source.isIn(DamageTypeTags.IS_DROWNING)
            || source.isIn(DamageTypeTags.IS_FREEZING)) {
            return false;
        }
        return !(source.isOf(DamageTypes.STARVE)
            || source.isOf(DamageTypes.DROWN)
            || source.isOf(DamageTypes.IN_WALL)
            || source.isOf(DamageTypes.CRAMMING)
            || source.isOf(DamageTypes.DRY_OUT)
            || source.isOf(DamageTypes.FREEZE)
            || source.isOf(DamageTypes.ON_FIRE)
            || source.isOf(DamageTypes.IN_FIRE)
            || source.isOf(DamageTypes.LAVA)
            || source.isOf(DamageTypes.HOT_FLOOR)
            || source.isOf(DamageTypes.WITHER)
            || source.isOf(DamageTypes.MAGIC)
            || source.isOf(DamageTypes.INDIRECT_MAGIC));
    }

    public static void registerEvents() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (Boolean.TRUE.equals(REENTRANT_REMAINDER.get())) {
                return true;
            }
            if (!(entity instanceof ServerPlayerEntity player) || !player.isAlive() || !Float.isFinite(amount) || amount <= 0.0f) {
                return true;
            }
            if (!shouldShieldAbsorb(source)) {
                return true;
            }
            // Don't drain shield during active invulnerability frames (non-ballistic spam)
            if (player.timeUntilRegen > 10 && !source.isOf(ModDamageTypes.BALLISTIC)) {
                return true;
            }
            if (!hasFullSet(player)) {
                return true;
            }
            ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
            if (getEmpTicks(chest) > 0) {
                return true;
            }
            float shield = getShield(chest);
            if (shield <= 0.0f) {
                return true;
            }
            float absorbed = Math.min(shield, amount);
            setShield(chest, shield - absorbed);
            if (player.getWorld() instanceof ServerWorld sw) {
                sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.0, player.getZ(), 6, 0.3, 0.4, 0.3, 0.08);
            }
            if (absorbed >= amount - 0.001f) {
                player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                    SoundCategory.PLAYERS, 0.6f, 1.6f);
                return false;
            }
            float remainder = amount - absorbed;
            setShield(chest, 0.0f);
            applyUnshieldedRemainder(player, source, remainder);
            return false;
        });
    }

    private static void applyUnshieldedRemainder(ServerPlayerEntity player, DamageSource source, float remainder) {
        if (remainder <= 0.0f) {
            return;
        }
        REENTRANT_REMAINDER.set(true);
        try {
            int prevRegen = player.timeUntilRegen;
            player.timeUntilRegen = 0;
            boolean applied = player.damage(source, remainder);
            if (!applied) {
                player.timeUntilRegen = prevRegen;
            }
        } finally {
            REENTRANT_REMAINDER.set(false);
        }
    }

    public static void clearPlayerCooldown(UUID playerId) {
        DASH_LAST_TICK.remove(playerId);
    }

    public static boolean hasFullSet(PlayerEntity player) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (!(player.getEquippedStack(slot).getItem() instanceof ArcaneExoArmorItem)) {
                return false;
            }
        }
        return true;
    }

    public static float getShield(ItemStack chest) {
        NbtCompound nbt = chest.getNbt();
        if (nbt == null || !nbt.contains(NBT_SHIELD)) {
            return MAX_SHIELD;
        }
        float raw = nbt.getFloat(NBT_SHIELD);
        if (!Float.isFinite(raw)) {
            return 0.0f;
        }
        return Math.max(0.0f, Math.min(MAX_SHIELD, raw));
    }

    public static void setShield(ItemStack chest, float value) {
        float safe = Float.isFinite(value) ? Math.max(0.0f, Math.min(MAX_SHIELD, value)) : 0.0f;
        chest.getOrCreateNbt().putFloat(NBT_SHIELD, safe);
    }

    public static int getEmpTicks(ItemStack chest) {
        NbtCompound nbt = chest.getNbt();
        return nbt != null ? Math.max(0, nbt.getInt(NBT_EMP_TICKS)) : 0;
    }

    public static void applyEmp(PlayerEntity player, int ticks) {
        if (ticks <= 0) {
            return;
        }
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof ArcaneExoArmorItem) {
            chest.getOrCreateNbt().putInt(NBT_EMP_TICKS, Math.max(getEmpTicks(chest), ticks));
            setShield(chest, 0.0f);
        }
    }

    public static void performDash(ServerPlayerEntity player) {
        if (!hasFullSet(player)) {
            return;
        }
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (getEmpTicks(chest) > 0) {
            return;
        }
        long now = player.getWorld().getTime();
        long last = DASH_LAST_TICK.getOrDefault(player.getUuid(), Long.MIN_VALUE);
        if (last != Long.MIN_VALUE && now >= last && now - last < DASH_COOLDOWN_TICKS) {
            return;
        }
        float shield = getShield(chest);
        if (shield < 8.0f) {
            return;
        }
        Vec3d rawLook = player.getRotationVec(1.0f);
        if (!Double.isFinite(rawLook.x) || !Double.isFinite(rawLook.y) || !Double.isFinite(rawLook.z) || rawLook.lengthSquared() < 1e-6) {
            return;
        }
        setShield(chest, shield - 8.0f);
        DASH_LAST_TICK.put(player.getUuid(), now);

        Vec3d look = rawLook.normalize();
        player.setVelocity(look.x * 1.45, Math.max(0.35, look.y * 0.9 + 0.35), look.z * 1.45);
        player.velocityModified = true;
        player.fallDistance = 0.0f;

        if (player.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 0.8, player.getZ(), 18, 0.35, 0.35, 0.35, 0.12);
            sw.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ILLUSIONER_MIRROR_MOVE, SoundCategory.PLAYERS, 0.8f, 1.3f);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        if (world.isClient || !(entity instanceof PlayerEntity player)) {
            return;
        }
        if (this.type != Type.CHESTPLATE || player.getEquippedStack(EquipmentSlot.CHEST) != stack) {
            return;
        }
        NbtCompound nbt = stack.getNbt();
        if (nbt != null) {
            int emp = nbt.getInt(NBT_EMP_TICKS);
            if (emp > 0) {
                nbt.putInt(NBT_EMP_TICKS, emp - 1);
                return;
            }
        }
        if (hasFullSet(player)) {
            if (world.getTime() % 10 == 0) {
                float shield = getShield(stack);
                if (shield < MAX_SHIELD) {
                    setShield(stack, shield + 1.0f);
                }
            }
            if (player.fallDistance > 3.0f) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 25, 0, false, false, false));
            }
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.translatable("tooltip.iron_and_wyrm.arcane_exo").formatted(Formatting.LIGHT_PURPLE));
        if (this.type == Type.CHESTPLATE) {
            tooltip.add(Text.translatable("tooltip.iron_and_wyrm.exo_shield",
                Math.round(getShield(stack)), Math.round(MAX_SHIELD)).formatted(Formatting.AQUA));
        }
    }
}
