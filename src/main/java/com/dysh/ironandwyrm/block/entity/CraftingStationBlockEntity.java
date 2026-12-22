package com.dysh.ironandwyrm.block.entity;

import com.dysh.ironandwyrm.block.CraftingStationBlock;
import com.dysh.ironandwyrm.progression.ProgressManager;
import com.dysh.ironandwyrm.recipe.StationRecipe;
import com.dysh.ironandwyrm.recipe.StationRecipeManager;
import com.dysh.ironandwyrm.recipe.StationType;
import com.dysh.ironandwyrm.registry.ModBlockEntities;
import com.dysh.ironandwyrm.registry.ModItems;
import com.dysh.ironandwyrm.screen.CraftingStationScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CraftingStationBlockEntity extends BlockEntity implements ExtendedScreenHandlerFactory, SidedInventory {
    public static final int FUEL_SLOT = 0;
    private static final int[] FUEL_SLOTS = {FUEL_SLOT};
    private static final int[] NO_SLOTS = {};

    private final DefaultedList<ItemStack> inventory = DefaultedList.ofSize(1, ItemStack.EMPTY);
    private int fuel;

    protected final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> fuel;
                case 1 -> getStationType().getMaxFuel();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                fuel = Math.max(0, Math.min(getStationType().getMaxFuel(), value));
            }
        }

        @Override
        public int size() {
            return 2;
        }
    };

    public CraftingStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRAFTING_STATION, pos, state);
    }

    public StationType getStationType() {
        if (getCachedState().getBlock() instanceof CraftingStationBlock stationBlock) {
            return stationBlock.getStationType();
        }
        return StationType.GUNSMITH_BENCH;
    }

    public int getFuel() {
        return fuel;
    }

    public static void serverTick(World world, BlockPos pos, BlockState state, CraftingStationBlockEntity be) {
        StationType type = be.getStationType();
        if (!type.usesFuel()) {
            return;
        }
        ItemStack fuelStack = be.inventory.get(FUEL_SLOT);
        if (fuelStack.isEmpty()) {
            return;
        }
        int fuelValue = getFuelValue(type, fuelStack.getItem());
        if (fuelValue > 0 && be.fuel >= 0 && fuelValue <= type.getMaxFuel() - be.fuel) {
            fuelStack.decrement(1);
            be.fuel += fuelValue;
            be.markDirty();
            world.updateComparators(pos, state.getBlock());
        }
    }

    public static int getFuelValue(StationType type, Item item) {
        if (type == StationType.FABRICATOR) {
            if (item == ModItems.CRUDE_OIL) {
                return 200;
            }
            if (item == Items.COAL || item == Items.CHARCOAL) {
                return 50;
            }
            if (item == Items.BLAZE_ROD) {
                return 150;
            }
        } else if (type == StationType.ARCANE_REPLICATOR) {
            if (item == ModItems.MANA_CELL) {
                return 400;
            }
            if (item == ModItems.MANA_CRYSTAL) {
                return 120;
            }
        }
        return 0;
    }

    public boolean tryCraft(ServerPlayerEntity player, Identifier recipeId) {
        if (!player.isAlive() || player.isRemoved() || !canPlayerUse(player)) {
            return false;
        }
        Optional<StationRecipe> optional = StationRecipeManager.get(recipeId);
        if (optional.isEmpty()) {
            return false;
        }
        StationRecipe recipe = optional.get();
        StationType type = getStationType();
        if (recipe.station() != type) {
            return false;
        }
        if (!ProgressManager.hasRecipeAccess(player, recipe.requiredEngram())) {
            return false;
        }
        if (type.usesFuel() && this.fuel < recipe.fuelCost()) {
            return false;
        }

        // Aggregate duplicate ingredients so a recipe listing the same item twice cannot shortchange consumption
        java.util.Map<Item, Long> requiredItems = new java.util.LinkedHashMap<>();
        for (StationRecipe.IngredientEntry ingredient : recipe.ingredients()) {
            Item item = Registries.ITEM.get(ingredient.itemId());
            if (item == Items.AIR) {
                return false;
            }
            requiredItems.merge(item, (long) ingredient.count(), Long::sum);
        }

        PlayerInventory playerInv = player.getInventory();
        for (java.util.Map.Entry<Item, Long> req : requiredItems.entrySet()) {
            if (countMainItem(playerInv, req.getKey()) < req.getValue()) {
                return false;
            }
        }

        Item outputItem = Registries.ITEM.get(recipe.outputItem());
        if (outputItem == Items.AIR) {
            return false;
        }

        // Consume ingredients ONLY from main inventory (never armor/offhand slots!)
        for (java.util.Map.Entry<Item, Long> req : requiredItems.entrySet()) {
            consumeMainItem(playerInv, req.getKey(), req.getValue().intValue());
        }
        if (type.usesFuel() && recipe.fuelCost() > 0) {
            this.fuel -= recipe.fuelCost();
            markDirty();
            if (world != null) {
                world.updateComparators(pos, getCachedState().getBlock());
            }
        }

        // Respect maxCount when delivering output stacks
        int remaining = recipe.outputCount();
        int maxStack = Math.max(1, outputItem.getMaxCount());
        while (remaining > 0) {
            int batch = Math.min(remaining, maxStack);
            ItemStack result = new ItemStack(outputItem, batch);
            if (!playerInv.insertStack(result)) {
                player.dropItem(result, false);
            }
            remaining -= batch;
        }
        player.currentScreenHandler.sendContentUpdates();

        if (world != null) {
            world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.55f, 1.25f);
        }

        // Award meaningful Tech XP for unique gear/stations, not cheap bulk ammo spam
        int xp = outputItem.getMaxCount() == 1 ? (20 + type.getMaxTier() * 12) : 2;
        ProgressManager.awardXp(player, xp);
        return true;
    }

    public static int countMainItem(PlayerInventory inv, Item target) {
        int total = 0;
        for (int i = 0; i < inv.main.size(); i++) {
            ItemStack stack = inv.main.get(i);
            if (!stack.isEmpty() && stack.isOf(target)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void consumeMainItem(PlayerInventory inv, Item target, int amount) {
        int remaining = amount;
        for (int i = 0; i < inv.main.size() && remaining > 0; i++) {
            ItemStack stack = inv.main.get(i);
            if (!stack.isEmpty() && stack.isOf(target)) {
                int take = Math.min(remaining, stack.getCount());
                stack.decrement(take);
                remaining -= take;
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        Inventories.writeNbt(nbt, inventory);
        nbt.putInt("Fuel", fuel);
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        inventory.clear();
        Inventories.readNbt(nbt, inventory);
        fuel = Math.max(0, Math.min(getStationType().getMaxFuel(), nbt.getInt("Fuel")));
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        buf.writeBlockPos(this.pos);
        buf.writeString(getStationType().getId());
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable(getStationType().getTranslationKey());
    }

    @Nullable
    @Override
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        return new CraftingStationScreenHandler(syncId, playerInventory, this, this.propertyDelegate, this.pos, getStationType());
    }

    // SidedInventory (restrict hoppers to valid fuel items on fueled stations)
    @Override
    public int[] getAvailableSlots(Direction side) {
        return getStationType().usesFuel() ? FUEL_SLOTS : NO_SLOTS;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        return slot == FUEL_SLOT && getStationType().usesFuel() && getFuelValue(getStationType(), stack.getItem()) > 0;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return slot == FUEL_SLOT && getStationType().usesFuel();
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return slot == FUEL_SLOT && getStationType().usesFuel() && getFuelValue(getStationType(), stack.getItem()) > 0;
    }

    @Override
    public int size() { return inventory.size(); }

    @Override
    public boolean isEmpty() { return inventory.get(0).isEmpty(); }

    @Override
    public ItemStack getStack(int slot) { return inventory.get(slot); }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack result = Inventories.splitStack(inventory, slot, amount);
        if (!result.isEmpty()) markDirty();
        return result;
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack result = Inventories.removeStack(inventory, slot);
        if (!result.isEmpty()) markDirty();
        return result;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        if (stack.getCount() > getMaxCountPerStack()) {
            stack.setCount(getMaxCountPerStack());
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
}
