package de.tasseee.hugosale;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("hugo-sale.json");
    public int price = 80000;
    public int minDelayMs = 1000;
    public int maxDelayMs = 2000;
    public boolean repeat = false;
    public static ModConfig load() {
        try {
            if (Files.exists(FILE)) try (Reader reader = Files.newBufferedReader(FILE)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) { loaded.sanitize(); return loaded; }
            }
        } catch (Exception exception) { HugoSaleClient.LOGGER.error("Could not load config", exception); }
        return new ModConfig();
    }
    public void save() {
        sanitize();
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) { GSON.toJson(this, writer); }
        } catch (Exception exception) { HugoSaleClient.LOGGER.error("Could not save config", exception); }
    }
    public void sanitize() {
        price = Math.max(1, Math.min(2_000_000_000, price));
        minDelayMs = Math.max(1000, Math.min(60_000, minDelayMs));
        maxDelayMs = Math.max(minDelayMs, Math.min(60_000, maxDelayMs));
    }
}
