package com.dysh.ironandwyrm.network.packet;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public record CraftStationRecipePacket(BlockPos stationPos, Identifier recipeId) implements FabricPacket {
    public static final PacketType<CraftStationRecipePacket> TYPE = PacketType.create(
        new Identifier(IronAndWyrmMod.MOD_ID, "craft_station_recipe"),
        buf -> new CraftStationRecipePacket(buf.readBlockPos(), buf.readIdentifier())
    );

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeBlockPos(stationPos);
        buf.writeIdentifier(recipeId);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }
}
