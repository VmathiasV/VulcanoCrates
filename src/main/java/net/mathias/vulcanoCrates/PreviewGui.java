package net.mathias.vulcanoCrates;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PreviewGui {

    public static class Holder implements InventoryHolder {
        @Override public Inventory getInventory() { return null; }
    }

    public static void open(Player p, Crate cr) {
        Inventory inv = Bukkit.createInventory(new Holder(), 54,
                "§8Preview");

        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta gm = glass.getItemMeta();
        if (gm != null) {
            gm.setDisplayName(" ");
            glass.setItemMeta(gm);
        }

        for (int i = 0; i < inv.getSize(); i++) {
            int row = i / 9;
            int col = i % 9;
            if (row == 0 || row == 5 || col == 0 || col == 8) inv.setItem(i, glass);
        }

        int slot = 10;
        for (Reward r : cr.rewards()) {
            ItemStack it = r.item().clone();
            ItemMeta im = it.getItemMeta();
            if (im != null) {
                List<String> lore = im.hasLore() ? new ArrayList<>(im.getLore()) : new ArrayList<>();
                lore.add(" ");
                lore.add("§7Chance: §f" + String.format(Locale.US, "%.2f", r.chance()) + "%");
                im.setLore(lore);
                it.setItemMeta(im);
            }

            inv.setItem(slot, it);
            slot++;
            if (slot % 9 == 8) slot += 2;
            if (slot >= 44) break;
        }

        p.openInventory(inv);
    }
}
