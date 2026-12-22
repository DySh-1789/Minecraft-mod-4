package com.dysh.ironandwyrm.client.gui;

import com.dysh.ironandwyrm.client.ClientPlayerDataCache;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public final class ProgressHudOverlay {
    private ProgressHudOverlay() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(ProgressHudOverlay::render);
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        PlayerProgressData data = ClientPlayerDataCache.getProgress();
        Text lvlText = Text.translatable("hud.iron_and_wyrm.tech_level", data.getTechLevel(), data.getTechXp(), data.getXpForNextLevel());
        int textW = client.textRenderer.getWidth(lvlText);
        Text epText = null;
        if (data.getEngramPoints() > 0) {
            epText = Text.translatable("hud.iron_and_wyrm.engram_points_hint", data.getEngramPoints());
            textW = Math.max(textW, client.textRenderer.getWidth(epText));
        }

        int x = 8;
        int y = 8;
        int boxW = textW + 12;
        int boxH = epText != null ? 28 : 18;

        context.fill(x, y, x + boxW, y + boxH, 0x88141820);
        context.drawBorder(x, y, boxW, boxH, 0xAA4A566B);
        context.drawTextWithShadow(client.textRenderer, lvlText, x + 6, y + 5, 0xFFF2D28B);
        if (epText != null) {
            context.drawTextWithShadow(client.textRenderer, epText, x + 6, y + 16, 0xFF7CE899);
        }
    }
}
