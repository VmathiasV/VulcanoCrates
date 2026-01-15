package net.mathias.vulcanoCrates;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.*;

public class DataStore {

    private final VulcanoCratesPlugin pl;
    private final File file;
    private YamlConfiguration yml;
    private final Map<String, CrateType> crates = new HashMap<>();

    public DataStore(VulcanoCratesPlugin pl) {
        this.pl = pl;
        this.file = new File(pl.getDataFolder(), "data.yml");
        this.yml = YamlConfiguration.loadConfiguration(file);
    }

    public void load() {
        crates.clear();
        if (!file.exists()) return;

        List<String> list = yml.getStringList("crates");
        for (String s : list) {
            String[] p = s.split(";");
            if (p.length != 5) continue;

            String world = p[0];
            int x = Integer.parseInt(p[1]);
            int y = Integer.parseInt(p[2]);
            int z = Integer.parseInt(p[3]);
            CrateType t = CrateType.from(p[4]);
            if (t == null) continue;

            crates.put(key(world, x, y, z), t);
        }
    }

    public void save() {
        List<String> list = new ArrayList<>();
        for (Map.Entry<String, CrateType> e : crates.entrySet()) {
            String[] p = e.getKey().split(":");
            list.add(p[0] + ";" + p[1] + ";" + p[2] + ";" + p[3] + ";" + e.getValue().name().toLowerCase());
        }
        yml.set("crates", list);
        try { yml.save(file); } catch (Exception ignored) {}
    }

    private String key(String w, int x, int y, int z) {
        return w + ":" + x + ":" + y + ":" + z;
    }

    public String key(Location l) {
        return key(l.getWorld().getName(), l.getBlockX(), l.getBlockY(), l.getBlockZ());
    }

    public void setCrate(Location l, CrateType t) { crates.put(key(l), t); }
    public void removeCrate(Location l) { crates.remove(key(l)); }
    public CrateType getCrate(Location l) { return crates.get(key(l)); }
    public Map<String, CrateType> allCrates() { return crates; }

    public Location parseKey(String k) {
        String[] p = k.split(":");
        if (p.length != 4) return null;
        World w = Bukkit.getWorld(p[0]);
        if (w == null) return null;
        return new Location(w, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
    }
}
