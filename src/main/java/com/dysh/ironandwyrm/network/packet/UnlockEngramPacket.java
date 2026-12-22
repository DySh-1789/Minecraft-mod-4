package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public record UnlockEngramPacket(Identifier engramId) implements FabricPacket {
    public static final PacketType<UnlockEngramPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "unlock_engram"),
        buf -> new UnlockEngramPacket(buf.readIdentifier())
    );

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeIdentifier(engramId);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
