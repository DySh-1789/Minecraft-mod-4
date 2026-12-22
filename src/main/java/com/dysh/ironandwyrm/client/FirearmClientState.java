package com.dysh.ironandwyrm.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public final class FirearmClientState {
    public static boolean isAiming = false;
    public static float prevAdsProgress = 0.0f;
    public static float adsProgress = 0.0f;
    public static float prevRecoilKick = 0.0f;
    public static float recoilKick = 0.0f;
    public static int hitmarkerTicks = 0;
    public static boolean hitmarkerCrit = false;
    public static int burstShotsRemaining = 0;
    public static int burstCooldown = 0;
    public static int nextShotCooldown = 0;

    private FirearmClientState() {
    }

    public static void tick() {
        if (MinecraftClient.getInstance().isPaused()) {
            return;
        }
        prevAdsProgress = adsProgress;
        prevRecoilKick = recoilKick;

        float targetAds = isAiming ? 1.0f : 0.0f;
        adsProgress += (targetAds - adsProgress) * 0.38f;
        if (Math.abs(adsProgress - targetAds) < 0.01f) {
            adsProgress = targetAds;
        }
        recoilKick *= 0.65f;
        if (recoilKick < 0.005f) {
            recoilKick = 0.0f;
        }
        if (hitmarkerTicks > 0) {
            hitmarkerTicks--;
        }
        if (burstCooldown > 0) {
            burstCooldown--;
        }
        if (nextShotCooldown > 0) {
            nextShotCooldown--;
        }
    }

    public static float getAdsProgress(float tickDelta) {
        return MathHelper.lerp(tickDelta, prevAdsProgress, adsProgress);
    }

    public static float getRecoilKick(float tickDelta) {
        return MathHelper.lerp(tickDelta, prevRecoilKick, recoilKick);
    }

    public static void onWeaponFired(float pitchKick, float yawKick, boolean hit, boolean crit) {
        recoilKick = Math.min(1.0f, recoilKick + 0.55f);
        if (hit) {
            hitmarkerTicks = 6;
            hitmarkerCrit = crit;
        }
        if (!Float.isFinite(pitchKick) || !Float.isFinite(yawKick)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.setPitch(Math.max(-90.0f, Math.min(90.0f, client.player.getPitch() - pitchKick)));
            client.player.setYaw(client.player.getYaw() + yawKick);
        }
    }

    public static void reset() {
        isAiming = false;
        prevAdsProgress = 0.0f;
        adsProgress = 0.0f;
        prevRecoilKick = 0.0f;
        recoilKick = 0.0f;
        hitmarkerTicks = 0;
        hitmarkerCrit = false;
        burstShotsRemaining = 0;
        burstCooldown = 0;
        nextShotCooldown = 0;
    }
}
