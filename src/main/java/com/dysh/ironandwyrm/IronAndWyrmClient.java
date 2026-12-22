package com.dysh.ironandwyrm;

import com.dysh.ironandwyrm.client.ModKeybinds;
import com.dysh.ironandwyrm.client.gui.CraftingStationScreen;
import com.dysh.ironandwyrm.client.gui.ProgressHudOverlay;
import com.dysh.ironandwyrm.network.ModPackets;
import com.dysh.ironandwyrm.registry.ModScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

@Environment(EnvType.CLIENT)
public class IronAndWyrmClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModPackets.registerClient();
        HandledScreens.register(ModScreenHandlers.CRAFTING_STATION, CraftingStationScreen::new);
        ModKeybinds.register();
        ProgressHudOverlay.register();
    }
}
