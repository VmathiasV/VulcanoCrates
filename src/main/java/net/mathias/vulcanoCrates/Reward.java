package net.mathias.vulcanoCrates;

import org.bukkit.inventory.ItemStack;

public class Reward {
    private final ItemStack item;
    private double chance;

    public Reward(ItemStack item, double chance) {
        this.item = item;
        this.chance = chance;
    }

    public ItemStack item() { return item.clone(); }
    public double chance() { return chance; }
}
