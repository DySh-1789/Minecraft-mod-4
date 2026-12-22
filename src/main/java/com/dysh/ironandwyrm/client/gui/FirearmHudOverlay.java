package com.dysh.ironandwyrm.client.gui;

import com.dysh.ironandwyrm.client.FirearmClientState;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import com.dysh.ironandwyrm.weapon.FireMode;
import com.dysh.ironandwyrm.weapon.FirearmProperties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public final class FirearmHudOverlay {
    private FirearmHudOverlay() {
    }

    public static void register() {
        HudRenderCallback.EVENT.register(FirearmHudOverlay::render);
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        int w = client.getWindow().getScaledWidth();
        int h = client.getWindow().getScaledHeight();

        // Arcane Exo shield bar (placed cleanly above air/armor bars)
        if (ArcaneExoArmorItem.hasFullSet(client.player)) {
            ItemStack chest = client.player.getEquippedStack(EquipmentSlot.CHEST);
            float shield = ArcaneExoArmorItem.getShield(chest);
            int emp = ArcaneExoArmorItem.getEmpTicks(chest);
            int barW = 104;
            int bx = (w - barW) / 2;
            int by = h - 62;
            context.fill(bx - 1, by - 1, bx + barW + 1, by + 6, 0xAA0C1018);
            int fillW = (int) (barW * Math.max(0.0f, Math.min(1.0f, shield / ArcaneExoArmorItem.MAX_SHIELD)));
            context.fill(bx, by, bx + fillW, by + 5, emp > 0 ? 0xFFFF5555 : 0xFF5CE1FF);
            if (emp > 0) {
                Text empTxt = Text.translatable("hud.iron_and_wyrm.emp_offline");
                context.drawTextWithShadow(client.textRenderer, empTxt, (w - client.textRenderer.getWidth(empTxt)) / 2, by - 10, 0xFFFF5555);
            }
        }

        ItemStack held = client.player.getMainHandStack();
        if (!(held.getItem() instanceof AbstractFirearmItem firearm)) {
            return;
        }
        FirearmProperties props = firearm.getProperties();

        // Sniper scope vignette ONLY in first-person view
        if (props.hasSniperScope() && client.options.getPerspective().isFirstPerson()
            && FirearmClientState.getAdsProgress(tickDelta) > 0.72f) {
            int cx = w / 2;
            int cy = h / 2;
            int scopeSize = Math.max(8, Math.min(w, h) - 24);
            int half = scopeSize / 2;
            context.fill(0, 0, cx - half, h, 0xEE000000);
            context.fill(cx + half, 0, w, h, 0xEE000000);
            context.fill(cx - half, 0, cx + half, cy - half, 0xEE000000);
            context.fill(cx - half, cy + half, cx + half, h, 0xEE000000);
            context.drawBorder(cx - half, cy - half, scopeSize, scopeSize, 0xFF444A55);
            context.fill(cx - half, cy, cx + half, cy + 1, 0xCC000000);
            context.fill(cx, cy - half, cx + 1, cy + half, 0xCC000000);
            context.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFF3333);
        }

        // Hitmarker flash
        if (FirearmClientState.hitmarkerTicks > 0) {
            int cx = w / 2;
            int cy = h / 2;
            int col = FirearmClientState.hitmarkerCrit ? 0xFFFF4444 : 0xFFFFFFFF;
            context.fill(cx - 7, cy - 7, cx - 3, cy - 6, col);
            context.fill(cx + 4, cy - 7, cx + 8, cy - 6, col);
            context.fill(cx - 7, cy + 6, cx - 3, cy + 7, col);
            context.fill(cx + 4, cy + 6, cx + 8, cy + 7, col);
        }

        // Ammo & FireMode panel (shifted clear of hotbar and EMP label on narrow windows)
        int ammo = AbstractFirearmItem.getAmmo(held, props);
        int reserve = AbstractFirearmItem.countReserveAmmo(client.player.getInventory(), props.ammoType());
        FireMode mode = AbstractFirearmItem.getFireMode(held, props);
        int reloadTicks = AbstractFirearmItem.getReloadTicks(held);

        int panelW = 114;
        int panelH = 38;
        int px = w - panelW - 8;
        int py = (px < (w / 2) + 96) ? (h - panelH - 80) : (h - panelH - 8);
        py = Math.max(4, py);
        context.fill(px, py, px + panelW, py + panelH, 0xAA12161E);
        context.drawBorder(px, py, panelW, panelH, 0xCC4A566B);

        String ammoLine = ammo + " / " + props.magazineSize() + "  [" + reserve + "]";
        context.drawTextWithShadow(client.textRenderer, ammoLine, px + 7, py + 6, ammo == 0 ? 0xFFFF6666 : 0xFFF2E6C2);

        Text modeText = Text.translatable(mode.getTranslationKey());
        context.drawTextWithShadow(client.textRenderer, modeText, px + 7, py + 18, 0xFF7CE8FF);

        if (reloadTicks > 0) {
            float progress = Math.max(0.0f, Math.min(1.0f, 1.0f - (reloadTicks / (float) Math.max(1, props.reloadTicks()))));
            context.fill(px + 7, py + 30, px + 107, py + 34, 0xFF1E222B);
            context.fill(px + 7, py + 30, px + 7 + (int) (100 * progress), py + 34, 0xFFE3B341);
        }
    }
}
