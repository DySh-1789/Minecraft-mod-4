package com.dysh.ironandwyrm.item.armor;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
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

/**
 * Tier 4 Arcane Exo Armor (ARK Tek Suit counterpart).
 * Full set provides a rechargeable energy shield (on chestplate NBT), dash boost (G),
 * and an EMP disable hook for Stage 4's Storm Dragon.
 */
public class ArcaneExoArmorItem extends ArmorItem {
    public static final String NBT_SHIELD = "ExoShield";
    public static final String NBT_EMP_TICKS = "EmpDisabledTicks";
    public static final String NBT_DASH_COOLDOWN = "DashCooldown";
    public static final float MAX_SHIELD = 40.0f;

    public ArcaneExoArmorItem(Type type, Settings settings) {
        super(ModArmorMaterials.ARCANE_EXO, type, settings);
    }

    public static boolean hasFullSet(PlayerEntity player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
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
        return Math.max(0.0f, Math.min(MAX_SHIELD, nbt.getFloat(NBT_SHIELD)));
    }

    public static void setShield(ItemStack chest, float value) {
        chest.getOrCreateNbt().putFloat(NBT_SHIELD, Math.max(0.0f, Math.min(MAX_SHIELD, value)));
    }

    public static int getEmpTicks(ItemStack chest) {
        NbtCompound nbt = chest.getNbt();
        return nbt != null ? nbt.getInt(NBT_EMP_TICKS) : 0;
    }

    public static void applyEmp(PlayerEntity player, int ticks) {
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
        NbtCompound nbt = chest.getOrCreateNbt();
        if (nbt.getInt(NBT_DASH_COOLDOWN) > 0) {
            return;
        }
        float shield = getShield(chest);
        if (shield < 8.0f) {
            return;
        }
        setShield(chest, shield - 8.0f);
        nbt.putInt(NBT_DASH_COOLDOWN, 36);

        Vec3d look = player.getRotationVec(1.0f).normalize();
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
        NbtCompound nbt = stack.getOrCreateNbt();
        int emp = nbt.getInt(NBT_EMP_TICKS);
        if (emp > 0) {
            nbt.putInt(NBT_EMP_TICKS, emp - 1);
            return;
        }
        int dashCd = nbt.getInt(NBT_DASH_COOLDOWN);
        if (dashCd > 0) {
            nbt.putInt(NBT_DASH_COOLDOWN, dashCd - 1);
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
