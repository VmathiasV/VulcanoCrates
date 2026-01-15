package net.mathias.vulcanoCrates;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SpinGui {

    public static class Holder implements InventoryHolder {
        @Override public Inventory getInventory() { return null; }
    }

    private static final int[] MIDDLE_ROW = {9,10,11,12,13,14,15,16,17};
    private static final int[] HIGHLIGHT_SLOTS = {4,12,14,22};

    public static void open(VulcanoCratesPlugin pl, Player p, Crate cr) {
        open(pl, p, cr, p.getLocation());
    }

    public static void open(VulcanoCratesPlugin pl, Player p, Crate cr, Location origin) {
        Inventory inv = Bukkit.createInventory(new Holder(), 27, "§8Opening §7• §f" + cr.id());

        ItemStack gray = pane(Material.GRAY_STAINED_GLASS_PANE);
        ItemStack glow = pane(Material.ORANGE_STAINED_GLASS_PANE);

        for (int i = 0; i <= 8; i++) inv.setItem(i, gray);
        for (int i = 18; i <= 26; i++) inv.setItem(i, gray);

        p.openInventory(inv);

        List<Reward> rewards = cr.rewards();
        Random rnd = new Random();
        Reward win = pick(rewards, rnd);

        List<ItemStack> reel = new ArrayList<>();
        for (int i = 0; i < MIDDLE_ROW.length; i++) {
            reel.add(rewards.get(rnd.nextInt(rewards.size())).item());
        }
        render(inv, reel);

        int totalShifts = 60 + rnd.nextInt(20);

        spawnOpenRing(pl, origin);

        new BukkitRunnable() {
            int shifts = 0;
            int delay = 1;
            int delayCounter = 0;
            boolean blink = false;

            @Override
            public void run() {
                delayCounter++;
                if (delayCounter < delay) return;
                delayCounter = 0;

                double prog = shifts / (double) totalShifts;

                ItemStack next;
                if (shifts == totalShifts - 5) {
                    next = win.item();
                } else {
                    next = rewards.get(rnd.nextInt(rewards.size())).item();
                }

                reel.add(0, next);
                if (reel.size() > MIDDLE_ROW.length) reel.remove(reel.size() - 1);

                render(inv, reel);

                float pitch = (float) (1.8 - 1.2 * prog);
                if (pitch < 0.6f) pitch = 0.6f;

                p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, pitch);

                shifts++;

                if (shifts > totalShifts * 0.55) delay = 2;
                if (shifts > totalShifts * 0.75) delay = 3;
                if (shifts > totalShifts * 0.88) delay = 4;
                if (shifts > totalShifts * 0.95) delay = 5;

                if (prog > 0.80) {
                    blink = !blink;
                    ItemStack b = blink ? glow : gray;
                    for (int s : HIGHLIGHT_SLOTS) inv.setItem(s, b);
                }

                if (shifts >= totalShifts) {
                    inv.setItem(13, win.item());

                    for (int s : HIGHLIGHT_SLOTS) inv.setItem(s, glow);

                    p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1.2f);
                    p.spawnParticle(Particle.FIREWORK, p.getLocation().add(0,1,0), 18, .4,.6,.4, .02);

                    p.getInventory().addItem(win.item());

                    cancel();
                    Bukkit.getScheduler().runTaskLater(pl, () -> p.closeInventory(), 30L);
                }
            }
        }.runTaskTimer(pl, 0L, 1L);
    }

    private static void render(Inventory inv, List<ItemStack> reel) {
        for (int i = 0; i < MIDDLE_ROW.length; i++) {
            inv.setItem(MIDDLE_ROW[i], reel.get(i));
        }
    }

    private static Reward pick(List<Reward> rewards, Random rnd) {
        double total = 0;
        for (Reward r : rewards) total += r.chance();

        double roll = rnd.nextDouble() * total;
        double cur = 0;
        for (Reward r : rewards) {
            cur += r.chance();
            if (roll <= cur) return r;
        }
        return rewards.get(rewards.size() - 1);
    }

    private static ItemStack pane(Material m) {
        ItemStack it = new ItemStack(m);
        ItemMeta im = it.getItemMeta();
        if (im != null) {
            im.setDisplayName(" ");
            it.setItemMeta(im);
        }
        return it;
    }

    private static void spawnOpenRing(VulcanoCratesPlugin pl, Location origin) {
        Location c = origin.clone().add(0.5, 0.2, 0.5);
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                t += 2;
                double r = 1.2;

                for (int i = 0; i < 18; i++) {
                    double ang = (Math.PI * 2) * i / 18.0;
                    double x = Math.cos(ang) * r;
                    double z = Math.sin(ang) * r;

                    c.getWorld().spawnParticle(Particle.FLAME, c.clone().add(x, 0, z), 1, 0,0,0, 0);
                    c.getWorld().spawnParticle(Particle.LAVA,  c.clone().add(x, 0.1, z), 1, 0,0,0, 0);
                }

                if (t >= 40) cancel();
            }
        }.runTaskTimer(pl, 0L, 2L);
    }
}
