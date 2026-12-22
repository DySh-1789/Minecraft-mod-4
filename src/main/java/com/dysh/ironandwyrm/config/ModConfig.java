package com.dysh.ironandwyrm.config;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ModConfig instance = new ModConfig();

    public boolean enableEngramLocks = true;
    public boolean allowDragonBlockDestruction = true;
    public boolean allowExplosiveBlockDestruction = true;
    public double firearmDamageMultiplier = 1.0;
    public double techXpMultiplier = 1.0;
    public int terrablenderRegionWeight = 8;

    public static ModConfig get() {
        return instance;
    }

    public static void setForTesting(ModConfig config) {
        instance = config;
    }

    public static void load() {
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(IronAndWyrmMod.MOD_ID + ".json");
        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (IOException e) {
                IronAndWyrmMod.LOGGER.error("Failed to read config {}, using defaults", configPath, e);
            }
        }
        save(configPath);
    }

    public static void save(Path configPath) {
        try {
            Files.createDirectories(configPath.getParent());
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            IronAndWyrmMod.LOGGER.error("Failed to save config {}", configPath, e);
        }
    }
}
