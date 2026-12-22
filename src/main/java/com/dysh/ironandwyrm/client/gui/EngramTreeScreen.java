package com.dysh.ironandwyrm.client.gui;

import com.dysh.ironandwyrm.client.ClientPlayerDataCache;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionRank;
import com.dysh.ironandwyrm.faction.FactionReputationData;
import com.dysh.ironandwyrm.network.packet.UnlockEngramPacket;
import com.dysh.ironandwyrm.progression.EngramDefinition;
import com.dysh.ironandwyrm.progression.EngramRegistry;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import com.dysh.ironandwyrm.progression.ProgressManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

@Environment(EnvType.CLIENT)
public class EngramTreeScreen extends Screen {
    private static final int PANEL_W = 320;
    private static final int PANEL_H = 228;
    private static final int VISIBLE_ROWS = 6;

    private int selectedTier = 1;
    private int scrollOffset = 0;
    private Identifier selectedEngramId = null;
    private ButtonWidget unlockButton;

    public EngramTreeScreen() {
        super(Text.translatable("screen.iron_and_wyrm.engrams"));
    }

    @Override
    protected void init() {
        super.init();
        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;

        // Tier tabs 1..4
        for (int tier = 1; tier <= 4; tier++) {
            final int t = tier;
            this.addDrawableChild(ButtonWidget.builder(
                Text.translatable("screen.iron_and_wyrm.tier_tab", t),
                btn -> {
                    this.selectedTier = t;
                    this.scrollOffset = 0;
                    List<EngramDefinition> defs = EngramRegistry.getByTier(t);
                    this.selectedEngramId = defs.isEmpty() ? null : defs.get(0).id();
                }
            ).dimensions(left + 8 + (tier - 1) * 77, top + 24, 73, 18).build());
        }

        List<EngramDefinition> initial = EngramRegistry.getByTier(selectedTier);
        int maxScroll = Math.max(0, initial.size() - VISIBLE_ROWS);
        this.scrollOffset = Math.max(0, Math.min(maxScroll, this.scrollOffset));
        boolean validInTier = selectedEngramId != null
            && EngramRegistry.get(selectedEngramId).map(d -> d.tier() == selectedTier).orElse(false);
        if (!validInTier) {
            selectedEngramId = initial.isEmpty() ? null : initial.get(0).id();
        }

        this.unlockButton = this.addDrawableChild(ButtonWidget.builder(
            Text.translatable("screen.iron_and_wyrm.unlock"),
            btn -> {
                if (selectedEngramId != null) {
                    ClientPlayNetworking.send(new UnlockEngramPacket(selectedEngramId));
                }
            }
        ).dimensions(left + 182, top + PANEL_H - 42, 130, 18).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        List<EngramDefinition> tierEngrams = EngramRegistry.getByTier(selectedTier);
        int maxScroll = Math.max(0, tierEngrams.size() - VISIBLE_ROWS);
        if (maxScroll > 0 && verticalAmount != 0.0) {
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (button != 0) {
            return false;
        }
        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;
        List<EngramDefinition> tierEngrams = EngramRegistry.getByTier(selectedTier);

        int listX = left + 8;
        int listY = top + 48;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int idx = scrollOffset + row;
            if (idx >= tierEngrams.size()) {
                break;
            }
            int rowY = listY + row * 22;
            if (mouseX >= listX && mouseX <= listX + 162 && mouseY >= rowY && mouseY <= rowY + 20) {
                this.selectedEngramId = tierEngrams.get(idx).id();
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        this.drawPanel(context);
        this.updateUnlockButtonState();
        // Draw child ButtonWidgets on top of the panel!
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawPanel(DrawContext context) {
        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;
        PlayerProgressData progress = ClientPlayerDataCache.getProgress();
        FactionReputationData rep = ClientPlayerDataCache.getReputation();

        // Main dark steel panel
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE181B22);
        context.drawBorder(left, top, PANEL_W, PANEL_H, 0xFF4A566B);

        // Header bar: Title + Level + Engram Points (clipped so title never overlaps statsText)
        Text statsText = Text.translatable(
            "screen.iron_and_wyrm.progress_header",
            progress.getTechLevel(),
            progress.getTechXp(),
            progress.getXpForNextLevel(),
            progress.getEngramPoints()
        );
        int statsW = this.textRenderer.getWidth(statsText);
        int maxTitleW = Math.max(40, PANEL_W - statsW - 26);
        String titleClipped = this.textRenderer.trimToWidth(this.title.getString(), maxTitleW);
        context.drawTextWithShadow(this.textRenderer, titleClipped, left + 10, top + 8, 0xFFF2D28B);
        context.drawTextWithShadow(
            this.textRenderer,
            statsText,
            left + PANEL_W - statsW - 10,
            top + 8,
            0xFF9EE4FF
        );

        // Left scrollable list: engrams in selected tier
        List<EngramDefinition> tierEngrams = EngramRegistry.getByTier(selectedTier);
        int listX = left + 8;
        int listY = top + 48;
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int i = scrollOffset + row;
            if (i >= tierEngrams.size()) {
                break;
            }
            EngramDefinition def = tierEngrams.get(i);
            int rowY = listY + row * 22;
            boolean selected = def.id().equals(selectedEngramId);
            boolean unlocked = progress.hasEngram(def.id());
            ProgressManager.UnlockResult status = ProgressManager.evaluateUnlock(progress, def);

            int bg = selected ? 0xFF2D384C : 0xFF212630;
            int border = unlocked ? 0xFF4FB86D : (status == ProgressManager.UnlockResult.SUCCESS ? 0xFFE3B341 : 0xFF3E4554);
            context.fill(listX, rowY, listX + 162, rowY + 20, bg);
            context.drawBorder(listX, rowY, 162, 20, border);

            Item icon = Registries.ITEM.get(def.iconItem());
            context.drawItem(new ItemStack(icon), listX + 2, rowY + 2);

            String label = this.textRenderer.trimToWidth(Text.translatable(def.getTranslationKey()).getString(), 134);
            int nameColor = unlocked ? 0xFF7CE899 : 0xFFE6E9F0;
            context.drawTextWithShadow(this.textRenderer, label, listX + 22, rowY + 6, nameColor);
        }

        // Scroll indicator
        if (tierEngrams.size() > VISIBLE_ROWS) {
            int trackX = listX + 165;
            int trackY = listY;
            int trackH = VISIBLE_ROWS * 22 - 2;
            context.fill(trackX, trackY, trackX + 3, trackY + trackH, 0xFF141820);
            int thumbH = Math.max(16, trackH * VISIBLE_ROWS / tierEngrams.size());
            int maxScroll = tierEngrams.size() - VISIBLE_ROWS;
            int thumbY = trackY + (trackH - thumbH) * scrollOffset / maxScroll;
            context.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, 0xFF7C94BA);
        }

        // Right details panel
        int detailX = left + 182;
        int detailY = top + 48;
        int detailW = 130;
        int detailH = PANEL_H - 96;
        context.fill(detailX, detailY, detailX + detailW, detailY + detailH, 0xFF1E232D);
        context.drawBorder(detailX, detailY, detailW, detailH, 0xFF3E4554);

        EngramDefinition selectedDef = selectedEngramId != null ? EngramRegistry.get(selectedEngramId).orElse(null) : null;
        if (selectedDef != null) {
            int y = detailY + 6;
            String titleStr = this.textRenderer.trimToWidth(Text.translatable(selectedDef.getTranslationKey()).getString(), detailW - 12);
            context.drawTextWithShadow(this.textRenderer, titleStr, detailX + 6, y, 0xFFFFD873);
            y += 13;
            context.drawTextWithShadow(
                this.textRenderer,
                Text.translatable(selectedDef.branch().getTranslationKey()),
                detailX + 6, y, selectedDef.branch().getAccentColor()
            );
            y += 12;
            context.drawTextWithShadow(
                this.textRenderer,
                Text.translatable("screen.iron_and_wyrm.req_level", selectedDef.requiredLevel()),
                detailX + 6, y, progress.getTechLevel() >= selectedDef.requiredLevel() ? 0xFF88E09B : 0xFFE06C6C
            );
            y += 11;
            context.drawTextWithShadow(
                this.textRenderer,
                Text.translatable("screen.iron_and_wyrm.cost_points", selectedDef.pointCost()),
                detailX + 6, y, progress.getEngramPoints() >= selectedDef.pointCost() ? 0xFF88E09B : 0xFFE06C6C
            );
            y += 13;
            if (!selectedDef.prerequisites().isEmpty()) {
                context.drawTextWithShadow(this.textRenderer, Text.translatable("screen.iron_and_wyrm.prereqs"), detailX + 6, y, 0xFFB5BECC);
                y += 10;
                for (Identifier pre : selectedDef.prerequisites()) {
                    if (y + 10 > detailY + detailH - 4) break;
                    boolean met = progress.hasEngram(pre);
                    String preName = EngramRegistry.get(pre)
                        .map(d -> Text.translatable(d.getTranslationKey()).getString())
                        .orElse(pre.getPath());
                    preName = this.textRenderer.trimToWidth(preName, detailW - 16);
                    context.drawTextWithShadow(this.textRenderer, "- " + preName, detailX + 6, y, met ? 0xFF7CE899 : 0xFFE06C6C);
                    y += 10;
                }
            }
        }

        // Bottom faction reputation strip (separated below Unlock button and clipped inside panel bounds)
        FactionId[] factions = FactionId.values();
        int repY = top + PANEL_H - 16;
        int repX = left + 10;
        int availableW = PANEL_W - 20;
        int colGap = 8;
        int maxChunkW = factions.length > 0 ? Math.max(32, (availableW - colGap * (factions.length - 1)) / factions.length) : availableW;
        for (FactionId faction : factions) {
            int val = rep.getReputation(faction);
            FactionRank rank = rep.getRank(faction);
            String chunk = Text.translatable(faction.getTranslationKey()).getString() + ": " + val;
            String clipped = this.textRenderer.trimToWidth(chunk, maxChunkW);
            context.drawTextWithShadow(this.textRenderer, clipped, repX, repY, rank.getColor());
            repX += maxChunkW + colGap;
        }
    }

    private void updateUnlockButtonState() {
        if (this.unlockButton == null) {
            return;
        }
        PlayerProgressData progress = ClientPlayerDataCache.getProgress();
        EngramDefinition selectedDef = selectedEngramId != null ? EngramRegistry.get(selectedEngramId).orElse(null) : null;
        if (selectedDef != null) {
            ProgressManager.UnlockResult eval = ProgressManager.evaluateUnlock(progress, selectedDef);
            this.unlockButton.active = eval == ProgressManager.UnlockResult.SUCCESS;
            this.unlockButton.setMessage(switch (eval) {
                case ALREADY_UNLOCKED -> Text.translatable("screen.iron_and_wyrm.unlocked");
                case SUCCESS -> Text.translatable("screen.iron_and_wyrm.unlock");
                default -> Text.translatable("screen.iron_and_wyrm.locked");
            });
        } else {
            this.unlockButton.active = false;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
