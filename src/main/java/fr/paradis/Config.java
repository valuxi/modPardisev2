package fr.paradis;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static final String[] SKY_NAMES = {"Vanilla", "Lagon", "Aurore", "Lavande", "Azur"};
    public static final int[] SKY_COLORS = {-1, 0x4FD6E8, 0xFFA8B8, 0xB59CFF, 0x4A9BFF};
    public static final String[] TIME_NAMES = {"Serveur", "Aube", "Midi", "Coucher", "Minuit"};
    public static final long[] TIMES = {-1, 23500, 6000, 12500, 18000};
    public static final String[] ACCENT_NAMES = {"Turquoise", "Or", "Rose", "Violet"};
    public static final int[] ACCENTS = {0xFF45D9D0, 0xFFFFC857, 0xFFFF7FA5, 0xFFA98BFF};

    public int sky = 1, time = 0, accent = 0, hudX = 6, hudY = 6, crosshair = 0;
    public boolean clearWeather, fullbright, fps = true, coords = true, direction = true,
            clock, biome, armor, speed, ping, hudBackground = true;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance;

    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("paradis.json"); }

    public static Config get() {
        if (instance == null) {
            try { instance = GSON.fromJson(Files.readString(path()), Config.class); }
            catch (Exception ignored) { }
            if (instance == null) instance = new Config();
        }
        return instance;
    }

    public static void save() {
        try { Files.writeString(path(), GSON.toJson(get())); }
        catch (Exception e) { System.err.println("Paradis: sauvegarde impossible " + e); }
    }

    public static void reset() { instance = new Config(); save(); }
}
