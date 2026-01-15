package net.mathias.vulcanoCrates;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class CrateCmd implements CommandExecutor, TabCompleter {

    private final VulcanoCratesPlugin pl;
    private final CrateManager cm;

    public CrateCmd(VulcanoCratesPlugin pl, CrateManager cm) {
        this.pl = pl;
        this.cm = cm;
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (!(s instanceof Player p)) {
            s.sendMessage(VulcanoCratesPlugin.PREFIX + "§cNur Spieler.");
            return true;
        }

        if (a.length == 0 || a[0].equalsIgnoreCase("help")) {
            sendHelp(p);
            return true;
        }

        String sub = a[0].toLowerCase();


        if (sub.equals("list")) {
            if (cm.all().isEmpty()) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§7Keine Crates erstellt.");
                return true;
            }
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§aCrates:");
            for (Crate cr : cm.all()) {
                Location loc = cr.loc();
                p.sendMessage("§8- §f" + cr.id() + " §7(" + cr.type().id() + ") §8@ §7" +
                        loc.getWorld().getName() + " " + loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ());
            }
            return true;
        }


        if (!p.hasPermission("vulcanocrates.admin")) {
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cKeine Rechte.");
            return true;
        }

        if (sub.equals("create")) {
            if (a.length < 7) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/crate create <id> <common|legendary|inferno> <welt> <x> <y> <z>");
                return true;
            }
            String id = a[1];
            CrateType type = CrateType.from(a[2]);
            if (type == null) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cUngültiger Typ.");
                return true;
            }
            var w = Bukkit.getWorld(a[3]);
            if (w == null) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cWelt existiert nicht.");
                return true;
            }
            double x, y, z;
            try {
                x = Double.parseDouble(a[4]);
                y = Double.parseDouble(a[5]);
                z = Double.parseDouble(a[6]);
            } catch (Exception ex) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cKoordinaten falsch.");
                return true;
            }

            Location loc = new Location(w, x, y, z);
            boolean ok = cm.create(id, type, loc);
            if (!ok) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrate-ID existiert schon.");
                return true;
            }
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§aCrate §f" + id + " §aerstellt.");
            return true;
        }


        if (sub.equals("add")) {
            if (a.length < 3) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/crate add <id> <chance%>");
                return true;
            }
            Crate cr = cm.get(a[1]);
            if (cr == null) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrate nicht gefunden.");
                return true;
            }
            double chance;
            try { chance = Double.parseDouble(a[2]); }
            catch (Exception ex) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cChance muss Zahl sein.");
                return true;
            }
            ItemStack hand = p.getInventory().getItemInMainHand();
            if (hand == null || hand.getType().isAir()) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cHalte ein Item in der Hand.");
                return true;
            }
            cm.addReward(cr.id(), hand, chance);
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§aReward hinzugefügt zu §f" + cr.id() + " §7(Chance " + chance + "%)");
            return true;
        }

        if (sub.equals("remove")) {
            if (a.length < 3) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/crate remove <id> <index>");
                return true;
            }
            int idx;
            try { idx = Integer.parseInt(a[2]); }
            catch (Exception ex) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cIndex muss Zahl sein.");
                return true;
            }
            boolean ok = cm.removeReward(a[1], idx);
            if (ok) p.sendMessage(VulcanoCratesPlugin.PREFIX + "§aReward #" + idx + " entfernt.");
            else p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cUngültiger Index/Crate.");
            return true;
        }

        if (sub.equals("preview")) {
            if (a.length < 2) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/crate preview <id>");
                return true;
            }
            Crate cr = cm.get(a[1]);
            if (cr == null) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrate nicht gefunden.");
                return true;
            }
            PreviewGui.open(p, cr);
            return true;
        }


        if (sub.equals("respawn")) {
            if (a.length < 2) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/crate respawn <id>");
                return true;
            }
            cm.respawn(a[1]);
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§aCrate neu gespawnt.");
            return true;
        }


        if (sub.equals("delete")) {
            if (a.length < 2) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/crate delete <id>");
                return true;
            }
            String id = a[1];
            Crate cr = cm.get(id);
            if (cr == null) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrate nicht gefunden.");
                return true;
            }

            boolean ok = cm.delete(id);
            if (!ok) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrate konnte nicht gelöscht werden.");
                return true;
            }

            Location loc = cr.loc();
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§aCrate §f" + id + " §7(" + cr.type().id() + ") §awurde gelöscht §8@ §7" +
                    loc.getWorld().getName() + " " + loc.getBlockX() + " " + loc.getBlockY() + " " + loc.getBlockZ());
            return true;
        }

        if (sub.equals("movehere")) {
            if (a.length < 2) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§e/crate movehere <id>");
                return true;
            }

            String id = a[1];
            Crate cr = cm.get(id);
            if (cr == null) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrate nicht gefunden.");
                return true;
            }

            Location newLoc = p.getLocation().getBlock().getLocation();

            boolean ok = cm.move(id, newLoc);
            if (!ok) {
                p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrate konnte nicht verschoben werden.");
                return true;
            }

            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§aCrate §f" + id + " §7wurde zu deiner Position verschoben: §8" +
                    newLoc.getWorld().getName() + " " + newLoc.getBlockX() + " " + newLoc.getBlockY() + " " + newLoc.getBlockZ());
            return true;
        }


        sendHelp(p);
        return true;
    }

    private void sendHelp(Player p) {
        p.sendMessage(VulcanoCratesPlugin.PREFIX + "§eCrates Help");
        p.sendMessage("§7/crate list");
        p.sendMessage("§7/crate preview <id>");
        p.sendMessage("§7/crate create <id> <common|legendary|inferno> <welt> <x> <y> <z>");
        p.sendMessage("§7/crate add <id> <chance%> §8(Hand-Item)");
        p.sendMessage("§7/crate remove <id> <index>");
        p.sendMessage("§7/crate respawn <id>");
        p.sendMessage("§7/crate delete <id>");
        p.sendMessage("§7/crate movehere <id>");
        p.sendMessage("§7/key give <type> [spieler] [anzahl]");
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        if (a.length == 1) {
            return List.of("help","list","create","add","remove","preview","respawn","delete","movehere");
        }
        if (a.length == 2) {
            if (a[0].equalsIgnoreCase("create")) {
                return List.of("common","legendary","inferno");
            }
            if (a[0].equalsIgnoreCase("preview")
                    || a[0].equalsIgnoreCase("remove")
                    || a[0].equalsIgnoreCase("respawn")
                    || a[0].equalsIgnoreCase("delete")
                    || a[0].equalsIgnoreCase("movehere")) {
                List<String> ids = new ArrayList<>();
                for (Crate cr : cm.all()) ids.add(cr.id());
                return ids;
            }
        }
        return Collections.emptyList();
    }
}
