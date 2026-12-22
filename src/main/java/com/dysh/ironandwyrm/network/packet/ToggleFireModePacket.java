package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public record ToggleFireModePacket() implements FabricPacket {
    public static final PacketType<ToggleFireModePacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "toggle_fire_mode"),
        buf -> new ToggleFireModePacket()
    );

    @Override
    public void write(PacketByteBuf buf) {
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
