package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.faction.FactionId;
import com.dysh.ironandwyrm.faction.FactionReputationData;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;

public record SyncReputationPacket(FactionReputationData reputation) implements FabricPacket {
    private static final int MAX_FACTIONS = FactionId.values().length;
    private static final int MAX_NAME_LENGTH = 64;

    public static final PacketType<SyncReputationPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "sync_reputation"),
        SyncReputationPacket::read
    );

    private static SyncReputationPacket read(PacketByteBuf buf) {
        int rawCount = buf.readVarInt();
        int count = Math.max(0, Math.min(MAX_FACTIONS, rawCount));
        Map<FactionId, Integer> map = new EnumMap<>(FactionId.class);
        for (int i = 0; i < count; i++) {
            FactionId faction = FactionId.fromId(buf.readString(MAX_NAME_LENGTH));
            int value = buf.readVarInt();
            if (faction != null) {
                map.put(faction, value);
            }
        }
        if (rawCount != count && buf.readableBytes() > 0) {
            buf.skipBytes(buf.readableBytes());
        }
        return new SyncReputationPacket(FactionReputationData.fromMap(map));
    }

    @Override
    public void write(PacketByteBuf buf) {
        Map<FactionId, Integer> map = reputation.getAllStandings();
        buf.writeVarInt(map.size());
        for (Map.Entry<FactionId, Integer> entry : map.entrySet()) {
            buf.writeString(entry.getKey().getId(), MAX_NAME_LENGTH);
            buf.writeVarInt(entry.getValue());
        }
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
