package de.tasseee.hugosale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.ThreadLocalRandom;

public final class HugoSaleClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("hugosale");
    public static ModConfig CONFIG;
    private static KeyBinding openMenuKey, startKey, stopKey;
    private static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of("hugosale", "general"));
    private static boolean running;
    private static long nextSendAt;
    private static int sentCount;

    @Override public void onInitializeClient() {
        CONFIG = ModConfig.load();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.hugosale.menu",
                GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        startKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.hugosale.start",
                GLFW.GLFW_KEY_F7, CATEGORY));
        stopKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.hugosale.stop",
                GLFW.GLFW_KEY_F8, CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) client.setScreen(new SaleScreen());
            while (startKey.wasPressed()) start(client);
            while (stopKey.wasPressed()) stop(client, "Manuell gestoppt");
            if (running && Util.getMeasuringTimeMs() >= nextSendAt) sendOne(client);
        });
    }
    public static boolean isRunning() { return running; }
    public static int sentCount() { return sentCount; }
    public static void start(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) {
            notify(client, "Nicht mit einem Server verbunden."); return;
        }
        CONFIG.sanitize(); CONFIG.save();
        running = true; sentCount = 0; nextSendAt = Util.getMeasuringTimeMs();
        notify(client, "Verkauf gestartet.");
    }
    public static void stop(MinecraftClient client, String reason) {
        if (!running) return;
        running = false;
        notify(client, reason + " (" + sentCount + " Befehle gesendet)");
    }
    private static void sendOne(MinecraftClient client) {
        if (!running) return;
        if (client.player == null || client.getNetworkHandler() == null) {
            stop(client, "Verbindung verloren"); return;
        }
        String command = "/ah sell " + CONFIG.price;
        ChatScreen chat = new ChatScreen(command, false);
        client.setScreen(chat);
        chat.sendMessage(command, true);
        sentCount++;
        if (!CONFIG.repeat) { stop(client, "Einmaliger Verkauf abgeschlossen"); return; }
        int delay = ThreadLocalRandom.current().nextInt(CONFIG.minDelayMs, CONFIG.maxDelayMs + 1);
        nextSendAt = Util.getMeasuringTimeMs() + delay;
    }
    private static void notify(MinecraftClient client, String message) {
        if (client.player != null) client.player.sendMessage(Text.literal("[Hugo Sale] " + message), false);
    }
}
