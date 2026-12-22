package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.progression.PlayerProgressData;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

import java.util.LinkedHashSet;
import java.util.Set;

public record SyncProgressPacket(PlayerProgressData progress) implements FabricPacket {
    public static final PacketType<SyncProgressPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "sync_progress"),
        SyncProgressPacket::read
    );

    private static SyncProgressPacket read(PacketByteBuf buf) {
        int level = buf.readVarInt();
        int xp = buf.readVarInt();
        int points = buf.readVarInt();
        int count = buf.readVarInt();
        Set<Identifier> unlocked = new LinkedHashSet<>(count);
        for (int i = 0; i < count; i++) {
            unlocked.add(buf.readIdentifier());
        }
        return new SyncProgressPacket(new PlayerProgressData(level, xp, points, unlocked));
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeVarInt(progress.getTechLevel());
        buf.writeVarInt(progress.getTechXp());
        buf.writeVarInt(progress.getEngramPoints());
        Set<Identifier> unlocked = progress.getUnlockedEngrams();
        buf.writeVarInt(unlocked.size());
        for (Identifier id : unlocked) {
            buf.writeIdentifier(id);
        }
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
