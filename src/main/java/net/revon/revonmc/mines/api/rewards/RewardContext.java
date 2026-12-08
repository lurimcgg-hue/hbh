package net.revon.revonmc.mines.api.rewards;

import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.mine.components.composition.RevonMineBlock;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class RewardContext {

    private final String trigger;
    private Player player;
    private Location location;
    private RevonMine mine;
    private RevonMineRegion region;
    private RevonMineComposition composition;
    private RevonMineBlock block;

    private final Map<String, Object> variables = new HashMap<>();

    public RewardContext(String trigger) {
        this.trigger = trigger;
    }

    public String getTrigger() {
        return trigger;
    }

    public Player getPlayer() {
        return player;
    }

    public RewardContext setPlayer(Player player) {
        this.player = player;
        return this;
    }

    public Location getLocation() {
        return location;
    }

    public RewardContext setLocation(Location location) {
        this.location = location;
        return this;
    }

    public RevonMine getMine() {
        return mine;
    }

    public RewardContext setMine(RevonMine mine) {
        this.mine = mine;
        return this;
    }

    public RevonMineRegion getRegion() {
        return region;
    }

    public RewardContext setRegion(RevonMineRegion region) {
        this.region = region;
        return this;
    }

    public RevonMineComposition getComposition() {
        return composition;
    }

    public RewardContext setComposition(RevonMineComposition composition) {
        this.composition = composition;
        return this;
    }

    public RevonMineBlock getBlock() {
        return block;
    }

    public RewardContext setBlock(RevonMineBlock block) {
        this.block = block;
        return this;
    }

    public Object getVariable(String key) {
        return variables.get(key);
    }

    public void setVariable(String key, Object value) {
        variables.put(key, value);
    }
}
