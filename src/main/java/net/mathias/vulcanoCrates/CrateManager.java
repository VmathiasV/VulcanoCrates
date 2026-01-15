package net.mathias.vulcanoCrates;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.util.*;

public class CrateManager {
    private final VulcanoCratesPlugin pl;
    private final Map<String, Crate> crates = new HashMap<>();
    private File file;
    private YamlConfiguration yml;

    public CrateManager(VulcanoCratesPlugin pl) {
        this.pl = pl;
        file = new File(pl.getDataFolder(), "crates.yml");
        yml = YamlConfiguration.loadConfiguration(file);
    }

    public Collection<Crate> all() { return crates.values(); }
    public Crate get(String id) { return crates.get(id.toLowerCase()); }

    public boolean create(String id, CrateType type, Location loc) {
        String key = id.toLowerCase();
        if (crates.containsKey(key)) return false;
        Crate c = new Crate(id, type, loc);
        crates.put(key, c);
        spawnBlock(c);
        save();
        return true;
    }

    public void spawnBlock(Crate c) {
        Location l = c.loc();
        if (l.getWorld() == null) return;
        l.getBlock().setType(c.type().block());
    }

    public void respawn(String id) {
        Crate c = get(id);
        if (c == null) return;
        Location l = c.loc();
        if (l.getWorld() == null) return;
        l.getBlock().setType(Material.AIR);
        spawnBlock(c);
    }

    public void addReward(String id, ItemStack item, double chance) {
        Crate c = get(id);
        if (c == null) return;
        c.addReward(new Reward(item.clone(), chance));
        save();
    }

    public boolean removeReward(String id, int index) {
        Crate c = get(id);
        if (c == null) return false;
        boolean ok = c.removeReward(index);
        if (ok) save();
        return ok;
    }

    public Crate byLocation(Location l) {
        if (l == null || l.getWorld() == null) return null;
        for (Crate c : crates.values()) {
            Location cl = c.loc();
            if (cl.getWorld() == null) continue;
            if (cl.getWorld().equals(l.getWorld())
                    && cl.getBlockX() == l.getBlockX()
                    && cl.getBlockY() == l.getBlockY()
                    && cl.getBlockZ() == l.getBlockZ()) return c;
        }
        return null;
    }
    public boolean move(String id, Location newLoc) {
        Crate old = get(id);
        if (old == null) return false;

        try {
            old.loc().getBlock().setType(org.bukkit.Material.AIR);
        } catch (Exception ignored) {}

        Crate updated = new Crate(old.id(), old.type(), newLoc);

        updated.rewards().addAll(old.rewards());

        crates.put(id, updated);

        respawn(id);

        save();

        return true;
    }


    public void load() {
        crates.clear();
        if (!file.exists()) return;

        var sec = yml.getConfigurationSection("crates");
        if (sec == null) return;

        for (String id : sec.getKeys(false)) {
            String path = "crates." + id + ".";
            String typeStr = yml.getString(path + "type");
            CrateType type = CrateType.from(typeStr);
            String world = yml.getString(path + "world");
            double x = yml.getDouble(path + "x");
            double y = yml.getDouble(path + "y");
            double z = yml.getDouble(path + "z");
            float yaw = (float) yml.getDouble(path + "yaw");
            float pitch = (float) yml.getDouble(path + "pitch");

            if (type == null || world == null) continue;
            var w = Bukkit.getWorld(world);
            if (w == null) continue;

            Location loc = new Location(w, x, y, z, yaw, pitch);
            Crate c = new Crate(id, type, loc);

            var rsec = yml.getConfigurationSection(path + "rewards");
            if (rsec != null) {
                List<String> keys = new ArrayList<>(rsec.getKeys(false));
                keys.sort(Comparator.comparingInt(Integer::parseInt));
                for (String k : keys) {
                    ItemStack item = rsec.getItemStack(k + ".item");
                    double ch = rsec.getDouble(k + ".chance");
                    if (item != null) c.addReward(new Reward(item, ch));
                }
            }

            crates.put(id.toLowerCase(), c);
            spawnBlock(c);
        }
    }
    public boolean delete(String id) {
        Crate cr = crates.remove(id);
        if (cr == null) return false;



        try {
            cr.loc().getBlock().setType(org.bukkit.Material.AIR);
        } catch (Exception ignored) {}

        save();
        return true;
    }

    public void save() {
        yml.set("crates", null);
        for (Crate c : crates.values()) {
            String id = c.id();
            String path = "crates." + id + ".";
            yml.set(path + "type", c.type().id());
            yml.set(path + "world", c.loc().getWorld().getName());
            yml.set(path + "x", c.loc().getX());
            yml.set(path + "y", c.loc().getY());
            yml.set(path + "z", c.loc().getZ());
            yml.set(path + "yaw", c.loc().getYaw());
            yml.set(path + "pitch", c.loc().getPitch());

            int i = 1;
            for (Reward r : c.rewards()) {
                String rp = path + "rewards." + i + ".";
                yml.set(rp + "item", r.item());
                yml.set(rp + "chance", r.chance());
                i++;
            }
        }
        try { yml.save(file); } catch (Exception ignored) {}
    }
}
