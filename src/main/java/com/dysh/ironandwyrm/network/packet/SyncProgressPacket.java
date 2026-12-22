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
    private static final int MAX_ENGRAMS = 1024;
    private static final int MAX_ID_LENGTH = 256;

    public static final PacketType<SyncProgressPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "sync_progress"),
        SyncProgressPacket::read
    );

    private static SyncProgressPacket read(PacketByteBuf buf) {
        int level = buf.readVarInt();
        int xp = buf.readVarInt();
        int points = buf.readVarInt();
        int rawCount = buf.readVarInt();
        int count = Math.max(0, Math.min(MAX_ENGRAMS, rawCount));
        Set<Identifier> unlocked = new LinkedHashSet<>(count);
        for (int i = 0; i < count; i++) {
            Identifier parsed = Identifier.tryParse(buf.readString(MAX_ID_LENGTH));
            if (parsed != null) {
                unlocked.add(parsed);
            }
        }
        if (rawCount != count && buf.readableBytes() > 0) {
            buf.skipBytes(buf.readableBytes());
        }
        return new SyncProgressPacket(new PlayerProgressData(level, xp, points, unlocked));
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeVarInt(progress.getTechLevel());
        buf.writeVarInt(progress.getTechXp());
        buf.writeVarInt(progress.getEngramPoints());
        Set<Identifier> unlocked = progress.getUnlockedEngrams();
        int count = Math.min(MAX_ENGRAMS, unlocked.size());
        buf.writeVarInt(count);
        int written = 0;
        for (Identifier id : unlocked) {
            if (written >= count) break;
            buf.writeString(id.toString(), MAX_ID_LENGTH);
            written++;
        }
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
