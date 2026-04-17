package com.infloat.legacyhitbox;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class HitboxConfig {

    private static final HitboxConfig INSTANCE = new HitboxConfig();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = false;
    public boolean gradientEnabled = false;

    // Solid color (or top color when gradient is enabled)
    public int red   = 255;
    public int green = 0;
    public int blue  = 0;
    public int alpha = 180;

    // Bottom color (gradient mode only); defaults to blue
    public int bottomRed   = 0;
    public int bottomGreen = 0;
    public int bottomBlue  = 255;

    public float thickness = 1.5f;

    private HitboxConfig() {}

    public static HitboxConfig getInstance() {
        return INSTANCE;
    }

    public void load() {
        Path configFile = FabricLoader.getInstance().getConfigDir().resolve("legacyhitbox.json");
        if (Files.exists(configFile)) {
            try (Reader reader = new FileReader(configFile.toFile())) {
                HitboxConfig loaded = GSON.fromJson(reader, HitboxConfig.class);
                if (loaded != null) {
                    this.enabled         = loaded.enabled;
                    this.gradientEnabled = loaded.gradientEnabled;
                    this.red             = clamp(loaded.red,         0, 255);
                    this.green           = clamp(loaded.green,       0, 255);
                    this.blue            = clamp(loaded.blue,        0, 255);
                    this.alpha           = clamp(loaded.alpha,       0, 255);
                    this.bottomRed       = clamp(loaded.bottomRed,   0, 255);
                    this.bottomGreen     = clamp(loaded.bottomGreen, 0, 255);
                    this.bottomBlue      = clamp(loaded.bottomBlue,  0, 255);
                    this.thickness       = Math.max(0.5f, Math.min(5.0f, loaded.thickness));
                }
            } catch (IOException e) {
            }
        }
    }

    public void save() {
        Path configFile = FabricLoader.getInstance().getConfigDir().resolve("legacyhitbox.json");
        try (Writer writer = new FileWriter(configFile.toFile())) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
