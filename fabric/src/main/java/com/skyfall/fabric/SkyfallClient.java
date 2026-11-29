package com.skyfall.fabric;

import com.skyfall.core.AuraType;
import com.skyfall.core.CinematicController;
import com.skyfall.core.EmoteType;
import com.skyfall.core.SkyfallConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;

/** Client-only adapter; all timing changes are visual and local. */
public final class SkyfallClient implements ClientModInitializer {
    private static SkyfallConfig config;
    private static CinematicController controller;
    private static KeyBinding cinematic, camera, aura, cycleAura, nextEmote, clearEmote;

    public static CinematicController controller() { return controller; }

    @Override public void onInitializeClient() {
        config = loadConfig(); controller = new CinematicController(config);
        cinematic = key("key.skyfall.cinematic", GLFW.GLFW_KEY_L);
        camera = key("key.skyfall.camera", GLFW.GLFW_KEY_K);
        aura = key("key.skyfall.aura", GLFW.GLFW_KEY_G);
        cycleAura = key("key.skyfall.cycle_aura", GLFW.GLFW_KEY_H);
        nextEmote = key("key.skyfall.next_emote", GLFW.GLFW_KEY_J);
        clearEmote = key("key.skyfall.clear_emote", GLFW.GLFW_KEY_BACKSLASH);
        ClientTickEvents.END_CLIENT_TICK.register(SkyfallClient::tick);
        HudRenderCallback.EVENT.register((draw, tickCounter) -> renderHud(MinecraftClient.getInstance(), draw));
    }
    private static KeyBinding key(String name, int key) { return KeyBindingHelper.registerKeyBinding(new KeyBinding(name, InputUtil.Type.KEYSYM, key, "category.skyfall")); }
    private static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        while (cinematic.wasPressed()) { controller.toggleCinematicFalling(); tell(client, "Cinematic falling " + state(controller.isCinematicEnabled())); }
        while (camera.wasPressed()) { controller.toggleCamera(); tell(client, "Camera effects " + state(controller.isCameraEnabled())); }
        while (aura.wasPressed()) { controller.toggleAuraMode(); tell(client, "Aura mode " + state(controller.isAuraMode())); }
        while (cycleAura.wasPressed()) { controller.cycleAura(); tell(client, "Aura: " + controller.aura().displayName); }
        while (nextEmote.wasPressed()) { EmoteType[] all = EmoteType.values(); int i = controller.emote() == null ? -1 : controller.emote().ordinal(); EmoteType e = all[(i + 1) % all.length]; controller.selectEmote(e); tell(client, "Emote: " + e.displayName); }
        while (clearEmote.wasPressed()) { controller.clearEmote(); tell(client, "Emote cleared"); }
        var p = client.player;
        controller.clientTick(p.getY(), p.isOnGround(), p.isTouchingWater(), p.getAbilities().flying, p.isGliding(), p.isClimbing() || p.hasVehicle());
        controller.frame(0.05f);
        int n = controller.particlesThisTick();
        if (n > 0) spawnAura(client, n);
    }
    private static void spawnAura(MinecraftClient client, int count) {
        var p = client.player; AuraType style = controller.aura(); var random = ThreadLocalRandom.current();
        for (int i = 0; i < count; i++) {
            double a = random.nextDouble(Math.PI * 2), r = random.nextDouble(0.35, 1.0);
            double x = p.getX() + Math.cos(a) * r, z = p.getZ() + Math.sin(a) * r;
            double y = p.getY() + random.nextDouble(0.1, p.getHeight() + 0.5), up = 0.015 + style.riseSpeed * 0.008;
            client.world.addParticle(ParticleTypes.END_ROD, x, y, z, Math.cos(a) * 0.008, up, Math.sin(a) * 0.008);
            if (random.nextFloat() < 0.25f) client.world.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z, 0, up * 0.5, 0);
        }
    }
    private static void renderHud(MinecraftClient client, net.minecraft.client.gui.DrawContext draw) {
        if (client.player == null || !controller.isCinematicVisible()) return;
        int alpha = MathHelper.clamp((int)(controller.blend() * 220), 0, 220);
        int color = (alpha << 24) | (controller.aura().primary & 0xFFFFFF);
        draw.drawTextWithShadow(client.textRenderer, "SKYFALL  •  CINEMATIC FALL", 8, 8, color);
        draw.drawTextWithShadow(client.textRenderer, String.format("Visual time: %.0f%%", controller.visualTimeScale() * 100f), 8, 20, 0xFFE8F4FF);
        if (controller.isAuraMode()) draw.drawTextWithShadow(client.textRenderer, "Aura: " + controller.aura().displayName, 8, 32, color);
        if (controller.emote() != null) draw.drawTextWithShadow(client.textRenderer, "Emote: " + controller.emote().displayName, 8, 44, 0xFFFFFFFF);
    }
    private static void tell(MinecraftClient client, String message) { if (client.player != null) client.player.sendMessage(Text.literal("§5[Skyfall] §f" + message), true); }
    private static String state(boolean enabled) { return enabled ? "enabled" : "disabled"; }
    private static SkyfallConfig loadConfig() {
        Path path = MinecraftClient.getInstance().runDirectory.toPath().resolve("config/skyfall.properties");
        try {
            Files.createDirectories(path.getParent());
            if (Files.exists(path)) try (var reader = Files.newBufferedReader(path)) { return SkyfallConfig.load(reader); }
            SkyfallConfig fresh = new SkyfallConfig(); try (var writer = Files.newBufferedWriter(path)) { fresh.save(writer); } return fresh;
        } catch (IOException e) { System.err.println("[Skyfall] Config load failed: " + e.getMessage()); return new SkyfallConfig(); }
    }
}
