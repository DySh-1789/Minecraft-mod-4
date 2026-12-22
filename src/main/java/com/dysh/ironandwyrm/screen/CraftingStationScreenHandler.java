package com.dysh.ironandwyrm.screen;

import com.dysh.ironandwyrm.block.entity.CraftingStationBlockEntity;
import com.dysh.ironandwyrm.recipe.StationType;
import com.dysh.ironandwyrm.registry.ModScreenHandlers;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.math.BlockPos;

public class CraftingStationScreenHandler extends ScreenHandler {
    private final Inventory stationInventory;
    private final PropertyDelegate propertyDelegate;
    private final BlockPos stationPos;
    private final StationType stationType;

    public CraftingStationScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
        this(
            syncId,
            playerInventory,
            new SimpleInventory(1),
            new ArrayPropertyDelegate(2),
            buf.readBlockPos(),
            StationType.fromId(buf.readString(64))
        );
    }

    public CraftingStationScreenHandler(
        int syncId,
        PlayerInventory playerInventory,
        Inventory stationInventory,
        PropertyDelegate propertyDelegate,
        BlockPos stationPos,
        StationType stationType
    ) {
        super(ModScreenHandlers.CRAFTING_STATION, syncId);
        checkSize(stationInventory, 1);
        this.stationInventory = stationInventory;
        this.propertyDelegate = propertyDelegate;
        this.stationPos = stationPos;
        this.stationType = stationType;

        stationInventory.onOpen(playerInventory.player);
        addProperties(propertyDelegate);

        // Fuel slot (active for Fabricator & Arcane Replicator)
        if (stationType.usesFuel()) {
            this.addSlot(new Slot(stationInventory, CraftingStationBlockEntity.FUEL_SLOT, 198, 22) {
                @Override
                public boolean canInsert(ItemStack stack) {
                    return CraftingStationBlockEntity.getFuelValue(stationType, stack.getItem()) > 0;
                }
            });
        }

        // Player inventory (aligned to bottom of 230x214 panel)
        int invX = 35;
        int invY = 132;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, invX + col * 18, invY + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, invX + col * 18, invY + 58));
        }
    }

    public BlockPos getStationPos() {
        return stationPos;
    }

    public StationType getStationType() {
        return stationType;
    }

    public int getFuel() {
        return propertyDelegate.get(0);
    }

    public int getMaxFuel() {
        return Math.max(1, propertyDelegate.get(1));
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot != null && slot.hasStack()) {
            ItemStack original = slot.getStack();
            newStack = original.copy();
            int fuelOffset = stationType.usesFuel() ? 1 : 0;
            if (stationType.usesFuel() && slotIndex == 0) {
                if (!this.insertItem(original, fuelOffset, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (stationType.usesFuel()
                && CraftingStationBlockEntity.getFuelValue(stationType, original.getItem()) > 0) {
                if (!this.insertItem(original, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }
            if (original.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        return newStack;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return this.stationInventory.canPlayerUse(player);
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.stationInventory.onClose(player);
    }
}
