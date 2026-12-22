package com.dysh.ironandwyrm.block.entity;

import com.dysh.ironandwyrm.registry.ModBlockEntities;
import com.dysh.ironandwyrm.registry.ModItems;
import com.dysh.ironandwyrm.weapon.AmmoType;
import com.dysh.ironandwyrm.weapon.ballistics.HitscanBallistics;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Comparator;
import java.util.List;

/**
 * ARK-style defensive Auto-Turret with LOS check, distinct ammo ballistics (9mm/5.56mm/.50 Mythril),
 * SidedInventory validation for hoppers, and Storm Dragon EMP disable hook.
 */
public class AutoTurretBlockEntity extends BlockEntity implements GeoBlockEntity, SidedInventory, NamedScreenHandlerFactory {
    public static final double RANGE = 28.0;
    private static final int FIRE_INTERVAL_TICKS = 6;
    private static final int[] ALL_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 8};

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation FIRE_ANIM = RawAnimation.begin().thenPlay("fire");

    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(9, ItemStack.EMPTY);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int cooldown = 0;
    private int empDisabledTicks = 0;
    private float targetYaw = 0.0f;
    private float prevTargetYaw = 0.0f;
    private boolean hasSyncedYaw = false;
    private long lastSyncTick = Long.MIN_VALUE;

    public AutoTurretBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTO_TURRET, pos, state);
    }

    public static int disableTurretsInRadius(ServerWorld world, BlockPos center, int radius, int ticks) {
        int safeRadius = Math.max(0, Math.min(128, radius));
        if (safeRadius == 0 || ticks <= 0) {
            return 0;
        }
        int minChunkX = (center.getX() - safeRadius) >> 4;
        int maxChunkX = (center.getX() + safeRadius) >> 4;
        int minChunkZ = (center.getZ() - safeRadius) >> 4;
        int maxChunkZ = (center.getZ() + safeRadius) >> 4;
        double radiusSq = safeRadius * (double) safeRadius;
        int disabled = 0;
        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
            for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
                net.minecraft.world.chunk.WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof AutoTurretBlockEntity turret && be.getPos().getSquaredDistance(center) <= radiusSq) {
                        turret.applyEmp(ticks);
                        disabled++;
                    }
                }
            }
        }
        return disabled;
    }

    public float getTargetYaw() {
        return targetYaw;
    }

    public float getPrevTargetYaw() {
        return prevTargetYaw;
    }

    public boolean isEmpDisabled() {
        return empDisabledTicks > 0;
    }

    public void applyEmp(int ticks) {
        if (ticks <= 0) {
            return;
        }
        this.empDisabledTicks = Math.max(this.empDisabledTicks, ticks);
        markDirty();
        sync();
    }

    private void sync() {
        if (world != null && !world.isClient) {
            world.updateListeners(pos, getCachedState(), getCachedState(), 3);
            lastSyncTick = world.getTime();
        }
    }

    /**
     * Computes the ray parameter at which a ray starting inside the turret's unit block cube
     * exits that cube, so VoxelShape.raycast does not self-occlude on the turret block itself.
     */
    private static double computeBlockExitDistance(BlockPos pos, Vec3d origin, Vec3d dir) {
        double tExit = Double.POSITIVE_INFINITY;
        double minX = pos.getX();
        double minY = pos.getY();
        double minZ = pos.getZ();
        if (Math.abs(dir.x) > 1e-8) {
            double boundary = dir.x > 0.0 ? minX + 1.0 : minX;
            tExit = Math.min(tExit, (boundary - origin.x) / dir.x);
        }
        if (Math.abs(dir.y) > 1e-8) {
            double boundary = dir.y > 0.0 ? minY + 1.0 : minY;
            tExit = Math.min(tExit, (boundary - origin.y) / dir.y);
        }
        if (Math.abs(dir.z) > 1e-8) {
            double boundary = dir.z > 0.0 ? minZ + 1.0 : minZ;
            tExit = Math.min(tExit, (boundary - origin.z) / dir.z);
        }
        return Double.isFinite(tExit) && tExit >= 0.0 ? tExit : 0.0;
    }

    public static void serverTick(World world, BlockPos pos, BlockState state, AutoTurretBlockEntity be) {
        if (!(world instanceof ServerWorld serverWorld)) {
            return;
        }
        if (be.empDisabledTicks > 0) {
            be.empDisabledTicks--;
            if (be.empDisabledTicks == 0) {
                be.markDirty();
                be.sync();
            }
            return;
        }
        if (be.cooldown > 0) {
            be.cooldown--;
            return;
        }
        ItemStack ammoStack = be.findAmmoStack();
        if (ammoStack.isEmpty()) {
            return;
        }

        Vec3d origin = Vec3d.ofCenter(pos).add(0.0, 0.45, 0.0);
        Box scanBox = new Box(pos).expand(RANGE);
        List<LivingEntity> targets = serverWorld.getEntitiesByClass(
            LivingEntity.class,
            scanBox,
            e -> e.isAlive()
                && (e instanceof HostileEntity || (e instanceof com.dysh.ironandwyrm.entity.npc.AbstractFactionNpcEntity npc && npc.isTurretTarget()))
                && e.squaredDistanceTo(origin) <= RANGE * RANGE
        );
        if (targets.isEmpty()) {
            return;
        }
        targets.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(origin)));

        // Pick closest hostile with clear line of sight starting just outside the turret's own block cube
        LivingEntity chosen = null;
        Vec3d chosenDir = null;
        Vec3d chosenMuzzle = null;
        for (LivingEntity candidate : targets) {
            Vec3d aim = candidate.getEyePos().subtract(0, candidate.getHeight() * 0.25, 0);
            Vec3d delta = aim.subtract(origin);
            double dist = delta.length();
            Vec3d dir = dist < 1e-6 ? new Vec3d(0.0, 1.0, 0.0) : delta.multiply(1.0 / dist);
            double muzzleOffset = computeBlockExitDistance(pos, origin, dir) + 0.02;
            Vec3d muzzle = origin.add(dir.multiply(muzzleOffset));
            if (dist <= muzzleOffset) {
                chosen = candidate;
                chosenDir = dir;
                chosenMuzzle = muzzle;
                break;
            }
            BlockHitResult los = HitscanBallistics.raycastBlocks(serverWorld, muzzle, aim, null);
            if (los.getType() == HitResult.Type.MISS) {
                chosen = candidate;
                chosenDir = dir;
                chosenMuzzle = muzzle;
                break;
            }
        }
        if (chosen == null) {
            return;
        }

        Vec3d dir = chosenDir;
        float newYaw = (float) (MathHelper.atan2(-dir.x, dir.z) * (180.0 / Math.PI));
        boolean yawChanged = Math.abs(MathHelper.wrapDegrees(newYaw - be.targetYaw)) > 2.5f;
        be.prevTargetYaw = be.targetYaw;
        be.targetYaw = newYaw;
        if (yawChanged || world.getTime() - be.lastSyncTick >= 8L) {
            be.sync();
        }

        float dmg;
        float pen;
        float dragonBonus;
        int color;
        if (ammoStack.isOf(ModItems.AMMO_50_MYTHRIL)) {
            dmg = 16.0f; pen = 0.78f; dragonBonus = 1.25f; color = AmmoType.BMG_50_MYTHRIL.getTracerColor();
        } else if (ammoStack.isOf(ModItems.AMMO_9MM)) {
            dmg = 5.0f; pen = 0.20f; dragonBonus = 1.0f; color = AmmoType.MM_9.getTracerColor();
        } else {
            dmg = 8.0f; pen = 0.45f; dragonBonus = 1.0f; color = AmmoType.MM_556.getTracerColor();
        }

        HitscanBallistics.fire(serverWorld, new HitscanBallistics.ShotRequest(
            chosenMuzzle,
            dir,
            null,
            dmg,
            24.0,
            RANGE + 4.0,
            pen,
            1.25f,
            dragonBonus,
            1,
            color
        ));

        ammoStack.decrement(1);
        be.cooldown = FIRE_INTERVAL_TICKS;
        be.markDirty();
        serverWorld.updateComparators(pos, state.getBlock());
        be.triggerAnim("main", "fire");
        serverWorld.playSound(null, pos, SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST,
            SoundCategory.BLOCKS, 0.55f, 1.65f);
    }

    private ItemStack findAmmoStack() {
        for (ItemStack stack : inventory) {
            if (!stack.isEmpty() && isValidTurretAmmo(stack.getItem())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean isValidTurretAmmo(Item item) {
        return item == ModItems.AMMO_556 || item == ModItems.AMMO_50_MYTHRIL || item == ModItems.AMMO_9MM;
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, inventory);
        nbt.putInt("EmpTicks", empDisabledTicks);
        nbt.putFloat("TargetYaw", targetYaw);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        inventory.clear();
        Inventories.readNbt(nbt, inventory);
        empDisabledTicks = Math.max(0, nbt.getInt("EmpTicks"));
        float loadedYaw = nbt.getFloat("TargetYaw");
        float safeYaw = Float.isFinite(loadedYaw) ? MathHelper.wrapDegrees(loadedYaw) : 0.0f;
        if (hasSyncedYaw && world != null && world.isClient) {
            prevTargetYaw = targetYaw;
        } else {
            prevTargetYaw = safeYaw;
            hasSyncedYaw = true;
        }
        targetYaw = safeYaw;
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        return createNbt();
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("container.iron_and_wyrm.auto_turret");
    }

    @Nullable
    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new Generic3x3ContainerScreenHandler(syncId, playerInventory, this);
    }

    // SidedInventory (restrict hopper insertion to valid turret ammo)
    @Override
    public int[] getAvailableSlots(Direction side) { return ALL_SLOTS; }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        return isValidTurretAmmo(stack.getItem());
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) { return true; }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return isValidTurretAmmo(stack.getItem());
    }

    @Override
    public int size() { return inventory.size(); }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : inventory) {
            if (!s.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) { return inventory.get(slot); }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack res = Inventories.splitStack(inventory, slot, amount);
        if (!res.isEmpty()) markDirty();
        return res;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack res = Inventories.removeStack(inventory, slot);
        if (!res.isEmpty()) markDirty();
        return res;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getMaxCountPerStack()) {
            stack.setCount(this.getMaxCountPerStack());
        }
        markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) { return net.minecraft.inventory.Inventory.canPlayerUse(this, player); }

    @Override
    public void clear() {
        inventory.clear();
        markDirty();
    }

    // GeckoLib
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 2, state -> state.setAndContinue(IDLE_ANIM))
            .triggerableAnim("fire", FIRE_ANIM));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
