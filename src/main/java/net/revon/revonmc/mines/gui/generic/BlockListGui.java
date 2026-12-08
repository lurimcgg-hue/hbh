package net.revon.revonmc.mines.gui.generic;

import com.sk89q.worldedit.extension.input.InputParseException;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.gui.impl.Access;
import net.revon.revonmc.mines.gui.impl.ChatPrompt;
import net.revon.revonmc.mines.gui.impl.Fmt;
import net.revon.revonmc.mines.gui.impl.Icons;
import net.revon.revonmc.mines.gui.impl.Items;
import net.revon.revonmc.mines.gui.impl.PagedGui;
import net.revon.revonmc.mines.mine.components.composition.RevonMineBlock;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.utils.message.Message;
import net.revon.revonmc.mines.utils.undo.UndoManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/** The blocks of one composition, with their chances. */
public class BlockListGui extends PagedGui<RevonMineBlock> {

    private static final int SUMMARY = 47;
    private static final int ADD = 51;

    private final String mineName;
    private final String regionName;
    private final String compositionName;

    public BlockListGui(RevonMines plugin, Player player, String mineName, String regionName,
            String compositionName) {
        super(plugin, player);
        this.mineName = mineName;
        this.regionName = regionName;
        this.compositionName = compositionName;
    }

    private String path() {
        return mineName + ":" + regionName + ":" + compositionName;
    }

    private RevonMineComposition composition() {
        RevonMine mine = mine(mineName);
        if (mine == null) {
            return null;
        }
        var region = mine.getRegionManager().get(regionName).orElse(null);
        return region == null ? null : region.getCompositionManager().get(compositionName).orElse(null);
    }

    @Override
    protected String title() {
        return "&6ʀᴇᴠᴏɴᴍɪɴᴇꜱ &8» &e" + mineName + " &8» &a" + regionName + " &8» &b" + compositionName;
    }

    @Override
    protected List<RevonMineBlock> entries() {
        RevonMineComposition composition = composition();
        if (composition == null) {
            return new ArrayList<>();
        }
        List<RevonMineBlock> list = new ArrayList<>(composition.getBlocks());
        list.sort(Comparator.comparingDouble(RevonMineBlock::getChance).reversed());
        return list;
    }

    private static String label(RevonMineBlock block) {
        Material material = Icons.materialOf(block);
        return material == null ? "Unknown block" : Fmt.pretty(material.name());
    }

    @Override
    protected ItemStack icon(RevonMineBlock block) {
        List<String> lore = new ArrayList<>();
        lore.add("&7Chance: &f" + Fmt.number(block.getChance()) + "%");
        lore.add("&7Drops: &f" + Fmt.pretty(block.getDropType().name()));
        if (block.getItems() != null && !block.getItems().isEmpty()) {
            lore.add("&7Custom drop items: &f" + block.getItems().size());
        }
        lore.add("");
        lore.add("&eLeft-click &7change the chance");
        lore.add("&eShift + right-click &7remove the block");
        return Items.make(Icons.blockIcon(block), "&f" + label(block), lore);
    }

    @Override
    protected void onEntry(InventoryClickEvent event, RevonMineBlock block) {
        if (event.isRightClick() && event.isShiftClick()) {
            if (!Access.can(player, "delete", mineName)) {
                deny();
                return;
            }
            later(() -> new ConfirmGui(plugin, player, "&cRemove &f" + label(block) + "&c?",
                    List.of("&7From the composition &b" + compositionName + "&7.",
                            "&7You can restore it with &f/rm undo&7."),
                    () -> {
                        mutate("gui: remove block", blocks -> blocks.remove(block));
                        reopen();
                    },
                    this::reopen).open());
            return;
        }
        if (event.isLeftClick()) {
            if (!Access.can(player, "set", mineName)) {
                deny();
                return;
            }
            ChatPrompt.ask(plugin, player,
                    "&7Type the new chance of &f" + label(block) + " &7in chat &8(0 to 100)&7.",
                    input -> {
                        Double chance = Fmt.parsePercent(input);
                        if (chance == null) {
                            say("&cThat is not a valid chance. Type a number from 0 to 100.");
                        } else {
                            setChance(block, chance);
                        }
                        reopen();
                    }, this::reopen);
        }
    }

    /** Swaps the block for a copy with the new chance, so the undo snapshot keeps the old one. */
    private void setChance(RevonMineBlock block, double chance) {
        RevonMineBlock replacement;
        try {
            replacement = new RevonMineBlock(block.getBlockString(), chance, block.getDropType(),
                    new ArrayList<>(block.getItems()));
        } catch (InputParseException | IllegalArgumentException ex) {
            say("&cCould not change the chance: " + ex.getMessage());
            return;
        }
        block.getRewards().forEach(replacement::addReward);
        mutate("gui: change block chance", blocks -> {
            int index = blocks.indexOf(block);
            if (index >= 0) {
                blocks.set(index, replacement);
            }
        });
    }

    /** Applies a change to a copy of the block list, records undo, saves the mine. */
    private void mutate(String description, Consumer<List<RevonMineBlock>> change) {
        RevonMine mine = mine(mineName);
        RevonMineComposition composition = composition();
        if (mine == null || composition == null) {
            return;
        }
        List<RevonMineBlock> blocks = new ArrayList<>(composition.getBlocks());
        change.accept(blocks);
        UndoManager.record(player, List.of(mine), description);
        composition.setBlocks(blocks);
        try {
            plugin.getMineManager().saveMine(mine);
        } catch (IOException ex) {
            Message.MINE_SAVE_EXCEPTION.send(player, mine.getName());
        }
    }

    private void reopen() {
        new BlockListGui(plugin, player, mineName, regionName, compositionName).open();
    }

    @Override
    protected void renderFooter(Inventory inv) {
        RevonMineComposition composition = composition();
        if (composition != null) {
            double sum = composition.getChanceSum();
            double rest = 100.0 - sum;
            inv.setItem(SUMMARY, Items.make(Material.BOOK, "&7Chances add up to &f" + Fmt.number(sum) + "%",
                    rest >= 0 ? "&7Room left: &a" + Fmt.number(rest) + "%" : "&cOver by: " + Fmt.number(-rest) + "%"));
        }
        List<String> add = new ArrayList<>(List.of("&7Click, then type the block and its chance",
                "&7in chat, for example &fdiamond_ore 5&7."));
        if (!Access.can(player, "set", mineName)) {
            add.add("");
            add.add("&cYou do not have permission.");
        }
        inv.setItem(ADD, Items.make(Material.EMERALD, "&aAdd a block", add));
    }

    @Override
    protected void onFooter(InventoryClickEvent event, int slot) {
        if (slot != ADD) {
            return;
        }
        if (!Access.can(player, "set", mineName)) {
            deny();
            return;
        }
        click();
        ChatPrompt.ask(plugin, player,
                "&7Type the block and its chance in chat &8(for example &fdiamond_ore 5&8, chance is optional)&7.",
                this::addBlock, this::reopen);
    }

    private void addBlock(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts[0].isEmpty() || parts.length > 2) {
            say("&cType a block and optionally a chance, like &fdiamond_ore 5&c.");
            reopen();
            return;
        }
        double chance = 100.0;
        if (parts.length == 2) {
            Double parsed = Fmt.parsePercent(parts[1]);
            if (parsed == null) {
                say("&cThat is not a valid chance. Type a number from 0 to 100.");
                reopen();
                return;
            }
            chance = parsed;
        }
        command("revonmines set " + path() + " " + parts[0] + " " + Fmt.number(chance));
        reopen();
    }

    @Override
    protected ItemStack backItem() {
        return Items.make(Material.ARROW, "&eBack to the compositions");
    }

    @Override
    protected void onBack() {
        later(() -> new CompositionListGui(plugin, player, mineName, regionName).open());
    }
}
