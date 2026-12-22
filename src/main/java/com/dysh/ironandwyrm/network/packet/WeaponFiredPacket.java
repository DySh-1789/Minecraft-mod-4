package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public record WeaponFiredPacket(float recoilPitch, float recoilYaw, boolean hitEntity, boolean criticalHit) implements FabricPacket {
    public static final PacketType<WeaponFiredPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "weapon_fired"),
        buf -> new WeaponFiredPacket(buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readBoolean())
    );

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeFloat(recoilPitch);
        buf.writeFloat(recoilYaw);
        buf.writeBoolean(hitEntity);
        buf.writeBoolean(criticalHit);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
