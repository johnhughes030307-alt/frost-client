package com.frostclient.client;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The Right Shift menu: turn every part on or off and move it around. */
final class FrostScreen extends Screen {

    FrostScreen() {
        super(Component.literal("Frost Client"));
    }

    @Override
    protected void init() {
        FrostConfig cfg = FrostConfig.get();
        int cx = this.width / 2;
        int colW = 150;
        int left = cx - colW - 4;
        int right = cx + 4;
        int y = Math.max(8, this.height / 2 - 130);

        Button title = Button.builder(Component.literal("❄ Frost Client ❄"), b -> {}).bounds(cx - 100, y, 200, 20).build();
        title.active = false;
        addRenderableWidget(title);
        y += 26;

        y = row(y, left, right, colW, "Keystrokes",
                () -> cfg.keystrokes, v -> cfg.keystrokes = v,
                () -> cfg.keystrokesCorner, c -> cfg.keystrokesCorner = c);
        y = row(y, left, right, colW, "Info Panel",
                () -> cfg.info, v -> cfg.info = v,
                () -> cfg.infoCorner, c -> cfg.infoCorner = c);
        y = row(y, left, right, colW, "Armor & Tools",
                () -> cfg.armor, v -> cfg.armor = v,
                () -> cfg.armorCorner, c -> cfg.armorCorner = c);
        y = row(y, left, right, colW, "Potion Timers",
                () -> cfg.effects, v -> cfg.effects = v,
                () -> cfg.effectsCorner, c -> cfg.effectsCorner = c);

        toggle(left, y, colW, "Compass", () -> cfg.compass, v -> cfg.compass = v);
        toggle(right, y, colW, "Toggle Sprint", () -> cfg.toggleSprint, v -> cfg.toggleSprint = v);
        y += 24;
        toggle(left, y, colW, "Low Health Alert", () -> cfg.lowHealthWarning, v -> cfg.lowHealthWarning = v);
        toggle(right, y, colW, "Tool Break Alert", () -> cfg.durabilityWarning, v -> cfg.durabilityWarning = v);
        y += 24;

        // Info panel lines.
        toggle(left, y, colW, "Info: Coords", () -> cfg.infoCoords, v -> cfg.infoCoords = v);
        toggle(right, y, colW, "Info: Facing", () -> cfg.infoFacing, v -> cfg.infoFacing = v);
        y += 24;
        toggle(left, y, colW, "Info: Biome", () -> cfg.infoBiome, v -> cfg.infoBiome = v);
        toggle(right, y, colW, "Info: FPS", () -> cfg.infoFps, v -> cfg.infoFps = v);
        y += 24;
        toggle(left, y, colW, "Info: Ping", () -> cfg.infoPing, v -> cfg.infoPing = v);
        toggle(right, y, colW, "Info: Clock", () -> cfg.infoClock, v -> cfg.infoClock = v);
        y += 24;

        // Look.
        addRenderableWidget(Button.builder(themeLabel(cfg), b -> {
            cfg.theme = cfg.theme.next();
            b.setMessage(themeLabel(cfg));
            FrostConfig.save();
        }).bounds(left, y, colW, 20).build());
        addRenderableWidget(Button.builder(opacityLabel(cfg), b -> {
            int[] steps = {0, 85, 170, 230};
            int next = steps[0];
            for (int i = 0; i < steps.length; i++) {
                if (cfg.backgroundOpacity < steps[i]) { next = steps[i]; break; }
                if (i == steps.length - 1) next = steps[0];
            }
            if (cfg.backgroundOpacity >= steps[steps.length - 1]) next = steps[0];
            cfg.backgroundOpacity = next;
            b.setMessage(opacityLabel(cfg));
            FrostConfig.save();
        }).bounds(right, y, colW, 20).build());
        y += 30;

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(cx - 100, y, 200, 20).build());
    }

    private int row(int y, int left, int right, int colW, String name,
                    BooleanSupplier get, Consumer<Boolean> set,
                    Supplier<FrostConfig.Corner> getCorner, Consumer<FrostConfig.Corner> setCorner) {
        toggle(left, y, colW, name, get, set);
        addRenderableWidget(Button.builder(cornerLabel(name, getCorner.get()), b -> {
            setCorner.accept(getCorner.get().next());
            b.setMessage(cornerLabel(name, getCorner.get()));
            FrostConfig.save();
        }).bounds(right, y, colW, 20).build());
        return y + 24;
    }

    private void toggle(int x, int y, int w, String name, BooleanSupplier get, Consumer<Boolean> set) {
        addRenderableWidget(Button.builder(onOff(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(onOff(name, get.getAsBoolean()));
            FrostConfig.save();
        }).bounds(x, y, w, 20).build());
    }

    private static Component onOff(String name, boolean on) {
        return Component.literal(name + ": " + (on ? "§aON" : "§cOFF"));
    }

    private static Component cornerLabel(String name, FrostConfig.Corner c) {
        return Component.literal("↳ " + c.label);
    }

    private static Component themeLabel(FrostConfig cfg) {
        return Component.literal("Theme: " + cfg.theme.label);
    }

    private static Component opacityLabel(FrostConfig cfg) {
        int pct = Math.round(cfg.backgroundOpacity / 255F * 100);
        return Component.literal("Background: " + pct + "%");
    }

    @Override
    public void onClose() {
        FrostConfig.save();
        this.minecraft.gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
