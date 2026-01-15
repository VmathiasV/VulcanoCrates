package net.mathias.vulcanoCrates;

import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public class Crate {
    private final String id;
    private final CrateType type;
    private final Location loc;
    private final List<Reward> rewards = new ArrayList<>();

    public Crate(String id, CrateType type, Location loc) {
        this.id = id;
        this.type = type;
        this.loc = loc;
    }

    public String id() { return id; }
    public CrateType type() { return type; }
    public Location loc() { return loc; }
    public List<Reward> rewards() { return rewards; }

    public void addReward(Reward r) { rewards.add(r); }
    public boolean removeReward(int index) {
        if (index < 1 || index > rewards.size()) return false;
        rewards.remove(index - 1);
        return true;
    }
}
