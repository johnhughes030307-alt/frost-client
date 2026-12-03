package com.frostclient.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Every Frost Client setting. Saved to .minecraft/config/frostclient.json. */
public final class FrostConfig {
    public enum Corner {
        TOP_LEFT("Top Left"), TOP_RIGHT("Top Right"), BOTTOM_LEFT("Bottom Left"), BOTTOM_RIGHT("Bottom Right");

        final String label;

        Corner(String label) {
            this.label = label;
        }

        Corner next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    public enum Theme {
        FROST("Frost", 0xFF4FC3F7),
        CANDY_CANE("Candy Cane", 0xFFE8343F),
        EMERALD("Emerald", 0xFF3BD16F),
        GOLD("Gold", 0xFFF6C846),
        AMETHYST("Amethyst", 0xFFB57BFF),
        SAKURA("Sakura", 0xFFFF8AC6);

        final String label;
        final int accent;

        Theme(String label, int accent) {
            this.label = label;
            this.accent = accent;
        }

        Theme next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    public Theme theme = Theme.FROST;
    /** Panel background darkness, 0 (clear) to 255 (solid). */
    public int backgroundOpacity = 170;

    public boolean keystrokes = true;
    public Corner keystrokesCorner = Corner.BOTTOM_RIGHT;

    public boolean info = true;
    public Corner infoCorner = Corner.TOP_LEFT;
    public boolean infoCoords = true;
    public boolean infoFacing = true;
    public boolean infoBiome = true;
    public boolean infoFps = true;
    public boolean infoPing = true;
    public boolean infoClock = true;

    public boolean armor = true;
    public Corner armorCorner = Corner.TOP_LEFT;

    public boolean effects = true;
    public Corner effectsCorner = Corner.TOP_RIGHT;

    public boolean compass = true;
    public boolean toggleSprint = false;
    public boolean lowHealthWarning = true;
    public boolean durabilityWarning = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static FrostConfig instance = new FrostConfig();

    public static FrostConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("frostclient.json");
    }

    public static void load() {
        Path path = path();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                FrostConfig loaded = GSON.fromJson(reader, FrostConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                FrostClient.LOGGER.warn("Could not read frostclient.json, using defaults", e);
            }
        }
        FrostConfig c = instance;
        if (c.theme == null) c.theme = Theme.FROST;
        if (c.keystrokesCorner == null) c.keystrokesCorner = Corner.BOTTOM_RIGHT;
        if (c.infoCorner == null) c.infoCorner = Corner.TOP_LEFT;
        if (c.armorCorner == null) c.armorCorner = Corner.TOP_LEFT;
        if (c.effectsCorner == null) c.effectsCorner = Corner.TOP_RIGHT;
        c.backgroundOpacity = Math.max(0, Math.min(255, c.backgroundOpacity));
        save();
    }

    public static void save() {
        Path path = path();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            FrostClient.LOGGER.warn("Could not write frostclient.json", e);
        }
    }

    /** Panel background color with the chosen opacity. */
    int background() {
        return (backgroundOpacity << 24) | 0x0E1626;
    }
}
