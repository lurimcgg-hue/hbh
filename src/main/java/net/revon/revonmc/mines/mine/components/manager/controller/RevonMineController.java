package net.revon.revonmc.mines.mine.components.manager.controller;

import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.api.serialization.SectionSerializable;
import org.bukkit.configuration.ConfigurationSection;

public class RevonMineController implements SectionSerializable, Cloneable {

    private final RevonMine mine;

    private ResetMode resetMode = ResetMode.TIME;
    private int resetDelay;
    private double resetPercentage;

    private int countdown;
    private long blockCount;

    public RevonMineController(RevonMine mine) {
        this.mine = mine;
    }

    public void tick() {
        switch (resetMode) {
            case TIME -> tickTime();
            case PERCENTAGE -> tickPercentage();
            case TIME_PERCENTAGE -> {
                if (!tickTime()) {
                    tickPercentage();
                }
            }
        }
    }

    public boolean tickTime() {
        if (resetDelay < 0)
            return true;

        if (countdown <= 0) {
            countdown = resetDelay;
            mine.reset(mine.getPlugin());
            return true;
        }

        countdown--;
        return false;
    }

    public boolean tickPercentage() {
        // Implement logic for PERCENTAGE mode
        return false;
    }

    @Override
    public void serialize(ConfigurationSection section) {
        section.set("reset-mode", resetMode.toString());
        section.set("reset-delay", resetDelay);
        section.set("reset-percentage", resetPercentage);

        section.set("countdown", countdown);
    }

    public static RevonMineController deserialize(ConfigurationSection section, RevonMine mine) {
        ResetMode mode = ResetMode.valueOf(section.getString("reset-mode"));
        int resetDelay = section.getInt("reset-delay", -0);
        double resetPercentage = section.getDouble("reset-percentage", 0d);

        int countdown = section.getInt("countdown", 0);

        RevonMineController controller = new RevonMineController(mine);
        controller.setResetMode(mode);
        controller.setResetDelay(resetDelay);
        controller.setResetPercentage(resetPercentage);
        controller.setCountdown(countdown);
        return controller;
    }

    public ResetMode getResetMode() {
        return resetMode;
    }

    public void setResetMode(ResetMode resetMode) {
        this.resetMode = resetMode;
    }

    public int getResetDelay() {
        return resetDelay;
    }

    public void setResetDelay(int resetDelay) {
        this.resetDelay = resetDelay;
    }

    public double getResetPercentage() {
        return resetPercentage;
    }

    public void setResetPercentage(double resetPercentage) {
        this.resetPercentage = resetPercentage;
    }

    public int getCountdown() {
        return countdown;
    }

    public void setCountdown(int countdown) {
        this.countdown = countdown;
    }

    public long getBlockCount() {
        return blockCount;
    }

    public void setBlockCount(long blockCount) {
        this.blockCount = blockCount;
    }

    public enum ResetMode {
        TIME,
        PERCENTAGE,
        TIME_PERCENTAGE
    }

    @Override
    public RevonMineController clone() {
        RevonMineController clone = new RevonMineController(null); // mine will be set later
        clone.resetMode = this.resetMode;
        clone.resetDelay = this.resetDelay;
        clone.resetPercentage = this.resetPercentage;
        clone.countdown = this.countdown;
        clone.blockCount = this.blockCount;
        return clone;
    }
}
