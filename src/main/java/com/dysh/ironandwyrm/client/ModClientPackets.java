package com.dysh.ironandwyrm.client;

import com.dysh.ironandwyrm.network.packet.SyncProgressPacket;
import com.dysh.ironandwyrm.network.packet.SyncReputationPacket;
import com.dysh.ironandwyrm.network.packet.TracerEffectPacket;
import com.dysh.ironandwyrm.network.packet.WeaponFiredPacket;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client-only S2C packet registration isolated from common/server bytecode.
 */
@Environment(EnvType.CLIENT)
public final class ModClientPackets {
    private ModClientPackets() {
    }

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(SyncProgressPacket.TYPE, (packet, player, responseSender) ->
            ClientPlayerDataCache.setProgress(packet.progress())
        );

        ClientPlayNetworking.registerGlobalReceiver(SyncReputationPacket.TYPE, (packet, player, responseSender) ->
            ClientPlayerDataCache.setReputation(packet.reputation())
        );

        ClientPlayNetworking.registerGlobalReceiver(WeaponFiredPacket.TYPE, (packet, player, responseSender) ->
            FirearmClientState.onWeaponFired(packet.recoilPitch(), packet.recoilYaw(), packet.hitEntity(), packet.criticalHit())
        );

        ClientPlayNetworking.registerGlobalReceiver(TracerEffectPacket.TYPE, (packet, player, responseSender) ->
            ClientTracerManager.addTracer(
                packet.startX(), packet.startY(), packet.startZ(),
                packet.endX(), packet.endY(), packet.endZ(),
                packet.colorArgb(), packet.impactBlock()
            )
        );

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientPlayerDataCache.reset();
            FirearmClientState.reset();
            ClientTracerManager.clear();
        });
    }
}
