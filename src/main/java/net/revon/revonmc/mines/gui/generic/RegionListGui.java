package net.revon.revonmc.mines.gui.generic;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.gui.impl.Access;
import net.revon.revonmc.mines.gui.impl.Fmt;
import net.revon.revonmc.mines.gui.impl.Items;
import net.revon.revonmc.mines.gui.impl.PagedGui;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** The regions of one mine. */
public class RegionListGui extends PagedGui<RevonMineRegion> {

    private final String mineName;

    public RegionListGui(RevonMines plugin, Player player, String mineName) {
        super(plugin, player);
        this.mineName = mineName;
    }

    @Override
    protected String title() {
        return "&6ʀᴇᴠᴏɴᴍɪɴᴇꜱ &8» &e" + mineName + " &8» &7Regions";
    }

    @Override
    protected List<RevonMineRegion> entries() {
        RevonMine mine = mine(mineName);
        if (mine == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(mine.getRegionManager().getChoices());
    }

    @Override
    protected ItemStack icon(RevonMineRegion region) {
        RevonMine mine = mine(mineName);
        boolean next = mine != null && mine.getRegionManager().getUpcoming()
                .map(upcoming -> upcoming.getName().equals(region.getName())).orElse(false);

        List<String> lore = new ArrayList<>();
        lore.add("&7Type: &f" + Fmt.pretty(region.getType().name()));
        lore.add("&7Chance: &f" + Fmt.number(region.getChance()) + "%");
        lore.add("&7Blocks in it: &f" + region.getVolume());
        lore.add("&7Compositions: &f" + region.getCompositionManager().getChoices().size());
        if (next) {
            lore.add("&aThis region fills the mine next.");
        }
        lore.add("");
        lore.add("&eLeft-click &7open its compositions");
        lore.add("&eRight-click &7reset only this region");
        lore.add("&eShift + right-click &7delete it");
        Material icon = region.getType() == RevonMineRegion.RegionType.SCHEMATIC
                ? Material.STRUCTURE_BLOCK : Material.GRASS_BLOCK;
        return Items.make(icon, "&a" + region.getName(), lore);
    }

    @Override
    protected void onEntry(InventoryClickEvent event, RevonMineRegion region) {
        String regionName = region.getName();
        String path = mineName + ":" + regionName;

        if (event.isRightClick() && event.isShiftClick()) {
            if (!Access.can(player, "delete", mineName)) {
                deny();
                return;
            }
            later(() -> new ConfirmGui(plugin, player, "&cDelete the region &e" + regionName + "&c?",
                    List.of("&7Its compositions and blocks go with it.", "&7You can restore it with &f/rm undo&7."),
                    () -> {
                        command("revonmines delete " + path);
                        new RegionListGui(plugin, player, mineName).open();
                    },
                    () -> new RegionListGui(plugin, player, mineName).open()).open());
            return;
        }
        if (event.isRightClick()) {
            if (!Access.can(player, "reset", mineName)) {
                deny();
                return;
            }
            command("revonmines reset " + path);
            return;
        }
        later(() -> new CompositionListGui(plugin, player, mineName, regionName).open());
    }

    @Override
    protected ItemStack backItem() {
        return Items.make(Material.ARROW, "&eBack to the mine");
    }

    @Override
    protected void onBack() {
        later(() -> new MineGui(plugin, player, mineName).open());
    }
}
