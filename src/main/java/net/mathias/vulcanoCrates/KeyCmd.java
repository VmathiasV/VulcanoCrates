package net.mathias.vulcanoCrates;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class KeyCmd implements CommandExecutor, TabCompleter {

    private final VulcanoCratesPlugin pl;

    public KeyCmd(VulcanoCratesPlugin pl) {
        this.pl = pl;
    }

    private ItemStack makeKey(CrateType t, int amount) {
        ItemStack is = new ItemStack(Material.OMINOUS_TRIAL_KEY, amount);
        ItemMeta im = is.getItemMeta();
        if (im != null) {
            im.setDisplayName(t.keyName());
            im.addEnchant(Enchantment.UNBREAKING, 1, true);
            im.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            is.setItemMeta(im);
        }
        return is;
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (!s.hasPermission("vulcanocrates.admin")) {
            s.sendMessage(VulcanoCratesPlugin.PREFIX + "§cKeine Rechte.");
            return true;
        }

        if (a.length < 2 || !a[0].equalsIgnoreCase("give")) {
            s.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/key give <common|legendary|inferno> [spieler] [anzahl]");
            return true;
        }

        CrateType t = CrateType.from(a[1]);
        if (t == null) {
            s.sendMessage(VulcanoCratesPlugin.PREFIX + "§cUngültiger Key.");
            return true;
        }

        Player target;
        if (a.length >= 3) {
            target = Bukkit.getPlayerExact(a[2]);
            if (target == null) {
                s.sendMessage(VulcanoCratesPlugin.PREFIX + "§cSpieler nicht online.");
                return true;
            }
        } else {
            if (!(s instanceof Player p)) {
                s.sendMessage(VulcanoCratesPlugin.PREFIX + "§cKonsole braucht Spielernamen.");
                return true;
            }
            target = p;
        }

        int amount = 1;
        if (a.length >= 4) {
            try { amount = Integer.parseInt(a[3]); } catch (Exception ignored) {}
        }

        target.getInventory().addItem(makeKey(t, amount));
        s.sendMessage(VulcanoCratesPlugin.PREFIX + "§aKey gegeben: §f" + amount + "x §r" + t.keyName() + " §aan §f" + target.getName());
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        if (a.length == 1) return List.of("give");
        if (a.length == 2) return List.of("common","legendary","inferno");
        if (a.length == 3) {
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
            return names;
        }
        return Collections.emptyList();
    }
}
