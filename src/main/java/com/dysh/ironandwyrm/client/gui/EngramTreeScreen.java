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
    private static final int PANEL_W = 310;
    private static final int PANEL_H = 220;

    private int selectedTier = 1;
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
                    List<EngramDefinition> defs = EngramRegistry.getByTier(t);
                    this.selectedEngramId = defs.isEmpty() ? null : defs.get(0).id();
                }
            ).dimensions(left + 8 + (tier - 1) * 74, top + 24, 70, 18).build());
        }

        List<EngramDefinition> initial = EngramRegistry.getByTier(selectedTier);
        if (selectedEngramId == null && !initial.isEmpty()) {
            selectedEngramId = initial.get(0).id();
        }

        this.unlockButton = this.addDrawableChild(ButtonWidget.builder(
            Text.translatable("screen.iron_and_wyrm.unlock"),
            btn -> {
                if (selectedEngramId != null) {
                    ClientPlayNetworking.send(new UnlockEngramPacket(selectedEngramId));
                }
            }
        ).dimensions(left + 178, top + PANEL_H - 28, 122, 20).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;
        List<EngramDefinition> tierEngrams = EngramRegistry.getByTier(selectedTier);

        int listX = left + 8;
        int listY = top + 48;
        for (int i = 0; i < tierEngrams.size(); i++) {
            int rowY = listY + i * 22;
            if (rowY + 20 > top + PANEL_H - 34) {
                break;
            }
            if (mouseX >= listX && mouseX <= listX + 162 && mouseY >= rowY && mouseY <= rowY + 20) {
                this.selectedEngramId = tierEngrams.get(i).id();
                return true;
            }
        }
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int left = (this.width - PANEL_W) / 2;
        int top = (this.height - PANEL_H) / 2;
        PlayerProgressData progress = ClientPlayerDataCache.getProgress();
        FactionReputationData rep = ClientPlayerDataCache.getReputation();

        // Main dark steel panel
        context.fill(left, top, left + PANEL_W, top + PANEL_H, 0xEE181B22);
        context.drawBorder(left, top, PANEL_W, PANEL_H, 0xFF4A566B);

        // Header bar: Title + Level + Engram Points
        context.drawTextWithShadow(this.textRenderer, this.title, left + 10, top + 8, 0xFFF2D28B);
        Text statsText = Text.translatable(
            "screen.iron_and_wyrm.progress_header",
            progress.getTechLevel(),
            progress.getTechXp(),
            progress.getXpForNextLevel(),
            progress.getEngramPoints()
        );
        context.drawTextWithShadow(
            this.textRenderer,
            statsText,
            left + PANEL_W - this.textRenderer.getWidth(statsText) - 10,
            top + 8,
            0xFF9EE4FF
        );

        // Left list: engrams in selected tier
        List<EngramDefinition> tierEngrams = EngramRegistry.getByTier(selectedTier);
        int listX = left + 8;
        int listY = top + 48;
        for (int i = 0; i < tierEngrams.size(); i++) {
            EngramDefinition def = tierEngrams.get(i);
            int rowY = listY + i * 22;
            if (rowY + 20 > top + PANEL_H - 34) {
                break;
            }
            boolean selected = def.id().equals(selectedEngramId);
            boolean unlocked = progress.hasEngram(def.id());
            ProgressManager.UnlockResult status = ProgressManager.evaluateUnlock(progress, def);

            int bg = selected ? 0xFF2D384C : 0xFF212630;
            int border = unlocked ? 0xFF4FB86D : (status == ProgressManager.UnlockResult.SUCCESS ? 0xFFE3B341 : 0xFF3E4554);
            context.fill(listX, rowY, listX + 162, rowY + 20, bg);
            context.drawBorder(listX, rowY, 162, 20, border);

            Item icon = Registries.ITEM.get(def.iconItem());
            context.drawItem(new ItemStack(icon), listX + 2, rowY + 2);

            String label = Text.translatable(def.getTranslationKey()).getString();
            if (this.textRenderer.getWidth(label) > 122) {
                label = this.textRenderer.trimToWidth(label, 118) + "...";
            }
            int nameColor = unlocked ? 0xFF7CE899 : 0xFFE6E9F0;
            context.drawTextWithShadow(this.textRenderer, label, listX + 22, rowY + 6, nameColor);
        }

        // Right details panel
        int detailX = left + 178;
        int detailY = top + 48;
        int detailW = 122;
        int detailH = PANEL_H - 82;
        context.fill(detailX, detailY, detailX + detailW, detailY + detailH, 0xFF1E232D);
        context.drawBorder(detailX, detailY, detailW, detailH, 0xFF3E4554);

        EngramDefinition selectedDef = selectedEngramId != null ? EngramRegistry.get(selectedEngramId).orElse(null) : null;
        if (selectedDef != null) {
            int y = detailY + 6;
            context.drawTextWithShadow(this.textRenderer, Text.translatable(selectedDef.getTranslationKey()), detailX + 6, y, 0xFFFFD873);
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
                    boolean met = progress.hasEngram(pre);
                    String preName = EngramRegistry.get(pre)
                        .map(d -> Text.translatable(d.getTranslationKey()).getString())
                        .orElse(pre.getPath());
                    preName = this.textRenderer.trimToWidth(preName, detailW - 14);
                    context.drawTextWithShadow(this.textRenderer, "- " + preName, detailX + 6, y, met ? 0xFF7CE899 : 0xFFE06C6C);
                    y += 10;
                }
            }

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

        // Bottom faction reputation strip
        int repY = top + PANEL_H - 22;
        int repX = left + 10;
        for (FactionId faction : FactionId.values()) {
            int val = rep.getReputation(faction);
            FactionRank rank = rep.getRank(faction);
            String chunk = Text.translatable(faction.getTranslationKey()).getString() + ": " + val;
            context.drawTextWithShadow(this.textRenderer, chunk, repX, repY, rank.getColor());
            repX += this.textRenderer.getWidth(chunk) + 10;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
