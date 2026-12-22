package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public record ExoDashPacket() implements FabricPacket {
    public static final PacketType<ExoDashPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "exo_dash"),
        buf -> new ExoDashPacket()
    );

    @Override
    public void write(PacketByteBuf buf) {
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
