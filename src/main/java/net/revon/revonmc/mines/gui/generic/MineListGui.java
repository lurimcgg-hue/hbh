package net.revon.revonmc.mines.gui.generic;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.Flag;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.gui.impl.Access;
import net.revon.revonmc.mines.gui.impl.Fmt;
import net.revon.revonmc.mines.gui.impl.Icons;
import net.revon.revonmc.mines.gui.impl.Items;
import net.revon.revonmc.mines.gui.impl.PagedGui;
import net.revon.revonmc.mines.mine.components.manager.controller.RevonMineController;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** {@code /rm gui}: every mine the player may open. */
public class MineListGui extends PagedGui<RevonMine> {

    public MineListGui(RevonMines plugin, Player player) {
        super(plugin, player);
    }

    @Override
    protected String title() {
        return "&6ʀᴇᴠᴏɴᴍɪɴᴇꜱ &8» &7Mines";
    }

    @Override
    protected List<RevonMine> entries() {
        List<RevonMine> list = new ArrayList<>();
        var manager = plugin.getMineManager();
        if (manager == null) {
            return list;
        }
        for (RevonMine mine : manager.getMines()) {
            if (Access.can(player, "gui", mine.getName())) {
                list.add(mine);
            }
        }
        list.sort(Comparator.comparing(RevonMine::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    @Override
    protected ItemStack icon(RevonMine mine) {
        RevonMineController controller = mine.getController();
        boolean stopped = mine.getFlags().isStopped();
        boolean hasTeleport = mine.getFlagRecursive(Flag.TELEPORT_LOCATION) != null;

        List<String> lore = new ArrayList<>();
        lore.add("&7Display name: &f" + mine.getDisplayName());
        lore.add("&7Status: " + (stopped ? "&cStopped" : "&aRunning"));
        lore.add("&7Resets every: &f" + Fmt.duration(controller.getResetDelay()));
        lore.add("&7Next reset in: &f" + (stopped ? "&7paused" : Fmt.duration(controller.getCountdown())));
        lore.add("&7Regions: &f" + mine.getRegionManager().getChoices().size());
        lore.add("");
        lore.add("&eLeft-click &7to open this mine");
        if (hasTeleport) {
            lore.add("&eRight-click &7to teleport to it");
        }
        return Items.make(Icons.mineIcon(mine), "&6" + mine.getName(), lore);
    }

    @Override
    protected void onEntry(InventoryClickEvent event, RevonMine mine) {
        String name = mine.getName();
        if (event.isRightClick()) {
            if (mine.getFlagRecursive(Flag.TELEPORT_LOCATION) == null) {
                return;
            }
            if (!Access.can(player, "teleport", name)) {
                deny();
                return;
            }
            later(() -> {
                player.closeInventory();
                command("revonmines teleport " + name);
            });
            return;
        }
        later(() -> new MineGui(plugin, player, name).open());
    }

    @Override
    protected ItemStack backItem() {
        return Items.make(Material.BARRIER, "&cClose");
    }

    @Override
    protected void onBack() {
        later(player::closeInventory);
    }

    @Override
    protected void renderFooter(org.bukkit.inventory.Inventory inv) {
        if (entries().isEmpty()) {
            inv.setItem(22, Items.make(Material.BARRIER, "&cNo mines",
                    "&7Create one with &f/rm create <name>&7."));
        }
    }
}
