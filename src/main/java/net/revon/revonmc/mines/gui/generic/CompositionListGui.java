package net.revon.revonmc.mines.gui.generic;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.gui.impl.Access;
import net.revon.revonmc.mines.gui.impl.Fmt;
import net.revon.revonmc.mines.gui.impl.Icons;
import net.revon.revonmc.mines.gui.impl.Items;
import net.revon.revonmc.mines.gui.impl.PagedGui;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** The compositions (sets of blocks) of one region. */
public class CompositionListGui extends PagedGui<RevonMineComposition> {

    private final String mineName;
    private final String regionName;

    public CompositionListGui(RevonMines plugin, Player player, String mineName, String regionName) {
        super(plugin, player);
        this.mineName = mineName;
        this.regionName = regionName;
    }

    private RevonMineRegion region() {
        RevonMine mine = mine(mineName);
        return mine == null ? null : mine.getRegionManager().get(regionName).orElse(null);
    }

    @Override
    protected String title() {
        return "&6ʀᴇᴠᴏɴᴍɪɴᴇꜱ &8» &e" + mineName + " &8» &a" + regionName;
    }

    @Override
    protected List<RevonMineComposition> entries() {
        RevonMineRegion region = region();
        if (region == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(region.getCompositionManager().getChoices());
    }

    @Override
    protected ItemStack icon(RevonMineComposition composition) {
        RevonMineRegion region = region();
        boolean next = region != null && region.getCompositionManager().getUpcoming()
                .map(upcoming -> upcoming.getName().equals(composition.getName())).orElse(false);
        double sum = composition.getChanceSum();
        String sumColor = Math.abs(sum - 100.0) < 0.005 ? "&a" : "&e";

        List<String> lore = new ArrayList<>();
        lore.add("&7Chance to be picked: &f" + Fmt.number(composition.getChance()) + "%");
        lore.add("&7Blocks: &f" + composition.getBlocks().size());
        lore.add("&7Block chances add up to: " + sumColor + Fmt.number(sum) + "%");
        if (next) {
            lore.add("&aThis composition fills the region next.");
        }
        lore.add("");
        lore.add("&eLeft-click &7open its blocks");
        lore.add("&eShift + right-click &7delete it");
        return Items.make(Icons.compositionIcon(composition), "&b" + composition.getName(), lore);
    }

    @Override
    protected void onEntry(InventoryClickEvent event, RevonMineComposition composition) {
        String compName = composition.getName();
        if (event.isRightClick() && event.isShiftClick()) {
            if (!Access.can(player, "delete", mineName)) {
                deny();
                return;
            }
            String path = mineName + ":" + regionName + ":" + compName;
            later(() -> new ConfirmGui(plugin, player, "&cDelete the composition &e" + compName + "&c?",
                    List.of("&7Its blocks go with it.", "&7You can restore it with &f/rm undo&7."),
                    () -> {
                        command("revonmines delete " + path);
                        new CompositionListGui(plugin, player, mineName, regionName).open();
                    },
                    () -> new CompositionListGui(plugin, player, mineName, regionName).open()).open());
            return;
        }
        if (event.isLeftClick()) {
            later(() -> new BlockListGui(plugin, player, mineName, regionName, compName).open());
        }
    }

    @Override
    protected ItemStack backItem() {
        return Items.make(Material.ARROW, "&eBack to the regions");
    }

    @Override
    protected void onBack() {
        later(() -> new RegionListGui(plugin, player, mineName).open());
    }
}
