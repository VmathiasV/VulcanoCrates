package net.mathias.vulcanoCrates;

import org.bukkit.ChatColor;
import org.bukkit.Material;

public enum CrateType {
    COMMON("common", Material.YELLOW_SHULKER_BOX, "&e&lCommon &7Key"),
    LEGENDARY("legendary", Material.ORANGE_SHULKER_BOX, "&6&lLegendary &7Key"),
    INFERNO("inferno", Material.RED_SHULKER_BOX, "&c&lInferno &7Key");

    private final String id;
    private final Material block;
    private final String keyName;

    CrateType(String id, Material block, String keyName) {
        this.id = id;
        this.block = block;
        this.keyName = ChatColor.translateAlternateColorCodes('&', keyName);
    }

    public String id() { return id; }
    public Material block() { return block; }
    public String keyName() { return keyName; }

    public static CrateType from(String s) {
        if (s == null) return null;
        for (CrateType t : values())
            if (t.id.equalsIgnoreCase(s)) return t;
        return null;
    }

    public static CrateType fromKeyDisplay(String disp) {
        if (disp == null) return null;
        String stripped = ChatColor.stripColor(disp).trim();
        for (CrateType t : values()) {
            if (stripped.equalsIgnoreCase(ChatColor.stripColor(t.keyName))) return t;
        }
        return null;
    }
}
