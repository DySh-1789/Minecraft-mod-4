package com.dysh.ironandwyrm.config;

import com.dysh.ironandwyrm.IronAndWyrmMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile ModConfig instance = new ModConfig();
    private static volatile boolean loaded = false;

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
        instance = sanitize(config != null ? config : new ModConfig());
    }

    /**
     * Idempotent config loader safe to call from both TerraBlenderApi and ModInitializer.
     * Never overwrites a corrupt JSON file, and clamps/sanitizes invalid numeric values.
     */
    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path configPath = FabricLoader.getInstance().getConfigDir().resolve(IronAndWyrmMod.MOD_ID + ".json");
        if (Files.exists(configPath)) {
            try (Reader reader = Files.newBufferedReader(configPath)) {
                ModConfig parsed = GSON.fromJson(reader, ModConfig.class);
                if (parsed != null) {
                    instance = sanitize(parsed);
                } else {
                    IronAndWyrmMod.LOGGER.warn("Config {} parsed as null, keeping defaults without overwriting", configPath);
                }
            } catch (JsonParseException e) {
                IronAndWyrmMod.LOGGER.error("Corrupt JSON in config {}, keeping defaults without overwriting", configPath, e);
                return;
            } catch (IOException e) {
                IronAndWyrmMod.LOGGER.error("Failed to read config {}, using defaults", configPath, e);
                return;
            }
        }
        save(configPath);
    }

    public static ModConfig sanitize(ModConfig cfg) {
        if (cfg == null) {
            return new ModConfig();
        }
        if (!Double.isFinite(cfg.firearmDamageMultiplier) || cfg.firearmDamageMultiplier < 0.05) {
            cfg.firearmDamageMultiplier = 1.0;
        } else {
            cfg.firearmDamageMultiplier = Math.min(20.0, cfg.firearmDamageMultiplier);
        }
        if (!Double.isFinite(cfg.techXpMultiplier) || cfg.techXpMultiplier < 0.0) {
            cfg.techXpMultiplier = 1.0;
        } else {
            cfg.techXpMultiplier = Math.min(50.0, cfg.techXpMultiplier);
        }
        if (cfg.terrablenderRegionWeight < 1 || cfg.terrablenderRegionWeight > 100) {
            cfg.terrablenderRegionWeight = 8;
        }
        return cfg;
    }

    public static void save(Path configPath) {
        try {
            Path parent = configPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            IronAndWyrmMod.LOGGER.error("Failed to save config {}", configPath, e);
        }
    }
}
