package com.frostclient.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayDeque;
import java.util.Deque;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Frost Client — a customizable, client-only HUD and helper pack.
 * Nothing here gives an unfair advantage; it only shows information and
 * does what you could do yourself (like holding the sprint key).
 */
public final class FrostClient implements ClientModInitializer {
    public static final String MOD_ID = "frostclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(id("frostclient"));
    private static KeyMapping menuKey;

    // Click tracking for the CPS counter (clicks seen in the last second).
    private static final Deque<Long> leftClicks = new ArrayDeque<>();
    private static final Deque<Long> rightClicks = new ArrayDeque<>();
    private static boolean wasAttackDown;
    private static boolean wasUseDown;

    // Warnings.
    static String warningText = "";
    static long warningUntil = 0L;
    private static boolean warnedThisItem = false;
    private static int ticks = 0;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitializeClient() {
        FrostConfig.load();
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.frostclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(FrostClient::onTick);
        HudElementRegistry.addLast(id("hud"), FrostHud::extract);
    }

    private static void onTick(Minecraft mc) {
        while (menuKey.consumeClick()) {
            mc.gui.setScreen(new FrostScreen());
        }
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) return;
        FrostConfig cfg = FrostConfig.get();
        ticks++;

        trackClicks(mc);

        // Toggle sprint: sprint whenever you walk forward, like holding Ctrl.
        if (cfg.toggleSprint && player.zza > 0 && !player.isShiftKeyDown()
                && !player.isSprinting() && !player.isUsingItem()
                && player.getFoodData().getFoodLevel() > 6) {
            player.setSprinting(true);
        }

        // Low health heartbeat.
        if (cfg.lowHealthWarning && player.getHealth() > 0
                && player.getHealth() / player.getMaxHealth() <= 0.3F && ticks % 20 == 0) {
            mc.level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                    SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.PLAYERS, 0.6F, 0.6F, false);
        }

        // Tool about to break.
        if (cfg.durabilityWarning) {
            ItemStack held = player.getItemBySlot(EquipmentSlot.MAINHAND);
            if (!held.isEmpty() && held.isDamageableItem() && held.getMaxDamage() > 0) {
                int left = held.getMaxDamage() - held.getDamageValue();
                if (left <= Math.max(5, held.getMaxDamage() / 10)) {
                    if (!warnedThisItem) {
                        warnedThisItem = true;
                        mc.level.playLocalSound(player.getX(), player.getY(), player.getZ(),
                                SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.7F, 0.6F, false);
                    }
                    warningText = held.getHoverName().getString() + " is about to break! (" + left + " left)";
                    warningUntil = System.currentTimeMillis() + 250L;
                } else {
                    warnedThisItem = false;
                }
            } else {
                warnedThisItem = false;
            }
        }
    }

    private static void trackClicks(Minecraft mc) {
        long now = System.currentTimeMillis();
        boolean attack = mc.options.keyAttack.isDown();
        boolean use = mc.options.keyUse.isDown();
        if (attack && !wasAttackDown) leftClicks.addLast(now);
        if (use && !wasUseDown) rightClicks.addLast(now);
        wasAttackDown = attack;
        wasUseDown = use;
        while (!leftClicks.isEmpty() && now - leftClicks.peekFirst() > 1000) leftClicks.pollFirst();
        while (!rightClicks.isEmpty() && now - rightClicks.peekFirst() > 1000) rightClicks.pollFirst();
    }

    static int leftCps() {
        return leftClicks.size();
    }

    static int rightCps() {
        return rightClicks.size();
    }
}
