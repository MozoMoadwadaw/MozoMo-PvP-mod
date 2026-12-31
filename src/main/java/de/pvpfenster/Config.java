package de.pvpfenster;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    // Totem-Pop
    public boolean totemAus = false;
    public float totemGroesse = 1f, totemX = 0f, totemY = 0f, totemDrehung = 0f;
    public boolean partikelAus = false, partikelFarbe = false;
    public int pR = 255, pG = 80, pB = 80;
    // Liegende Items: 0 = normal, 1 = schaut zu dir, 2 = flach
    public int bodenModus = 0;
    public boolean smallItems = false;
    public Map<String, Float> itemGroessen = new LinkedHashMap<>();
    // Design (R, G, B, Deckkraft)
    public int[] fenster = {20, 20, 25, 180};
    public int[] akzent = {60, 140, 255, 255};
    public int[] text = {255, 255, 255, 255};
    public int fensterX = 40, fensterY = 20;

    public float groesse(String itemId) {
        return itemGroessen.getOrDefault(itemId, 1f) * (smallItems ? 0.5f : 1f);
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DATEI = FabricLoader.getInstance().getConfigDir().resolve("pvpfenster.json");
    public static Config INSTANCE = laden();

    private static Config laden() {
        try {
            if (Files.exists(DATEI)) {
                Config c = GSON.fromJson(Files.readString(DATEI), Config.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            System.err.println("[MozoMo PvP Mod] Config nicht lesbar: " + e);
        }
        return new Config();
    }

    public static void speichern() {
        try {
            Files.writeString(DATEI, GSON.toJson(INSTANCE));
        } catch (Exception e) {
            System.err.println("[MozoMo PvP Mod] Speichern fehlgeschlagen: " + e);
        }
    }
}
