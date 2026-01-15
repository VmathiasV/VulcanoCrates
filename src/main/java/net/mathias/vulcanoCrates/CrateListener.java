package net.mathias.vulcanoCrates;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CrateListener implements Listener {

    private final VulcanoCratesPlugin pl;
    private final CrateManager cm;
    private final Map<UUID, Long> cd = new HashMap<>();

    public CrateListener(VulcanoCratesPlugin pl, CrateManager cm) {
        this.pl = pl;
        this.cm = cm;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Block b = e.getBlock();
        Crate cr = cm.byLocation(b.getLocation());
        if (cr == null) return;

        if (!e.getPlayer().hasPermission("vulcanocrates.admin")) {
            e.setCancelled(true);
            e.getPlayer().sendMessage(VulcanoCratesPlugin.PREFIX + "§cCrates können nicht abgebaut werden.");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) return;
        if (!e.getAction().name().contains("RIGHT_CLICK_BLOCK")) return;

        Block b = e.getClickedBlock();
        Crate cr = cm.byLocation(b.getLocation());
        if (cr == null) return;

        e.setCancelled(true);

        Player p = e.getPlayer();
        long now = System.currentTimeMillis();
        long last = cd.getOrDefault(p.getUniqueId(), 0L);
        if (now - last < pl.getConfig().getLong("settings.click-cooldown-ms", 1200)) return;
        cd.put(p.getUniqueId(), now);

        ItemStack hand = p.getInventory().getItemInMainHand();
        CrateType keyType = null;
        if (hand != null && !hand.getType().isAir()) {
            ItemMeta im = hand.getItemMeta();
            if (im != null && im.hasDisplayName()) {
                keyType = CrateType.fromKeyDisplay(im.getDisplayName());
            }
        }

        if (keyType == null || keyType != cr.type()) {
            PreviewGui.open(p, cr);
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§7Du brauchst den passenden Key um zu öffnen.");
            return;
        }

        if (cr.rewards().isEmpty()) {
            p.sendMessage(VulcanoCratesPlugin.PREFIX + "§cDiese Crate hat keine Rewards.");
            return;
        }

        int amt = hand.getAmount();
        if (amt <= 1) p.getInventory().setItemInMainHand(null);
        else hand.setAmount(amt - 1);

        p.playSound(p.getLocation(), Sound.BLOCK_SHULKER_BOX_OPEN, 1f, 1.2f);
        p.spawnParticle(
                Particle.FLAME,
                b.getLocation().add(0.5, 1, 0.5),
                18, 0.25, 0.25, 0.25, 0.01
        );

        SpinGui.open(pl, p, cr, b.getLocation());
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent e) {
        if (e.getInventory().getHolder() instanceof PreviewGui.Holder
                || e.getInventory().getHolder() instanceof SpinGui.Holder) {
            e.setCancelled(true);
        }
    }
}
