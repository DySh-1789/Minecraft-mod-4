package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public record FireWeaponPacket(boolean aiming) implements FabricPacket {
    public static final PacketType<FireWeaponPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "fire_weapon"),
        buf -> new FireWeaponPacket(buf.readBoolean())
    );

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeBoolean(this.aiming);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
