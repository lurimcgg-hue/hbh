package net.revon.revonmc.mines.command.targets;

import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.api.mine.Targetable;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;

import java.util.Optional;

public class MineTarget {

    private RevonMine mine;
    private RevonMineRegion region;
    private RevonMineComposition composition;

    public MineTarget(RevonMine mine, RevonMineRegion region, RevonMineComposition composition) {
        this.mine = mine;
        this.region = region;
        this.composition = composition;
    }

    public RevonMine getMine() {
        return mine;
    }

    public void setMine(RevonMine mine) {
        this.mine = mine;
    }

    public RevonMineRegion getRegion() {
        return region;
    }

    public void setRegion(RevonMineRegion region) {
        this.region = region;
    }

    public RevonMineComposition getComposition() {
        return composition;
    }

    public void setComposition(RevonMineComposition composition) {
        this.composition = composition;
    }

    public Targetable getTarget() {
        if (composition != null)
            return composition;
        if (region != null)
            return region;
        return mine;
    }

    public String toPath() {
        if (composition != null)
            return mine.getName() + ":" + region.getName() + ":" + composition.getName();
        if (region != null)
            return mine.getName() + ":" + region.getName();
        return mine.getName();
    }

    public static MineTarget resolve(RevonMine mine, String path) {
        if (path == null || path.isEmpty()) {
            return new MineTarget(mine, null, null);
        }

        String[] parts = path.split(":");
        RevonMineRegion region = null;
        RevonMineComposition composition = null;

        if (parts.length > 0) {
            Optional<RevonMineRegion> regionOpt = mine.getRegionManager().get(parts[0]);
            if (regionOpt.isPresent()) {
                region = regionOpt.get();
                if (parts.length > 1) {
                    Optional<RevonMineComposition> compOpt = region.getCompositionManager().get(parts[1]);
                    if (compOpt.isPresent()) {
                        composition = compOpt.get();
                    }
                }
            }
        }

        return new MineTarget(mine, region, composition);
    }

    public void resolveDefaults() {
        if (region == null) {
            Optional<RevonMineRegion> regionOpt = mine.getRegionManager().get("default");
            if (regionOpt.isPresent()) {
                region = regionOpt.get();
                if (composition == null) {
                    Optional<RevonMineComposition> compOpt = region.getCompositionManager().get("default");
                    if (compOpt.isPresent()) {
                        composition = compOpt.get();
                    }
                }
            }
        } else if (composition == null) {
            Optional<RevonMineComposition> compOpt = region.getCompositionManager().get("default");
            if (compOpt.isPresent()) {
                composition = compOpt.get();
            }
        }
    }
}
