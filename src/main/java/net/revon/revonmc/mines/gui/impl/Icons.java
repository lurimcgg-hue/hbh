package net.revon.revonmc.mines.gui.impl;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.mine.components.composition.RevonMineBlock;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import org.bukkit.Material;

import java.util.Comparator;
import java.util.Optional;

/** Picks item icons from what a mine is made of. */
public final class Icons {

    private Icons() {
    }

    /** {@code material} when it can be held as an item, otherwise {@code fallback}. */
    public static Material safe(Material material, Material fallback) {
        if (material == null || material.isAir() || !material.isItem()) {
            return fallback;
        }
        return material;
    }

    /** The Bukkit material of a mine block, or null when it cannot be resolved. */
    public static Material materialOf(RevonMineBlock block) {
        try {
            return BukkitAdapter.adapt(block.getBaseBlock().getBlockType());
        } catch (Throwable ex) {
            return null;
        }
    }

    public static Material blockIcon(RevonMineBlock block) {
        return safe(materialOf(block), Material.STONE);
    }

    /** The block with the highest chance of a composition. */
    public static Material compositionIcon(RevonMineComposition composition) {
        return composition.getBlocks().stream()
                .filter(block -> block.getChance() > 0)
                .max(Comparator.comparingDouble(RevonMineBlock::getChance))
                .map(Icons::blockIcon)
                .orElse(Material.BARREL);
    }

    /** The main block of the composition that will fill the mine next. */
    public static Material mineIcon(RevonMine mine) {
        Optional<RevonMineRegion> region = mine.getRegionManager().getUpcoming();
        if (region.isEmpty() && !mine.getRegionManager().getChoices().isEmpty()) {
            region = Optional.of(mine.getRegionManager().getChoices().get(0));
        }
        if (region.isEmpty()) {
            return Material.DIAMOND_PICKAXE;
        }
        Optional<RevonMineComposition> composition = region.get().getCompositionManager().getUpcoming();
        if (composition.isEmpty() && !region.get().getCompositionManager().getChoices().isEmpty()) {
            composition = Optional.of(region.get().getCompositionManager().getChoices().get(0));
        }
        return composition.map(Icons::compositionIcon).orElse(Material.DIAMOND_PICKAXE);
    }
}
