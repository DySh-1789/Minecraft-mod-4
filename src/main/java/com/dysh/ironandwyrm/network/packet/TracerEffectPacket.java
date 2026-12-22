package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public record TracerEffectPacket(
    double startX, double startY, double startZ,
    double endX, double endY, double endZ,
    int colorArgb,
    boolean impactBlock
) implements FabricPacket {
    public static final PacketType<TracerEffectPacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "tracer_effect"),
        buf -> new TracerEffectPacket(
            buf.readDouble(), buf.readDouble(), buf.readDouble(),
            buf.readDouble(), buf.readDouble(), buf.readDouble(),
            buf.readInt(),
            buf.readBoolean()
        )
    );

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeDouble(startX);
        buf.writeDouble(startY);
        buf.writeDouble(startZ);
        buf.writeDouble(endX);
        buf.writeDouble(endY);
        buf.writeDouble(endZ);
        buf.writeInt(colorArgb);
        buf.writeBoolean(impactBlock);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
