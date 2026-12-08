package net.revon.revonmc.mines.mine.components.region;

import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.regions.RegionSelector;
import net.revon.revonmc.mines.api.serialization.SectionSerializable;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.api.mine.PropertyHolder;
import net.revon.revonmc.mines.api.mine.Targetable;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.manager.choice.Choice;
import net.revon.revonmc.mines.mine.components.manager.choice.ChoiceManager;
import net.revon.revonmc.mines.mine.components.manager.choice.Identifiable;
import net.revon.revonmc.mines.api.rewards.RewardHolder;

public interface RevonMineRegion
        extends Identifiable, Choice, SectionSerializable, PropertyHolder, Targetable, RewardHolder {

    void setMine(RevonMine mine);

    boolean contains(org.bukkit.Location location);

    String getName();

    void setName(String name);

    void fill();

    /**
     * @throws IncompleteRegionException if the selection isn't complete. Checked in WorldEdit, unchecked
     *                                   in FAWE, so always declare and handle it.
     */
    void redefineRegion(RegionSelector selector) throws IncompleteRegionException;

    RegionType getType();

    ChoiceManager<RevonMineComposition> getCompositionManager();

    long getVolume();

    RevonMineRegion clone();

    enum RegionType {
        SELECTION,
        SCHEMATIC
    }
}
