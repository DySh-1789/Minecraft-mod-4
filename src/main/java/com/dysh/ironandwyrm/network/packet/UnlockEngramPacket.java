package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public record UnlockEngramPacket(@Nullable Identifier engramId) implements FabricPacket {
    public static final PacketType<UnlockEngramPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "unlock_engram"),
        buf -> new UnlockEngramPacket(Identifier.tryParse(buf.readString(256)))
    );

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeString(engramId != null ? engramId.toString() : "", 256);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
