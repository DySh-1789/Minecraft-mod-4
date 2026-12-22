package com.dysh.ironandwyrm.client.gui;

import com.dysh.ironandwyrm.block.entity.CraftingStationBlockEntity;
import com.dysh.ironandwyrm.client.ClientPlayerDataCache;
import com.dysh.ironandwyrm.network.packet.CraftStationRecipePacket;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import com.dysh.ironandwyrm.progression.ProgressManager;
import com.dysh.ironandwyrm.recipe.StationRecipe;
import com.dysh.ironandwyrm.recipe.StationRecipeManager;
import com.dysh.ironandwyrm.screen.CraftingStationScreenHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

import java.util.List;

@Environment(EnvType.CLIENT)
public class CraftingStationScreen extends HandledScreen<CraftingStationScreenHandler> {
    private static final int VISIBLE_ROWS = 5;
    private List<StationRecipe> recipes = List.of();
    private List<ItemStack> recipeIcons = List.of();
    private int selectedIndex = 0;
    private int scrollOffset = 0;
    private ButtonWidget craftButton;

    public CraftingStationScreen(CraftingStationScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 230;
        this.backgroundHeight = 214;
        this.playerInventoryTitleX = 35;
        this.playerInventoryTitleY = 121;
    }

    @Override
    protected void init() {
        super.init();
        this.recipes = StationRecipeManager.getForStation(this.handler.getStationType());
        this.recipeIcons = this.recipes.stream()
            .map(r -> new ItemStack(Registries.ITEM.get(r.outputItem()), r.outputCount()))
            .toList();
        if (this.selectedIndex >= this.recipes.size()) {
            this.selectedIndex = 0;
        }
        int maxScroll = Math.max(0, this.recipes.size() - VISIBLE_ROWS);
        this.scrollOffset = Math.max(0, Math.min(maxScroll, this.scrollOffset));

        this.craftButton = this.addDrawableChild(ButtonWidget.builder(
            Text.translatable("screen.iron_and_wyrm.craft"),
            btn -> {
                if (selectedIndex >= 0 && selectedIndex < recipes.size()) {
                    StationRecipe recipe = recipes.get(selectedIndex);
                    ClientPlayNetworking.send(new CraftStationRecipePacket(this.handler.getStationPos(), recipe.id()));
                }
            }
        ).dimensions(this.x + 126, this.y + 98, 94, 18).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int maxScroll = Math.max(0, recipes.size() - VISIBLE_ROWS);
        if (maxScroll > 0 && verticalAmount != 0.0) {
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int listX = this.x + 8;
            int listY = this.y + 20;
            for (int row = 0; row < VISIBLE_ROWS; row++) {
                int idx = scrollOffset + row;
                if (idx >= recipes.size()) break;
                int rowY = listY + row * 20;
                if (mouseX >= listX && mouseX <= listX + 112 && mouseY >= rowY && mouseY <= rowY + 18) {
                    this.selectedIndex = idx;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int left = this.x;
        int top = this.y;

        // Outer frame
        context.fill(left, top, left + this.backgroundWidth, top + this.backgroundHeight, 0xEE1A1E26);
        context.drawBorder(left, top, this.backgroundWidth, this.backgroundHeight, 0xFF54627A);

        // Slot backgrounds
        for (Slot slot : this.handler.slots) {
            context.fill(left + slot.x - 1, top + slot.y - 1, left + slot.x + 17, top + slot.y + 17, 0xFF282E3A);
            context.drawBorder(left + slot.x - 1, top + slot.y - 1, 18, 18, 0xFF475166);
        }

        // Fuel bar for Fabricator / Arcane Replicator
        if (this.handler.getStationType().usesFuel()) {
            int barX = left + 126;
            int barY = top + 24;
            int barW = 64;
            int barH = 10;
            context.fill(barX, barY, barX + barW, barY + barH, 0xFF101318);
            int maxFuel = this.handler.getMaxFuel();
            int filled = maxFuel > 0 ? (int) ((double) this.handler.getFuel() / maxFuel * barW) : 0;
            filled = Math.max(0, Math.min(barW, filled));
            int fuelColor = this.handler.getStationType().getMaxTier() >= 4 ? 0xFF8C52FF : 0xFFE38B29;
            context.fill(barX, barY, barX + filled, barY + barH, fuelColor);
            context.drawBorder(barX, barY, barW, barH, 0xFF4E5B73);
        }

        // Recipe list (scrollable)
        PlayerProgressData progress = ClientPlayerDataCache.getProgress();
        int listX = left + 8;
        int listY = top + 20;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int i = scrollOffset + row;
            if (i >= recipes.size()) break;
            StationRecipe recipe = recipes.get(i);
            int rowY = listY + row * 20;
            boolean unlocked = ProgressManager.hasRecipeAccess(progress, recipe.requiredEngram());
            int bg = (i == selectedIndex) ? 0xFF303C52 : 0xFF222733;
            int border = unlocked ? 0xFF4FB86D : 0xFF994444;
            context.fill(listX, rowY, listX + 112, rowY + 18, bg);
            context.drawBorder(listX, rowY, 112, 18, border);

            ItemStack icon = i < recipeIcons.size() ? recipeIcons.get(i) : ItemStack.EMPTY;
            context.drawItem(icon, listX + 1, rowY + 1);
            String name = this.textRenderer.trimToWidth(icon.getName().getString(), 86);
            context.drawTextWithShadow(this.textRenderer, name, listX + 20, rowY + 5, unlocked ? 0xFFE8ECF5 : 0xFF9E7B7B);
        }

        // Scroll indicator
        if (recipes.size() > VISIBLE_ROWS) {
            int trackX = listX + 114;
            int trackY = listY;
            int trackH = VISIBLE_ROWS * 20 - 2;
            context.fill(trackX, trackY, trackX + 2, trackY + trackH, 0xFF141820);
            int thumbH = Math.max(12, trackH * VISIBLE_ROWS / recipes.size());
            int maxScroll = recipes.size() - VISIBLE_ROWS;
            int thumbY = trackY + (trackH - thumbH) * scrollOffset / maxScroll;
            context.fill(trackX, thumbY, trackX + 2, thumbY + thumbH, 0xFF7C94BA);
        }

        // Selected recipe details
        if (selectedIndex >= 0 && selectedIndex < recipes.size() && this.client != null && this.client.player != null) {
            StationRecipe recipe = recipes.get(selectedIndex);
            boolean unlocked = ProgressManager.hasRecipeAccess(progress, recipe.requiredEngram());
            boolean hasFuel = !this.handler.getStationType().usesFuel() || this.handler.getFuel() >= recipe.fuelCost();
            boolean hasAllIngredients = true;

            int maxIngBottom = (this.handler.getStationType().usesFuel() && recipe.fuelCost() > 0) ? (top + 84) : (top + 96);
            int ingY = top + 42;
            int drawn = 0;
            for (StationRecipe.IngredientEntry entry : recipe.ingredients()) {
                Item item = Registries.ITEM.get(entry.itemId());
                int owned = CraftingStationBlockEntity.countMainItem(this.client.player.getInventory(), item);
                boolean enough = owned >= entry.count();
                if (!enough) {
                    hasAllIngredients = false;
                }
                if (ingY + 10 <= maxIngBottom) {
                    String suffix = " " + owned + "/" + entry.count();
                    int maxNameW = Math.max(24, 94 - this.textRenderer.getWidth(suffix));
                    String line = this.textRenderer.trimToWidth(item.getName().getString(), maxNameW) + suffix;
                    context.drawTextWithShadow(this.textRenderer, line, left + 126, ingY, enough ? 0xFF7CE899 : 0xFFE06C6C);
                    ingY += 11;
                    drawn++;
                }
            }
            if (drawn < recipe.ingredients().size() && ingY <= maxIngBottom) {
                context.drawTextWithShadow(this.textRenderer, "+" + (recipe.ingredients().size() - drawn) + "...", left + 126, ingY, 0xFF9EA8BC);
            }
            if (this.handler.getStationType().usesFuel() && recipe.fuelCost() > 0) {
                context.drawTextWithShadow(
                    this.textRenderer,
                    Text.translatable("screen.iron_and_wyrm.fuel_cost", recipe.fuelCost()),
                    left + 126, top + 86,
                    hasFuel ? 0xFF9EE4FF : 0xFFE06C6C
                );
            }

            if (this.craftButton != null) {
                this.craftButton.active = unlocked && hasFuel && hasAllIngredients;
                this.craftButton.setMessage(unlocked
                    ? Text.translatable("screen.iron_and_wyrm.craft")
                    : Text.translatable("screen.iron_and_wyrm.engram_required"));
            }
        } else if (this.craftButton != null) {
            this.craftButton.active = false;
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawTextWithShadow(this.textRenderer, this.title, 8, 7, 0xFFF2D28B);
        context.drawTextWithShadow(this.textRenderer, this.playerInventoryTitle, this.playerInventoryTitleX, this.playerInventoryTitleY, 0xFFB5BECC);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }
}
