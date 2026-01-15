package net.mathias.vulcanoCrates;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class VulcanoCratesPlugin extends JavaPlugin {

    public static final String PREFIX = "§8[§6§lVulcano§f§lSMP§7§8] §r";
    private CrateManager cm;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        cm = new CrateManager(this);
        cm.load();

        var crateCmd = new CrateCmd(this, cm);
        getCommand("crate").setExecutor(crateCmd);
        getCommand("crate").setTabCompleter(crateCmd);

        var keyCmd = new KeyCmd(this);
        getCommand("key").setExecutor(keyCmd);
        getCommand("key").setTabCompleter(keyCmd);
        if (getCommand("cratekey") != null) {
            getCommand("cratekey").setExecutor(keyCmd);
            getCommand("cratekey").setTabCompleter(keyCmd);
        }

        Bukkit.getPluginManager().registerEvents(new CrateListener(this, cm), this);

        getLogger().info("VulcanoCrates enabled.");
    }

    @Override
    public void onDisable() {
        if (cm != null) cm.save();
    }
}
