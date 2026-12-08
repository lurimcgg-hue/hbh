package net.revon.revonmc.mines.mine.abstraction;

import java.util.HashMap;
import java.util.Map;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.mine.components.manager.choice.ChoiceManager;
import net.revon.revonmc.mines.mine.components.manager.controller.RevonMineController;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import net.revon.revonmc.mines.api.rewards.Reward;
import net.revon.revonmc.mines.api.rewards.RewardHolder;
import net.revon.revonmc.mines.mine.components.MineFlags;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractRevonMine implements RevonMine, RewardHolder, Cloneable {

    protected final RevonMines plugin;

    protected String name;
    protected String displayName;
    protected RevonMineController controller;
    protected ChoiceManager<RevonMineRegion> regionManager;

    protected MineFlags flags;
    protected List<Reward> rewards;

    public AbstractRevonMine(RevonMines plugin, String name) {
        this.plugin = plugin;
        this.name = name;
        this.displayName = "default";
        controller = new RevonMineController(this);
        regionManager = new ChoiceManager<>();
        flags = new MineFlags();
        rewards = new ArrayList<>();
    }

    @Override
    public void tick() {
        if (flags.isStopped())
            return;
        controller.tick();
    }

    @Override
    public void reset(RevonMines plugin) {
        regionManager.getUpcoming().ifPresent(region -> plugin.getMineManager().resetRegion(region));
        regionManager.next();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        if ("*".equals(name))
            throw new IllegalArgumentException();
        this.name = name;
    }

    @Override
    public String getDisplayName() {
        return "default".equals(displayName) ? name : displayName;
    }

    @Override
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public RevonMineController getController() {
        return controller;
    }

    @Override
    public void setController(RevonMineController controller) {
        this.controller = controller;
    }

    @Override
    public ChoiceManager<RevonMineRegion> getRegionManager() {
        return regionManager;
    }

    @Override
    public MineFlags getFlags() {
        return flags;
    }

    @Override
    public RevonMines getPlugin() {
        return plugin;
    }

    @Override
    public <T> T getFlag(net.revon.revonmc.mines.api.mine.Flag<T> flag) {
        return flags.get(flag);
    }

    @Override
    public <T> void setFlag(net.revon.revonmc.mines.api.mine.Flag<T> flag, T value) {
        flags.set(flag, value);
    }

    @Override
    public boolean hasFlag(net.revon.revonmc.mines.api.mine.Flag<?> flag) {
        return flags.get(flag) != null;
    }

    @Override
    public net.revon.revonmc.mines.api.mine.PropertyHolder getParent() {
        return null;
    }

    @Override
    public List<Reward> getRewards() {
        return rewards;
    }

    @Override
    public void addReward(Reward reward) {
        if (reward != null && !rewards.contains(reward)) {
            rewards.add(reward);
        }
    }

    @Override
    public void removeReward(Reward reward) {
        rewards.remove(reward);
    }

    @Override
    public RevonMine clone() {
        try {
            AbstractRevonMine clone = (AbstractRevonMine) super.clone();

            clone.flags = this.flags.clone();
            clone.rewards = new ArrayList<>(this.rewards);

            // Manually clone controller to ensure the new mine instance is used
            clone.controller = new RevonMineController(clone);
            clone.controller.setResetMode(this.controller.getResetMode());
            clone.controller.setResetDelay(this.controller.getResetDelay());
            clone.controller.setResetPercentage(this.controller.getResetPercentage());
            clone.controller.setCountdown(this.controller.getCountdown());
            clone.controller.setBlockCount(this.controller.getBlockCount());

            clone.regionManager = new ChoiceManager<>();
            for (RevonMineRegion region : this.regionManager.getChoices()) {
                RevonMineRegion clonedRegion = region.clone();
                clonedRegion.setMine(clone);
                clone.regionManager.add(clonedRegion);

                if (this.regionManager.getCurrent().isPresent() &&
                        this.regionManager.getCurrent().get().getName().equals(region.getName())) {
                    clone.regionManager.setCurrent(clonedRegion);
                }
                if (this.regionManager.getUpcoming().isPresent() &&
                        this.regionManager.getUpcoming().get().getName().equals(region.getName())) {
                    clone.regionManager.setUpcoming(clonedRegion);
                }
            }

            return clone;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
