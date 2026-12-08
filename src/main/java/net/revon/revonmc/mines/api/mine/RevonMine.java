package net.revon.revonmc.mines.api.mine;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.serialization.SectionSerializable;
import net.revon.revonmc.mines.mine.components.MineFlags;
import net.revon.revonmc.mines.mine.components.manager.choice.ChoiceManager;
import net.revon.revonmc.mines.mine.components.manager.controller.RevonMineController;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import net.revon.revonmc.mines.api.rewards.RewardHolder;

/**
 * A regenerating mine. The user of this interface has precise
 * control over manipulating this mine.
 *
 * @author CatalysmRL
 */
public interface RevonMine extends SectionSerializable, PropertyHolder, Targetable, RewardHolder {

    RevonMines getPlugin();

    /**
     * Ticks the mine and notifys it to perform various actions
     * depending on the configuration of the mine. This method may
     * trigger to decrement the countdown, reset the mine, broadcast
     * messages to nearby players. This method gets called every second
     * by the underlying {@link net.revon.revonmc.mines.managers.MineManager}
     * and gets triggered by a BlockBreakListener if the mine is configured
     * to reset by percentage
     * <p>
     * Calling this method async may have unwanted side effects.
     *
     * @see net.revon.revonmc.mines.managers.MineManager
     */
    void tick();

    void reset(RevonMines plugin);

    /**
     * Gets the name of the mine which is used as a unique identifier.
     *
     * @return the mines name
     */
    String getName();

    /**
     * Sets the name of the mine which is used as a unique identifier.
     * This should usually not be set directly since it may cause
     * unwanted side effects such as duplicate files etc.
     * To rename a mine, use {@link net.revon.revonmc.mines.managers.MineManager}
     *
     * @param name the unique identifiable name
     * @see net.revon.revonmc.mines.managers.MineManager
     */
    void setName(String name);

    String getDisplayName();

    void setDisplayName(String displayName);

    RevonMineController getController();

    void setController(RevonMineController controller);

    ChoiceManager<RevonMineRegion> getRegionManager();

    MineFlags getFlags();

    RevonMine clone();
}
