package com.xevora.hand;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static class HandSet {
        public float x = 0, y = 0, z = 0, size = 1, length = 1, width = 1;
        public float itemX = 0, itemY = 0, itemZ = 0;
    }
    public boolean enabled = true;
    public boolean armWithItem = true;
    public HandSet right = new HandSet();
    public HandSet left = new HandSet();

    public static Config data = new Config();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("xevorahand.json");

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (c != null) data = c;
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); }
        catch (Exception e) { e.printStackTrace(); }
    }
}
