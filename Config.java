package xevora.craft;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    public static final int[] COLORS = {0xB44CFF, 0xFF3B5C, 0x3BC8FF, 0x4CFF9A};
    public static final String[] NAMES = {"Ungu", "Merah", "Biru", "Hijau"};
    public static int color = 0;
    public static boolean hud = true, outline = true, background = true;
    public static boolean fps = true, clock = true, coords = true, ping = true;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("xevoracraft.properties");

    public static int rgb() { return COLORS[color]; }

    public static void load() {
        try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
            hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
            outline = Boolean.parseBoolean(p.getProperty("outline", "true"));
            background = Boolean.parseBoolean(p.getProperty("background", "true"));
            fps = Boolean.parseBoolean(p.getProperty("fps", "true"));
            clock = Boolean.parseBoolean(p.getProperty("clock", "true"));
            coords = Boolean.parseBoolean(p.getProperty("coords", "true"));
            ping = Boolean.parseBoolean(p.getProperty("ping", "true"));
        } catch (IOException | NumberFormatException ignored) { }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("color", "" + color);
        p.setProperty("hud", "" + hud);
        p.setProperty("outline", "" + outline);
        p.setProperty("background", "" + background);
        p.setProperty("fps", "" + fps);
        p.setProperty("clock", "" + clock);
        p.setProperty("coords", "" + coords);
        p.setProperty("ping", "" + ping);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "Xevora Craft"); }
        catch (IOException ignored) { }
    }
}
