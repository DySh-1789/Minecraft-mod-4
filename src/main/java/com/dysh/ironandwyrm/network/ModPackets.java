package com.dysh.ironandwyrm.network;

import com.dysh.ironandwyrm.block.entity.CraftingStationBlockEntity;
import com.dysh.ironandwyrm.item.armor.ArcaneExoArmorItem;
import com.dysh.ironandwyrm.network.packet.CraftStationRecipePacket;
import com.dysh.ironandwyrm.network.packet.ExoDashPacket;
import com.dysh.ironandwyrm.network.packet.FireWeaponPacket;
import com.dysh.ironandwyrm.network.packet.ReloadWeaponPacket;
import com.dysh.ironandwyrm.network.packet.ToggleFireModePacket;
import com.dysh.ironandwyrm.network.packet.UnlockEngramPacket;
import com.dysh.ironandwyrm.progression.ProgressManager;
import com.dysh.ironandwyrm.screen.CraftingStationScreenHandler;
import com.dysh.ironandwyrm.weapon.AbstractFirearmItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Common/server-only packet receiver registration.
 * Fixes M-4 (null-safe parsed Identifiers) and M-5 (rate limits on ALL 6 C2S packets).
 */
public final class ModPackets {
    private static final Map<UUID, Long> LAST_UNLOCK_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_CRAFT_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_FIRE_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_RELOAD_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_MODE_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_DASH_TICK = new ConcurrentHashMap<>();

    private ModPackets() {
    }

    public static void clearPlayerState(UUID playerId) {
        LAST_UNLOCK_TICK.remove(playerId);
        LAST_CRAFT_TICK.remove(playerId);
        LAST_FIRE_TICK.remove(playerId);
        LAST_RELOAD_TICK.remove(playerId);
        LAST_MODE_TICK.remove(playerId);
        LAST_DASH_TICK.remove(playerId);
    }

    private static boolean canAct(ServerPlayerEntity player) {
        return player != null && !player.isDisconnected() && player.isAlive() && !player.isRemoved() && !player.isSpectator();
    }

    private static boolean allowRate(Map<UUID, Long> map, ServerPlayerEntity player, long minIntervalTicks) {
        long now = player.getWorld().getTime();
        long prev = map.getOrDefault(player.getUuid(), Long.MIN_VALUE);
        if (prev != Long.MIN_VALUE && now >= prev && now - prev < minIntervalTicks) {
            return false;
        }
        map.put(player.getUuid(), now);
        return true;
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(UnlockEngramPacket.TYPE, (packet, player, responseSender) -> {
            MinecraftServer server = player.getServer();
            if (server == null || packet.engramId() == null) return;
            server.execute(() -> {
                if (canAct(player) && allowRate(LAST_UNLOCK_TICK, player, 4L)) {
                    ProgressManager.tryUnlock(player, packet.engramId());
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(CraftStationRecipePacket.TYPE, (packet, player, responseSender) -> {
            MinecraftServer server = player.getServer();
            if (server == null || packet.recipeId() == null || packet.stationPos() == null) return;
            server.execute(() -> {
                if (!canAct(player) || !allowRate(LAST_CRAFT_TICK, player, 3L)) {
                    return;
                }
                BlockPos pos = packet.stationPos();
                if (!player.getWorld().isChunkLoaded(pos) || player.squaredDistanceTo(Vec3d.ofCenter(pos)) > 64.0) {
                    return;
                }
                if (!(player.currentScreenHandler instanceof CraftingStationScreenHandler handler)
                    || !handler.getStationPos().equals(pos)
                    || !handler.canUse(player)) {
                    return;
                }
                BlockEntity be = player.getWorld().getBlockEntity(pos);
                if (be instanceof CraftingStationBlockEntity stationBe) {
                    stationBe.tryCraft(player, packet.recipeId());
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(FireWeaponPacket.TYPE, (packet, player, responseSender) -> {
            MinecraftServer server = player.getServer();
            if (server == null) return;
            server.execute(() -> {
                if (!canAct(player) || !allowRate(LAST_FIRE_TICK, player, 1L)) {
                    return;
                }
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.tryFire(player, held, packet.aiming());
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ReloadWeaponPacket.TYPE, (packet, player, responseSender) -> {
            MinecraftServer server = player.getServer();
            if (server == null) return;
            server.execute(() -> {
                if (!canAct(player) || !allowRate(LAST_RELOAD_TICK, player, 5L)) {
                    return;
                }
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.startReload(player, held);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ToggleFireModePacket.TYPE, (packet, player, responseSender) -> {
            MinecraftServer server = player.getServer();
            if (server == null) return;
            server.execute(() -> {
                if (!canAct(player) || !allowRate(LAST_MODE_TICK, player, 4L)) {
                    return;
                }
                ItemStack held = player.getMainHandStack();
                if (held.getItem() instanceof AbstractFirearmItem firearm) {
                    firearm.cycleFireMode(player, held);
                }
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(ExoDashPacket.TYPE, (packet, player, responseSender) -> {
            MinecraftServer server = player.getServer();
            if (server == null) return;
            server.execute(() -> {
                if (canAct(player) && allowRate(LAST_DASH_TICK, player, 4L)) {
                    ArcaneExoArmorItem.performDash(player);
                }
            });
        });
    }
}
