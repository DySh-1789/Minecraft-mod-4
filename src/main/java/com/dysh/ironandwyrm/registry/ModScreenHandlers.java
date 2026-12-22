package com.dysh.ironandwyrm.registry;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.dysh.ironandwyrm.screen.CraftingStationScreenHandler;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public final class ModScreenHandlers {
    public static final ScreenHandlerType<CraftingStationScreenHandler> CRAFTING_STATION = Registry.register(
        Registries.SCREEN_HANDLER,
        new Identifier(IronAndWyrmMod.MOD_ID, "crafting_station"),
        new ExtendedScreenHandlerType<>(CraftingStationScreenHandler::new)
    );

    private ModScreenHandlers() {
    }

    public static void register() {
        IronAndWyrmMod.LOGGER.debug("Registered screen handlers for {}", IronAndWyrmMod.MOD_ID);
    }
}
