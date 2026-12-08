package net.revon.revonmc.mines.gui.generic;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.Flag;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.gui.impl.Access;
import net.revon.revonmc.mines.gui.impl.BaseGui;
import net.revon.revonmc.mines.gui.impl.ChatPrompt;
import net.revon.revonmc.mines.gui.impl.Fmt;
import net.revon.revonmc.mines.gui.impl.Icons;
import net.revon.revonmc.mines.gui.impl.Items;
import net.revon.revonmc.mines.mine.components.manager.controller.RevonMineController;
import net.revon.revonmc.mines.mine.components.manager.controller.RevonMineController.ResetMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/** {@code /rm gui <mine>}: the control panel of one mine. */
public class MineGui extends BaseGui {

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_.+\\-]{1,32}");

    private static final int INFO = 4;
    private static final int RESET = 10;
    private static final int TOGGLE = 11;
    private static final int MODE = 12;
    private static final int TIMER = 13;
    private static final int PERCENT = 14;
    private static final int TELEPORT = 15;
    private static final int SET_TELEPORT = 16;
    private static final int REGIONS = 19;
    private static final int DISPLAY_NAME = 20;
    private static final int RENAME = 21;
    private static final int DELETE = 25;
    private static final int BACK = 40;

    private final String mineName;

    public MineGui(RevonMines plugin, Player player, String mineName) {
        super(plugin, player);
        this.mineName = mineName;
    }

    @Override
    protected String title() {
        return "&6ʀᴇᴠᴏɴᴍɪɴᴇꜱ &8» &e" + mineName;
    }

    @Override
    protected int rows() {
        return 5;
    }

    @Override
    protected void render(Inventory inv) {
        RevonMine mine = mine(mineName);
        inv.setItem(BACK, Items.make(Material.ARROW, "&eBack to the mine list"));
        if (mine == null) {
            inv.setItem(22, Items.make(Material.BARRIER, "&cThis mine no longer exists"));
            Items.fillEmpty(inv, Items.filler());
            return;
        }

        RevonMineController controller = mine.getController();
        boolean stopped = mine.getFlags().isStopped();
        ResetMode mode = controller.getResetMode();
        boolean timed = mode != ResetMode.PERCENTAGE;
        boolean hasTeleport = mine.getFlagRecursive(Flag.TELEPORT_LOCATION) != null;

        String next = stopped ? "&7paused"
                : !timed ? "&7not timed"
                : "&f" + Fmt.duration(controller.getCountdown());
        inv.setItem(INFO, Items.make(Icons.mineIcon(mine), "&6" + mine.getName(),
                "&7Display name: &f" + mine.getDisplayName(),
                "&7Status: " + (stopped ? "&cStopped" : "&aRunning"),
                "&7Reset mode: &f" + modeName(mode),
                "&7Resets every: &f" + Fmt.duration(controller.getResetDelay()),
                "&7Next reset in: " + next,
                "&7Regions: &f" + mine.getRegionManager().getChoices().size()));

        inv.setItem(RESET, action("reset", Material.TNT, "&cReset now",
                "&7Refills the mine with its blocks."));
        inv.setItem(TOGGLE, stopped
                ? action("start", Material.LIME_DYE, "&aStart", "&7The mine is stopped.", "&7Click to let it reset again.")
                : action("stop", Material.RED_DYE, "&cStop", "&7The mine is running.", "&7Click to pause its timer."));
        List<String> modeLore = new ArrayList<>(List.of(
                "&7Time: resets on the timer.",
                "&7Percentage: resets by mined percentage.",
                "&7Time Percentage: both."));
        if (mode == ResetMode.PERCENTAGE) {
            modeLore.add("");
            modeLore.add("&cPercentage resets are not active yet:");
            modeLore.add("&cthis mine will NOT reset by itself.");
        }
        modeLore.add("");
        modeLore.add("&eLeft-click &7next mode");
        modeLore.add("&eRight-click &7previous mode");
        inv.setItem(MODE, action("resetmode", Material.COMPARATOR, "&eReset mode: &f" + modeName(mode),
                modeLore.toArray(new String[0])));
        inv.setItem(TIMER, action("timer", Material.CLOCK, "&eReset delay: &f" + Fmt.duration(controller.getResetDelay()),
                "&7Click, then type the new delay in chat",
                "&7(for example &f30s&7, &f5m&7, &f1h30m&7)."));
        inv.setItem(PERCENT, action("resetpercentage", Material.EXPERIENCE_BOTTLE,
                "&eReset percentage: &f" + Fmt.number(controller.getResetPercentage()) + "%",
                "&7Click, then type a number from 0 to 100",
                "&7in chat. Used by the percentage modes."));
        inv.setItem(TELEPORT, action("teleport", Material.ENDER_PEARL, "&bTeleport to the mine",
                hasTeleport ? "&7Click to teleport." : "&cNo teleport location set yet."));
        inv.setItem(SET_TELEPORT, action("setteleport", Material.COMPASS, "&bSet teleport here",
                "&7Uses your current position."));

        inv.setItem(REGIONS, Items.make(Material.GRASS_BLOCK, "&aRegions & blocks",
                "&7Open the regions of this mine and",
                "&7edit their compositions and blocks."));
        inv.setItem(DISPLAY_NAME, action("displayname", Material.NAME_TAG, "&eDisplay name",
                "&7Now: &f" + mine.getDisplayName(),
                "&7Click, then type the new display name."));
        inv.setItem(RENAME, action("rename", Material.WRITABLE_BOOK, "&eRename the mine",
                "&7Click, then type the new name",
                "&7(letters, numbers, - _ . only)."));
        inv.setItem(DELETE, action("delete", Material.BARRIER, "&4Delete the mine",
                "&7Asks for confirmation first.",
                "&7You can bring it back with &f/rm undo&7."));

        Items.fillEmpty(inv, Items.filler());
    }

    /** A button that needs the permission of the command behind it. */
    private ItemStack action(String permission, Material material, String name, String... lore) {
        List<String> lines = new ArrayList<>();
        for (String line : lore) {
            if (line != null) {
                lines.add(line);
            }
        }
        if (!Access.can(player, permission, mineName)) {
            lines.add("");
            lines.add("&cYou do not have permission.");
        }
        return Items.make(material, name, lines);
    }

    @Override
    protected void onClick(InventoryClickEvent event, int slot) {
        if (slot == BACK) {
            click();
            later(() -> new MineListGui(plugin, player).open());
            return;
        }
        RevonMine mine = mine(mineName);
        if (mine == null) {
            return;
        }
        switch (slot) {
            case RESET -> perform("reset", "revonmines reset " + mineName);
            case TOGGLE -> {
                String action = mine.getFlags().isStopped() ? "start" : "stop";
                perform(action, "revonmines " + action + " " + mineName);
            }
            case MODE -> cycleMode(event, mine);
            case TIMER -> ask("timer", "&7Type the new reset delay in chat &8(&f30s&8, &f5m&8, &f1h30m&8)&7.",
                    this::setDelay);
            case PERCENT -> ask("resetpercentage", "&7Type the reset percentage in chat &8(0 to 100)&7.",
                    this::setPercentage);
            case TELEPORT -> {
                if (!Access.can(player, "teleport", mineName)) {
                    deny();
                    return;
                }
                click();
                later(() -> {
                    player.closeInventory();
                    command("revonmines teleport " + mineName);
                });
            }
            case SET_TELEPORT -> perform("setteleport", "revonmines setteleport " + mineName);
            case REGIONS -> {
                click();
                later(() -> new RegionListGui(plugin, player, mineName).open());
            }
            case DISPLAY_NAME -> ask("displayname", "&7Type the new display name in chat.", this::setDisplayName);
            case RENAME -> ask("rename", "&7Type the new name of the mine in chat.", this::rename);
            case DELETE -> confirmDelete();
            default -> {
            }
        }
    }

    /** Runs a command for this mine and redraws the menu. */
    private void perform(String permission, String command) {
        if (!Access.can(player, permission, mineName)) {
            deny();
            return;
        }
        click();
        command(command);
        refresh();
    }

    private void cycleMode(InventoryClickEvent event, RevonMine mine) {
        ResetMode[] modes = ResetMode.values();
        int index = mine.getController().getResetMode().ordinal();
        int next = event.isRightClick()
                ? (index + modes.length - 1) % modes.length
                : (index + 1) % modes.length;
        perform("resetmode", "revonmines resetmode " + mineName + " " + modes[next].name().toLowerCase(Locale.ROOT));
    }

    /** Starts a chat prompt after the permission check; going back (or timing out) reopens this menu. */
    private void ask(String permission, String question, Consumer<String> handler) {
        if (!Access.can(player, permission, mineName)) {
            deny();
            return;
        }
        click();
        ChatPrompt.ask(plugin, player, question, handler, this::reopen);
    }

    private void reopen() {
        new MineGui(plugin, player, mineName).open();
    }

    private void setDelay(String input) {
        int seconds = Fmt.parseSeconds(input);
        if (seconds < 1) {
            say("&cThat is not a valid time. Use something like 30s, 5m or 1h30m.");
        } else {
            command("revonmines timer " + mineName + " " + seconds + " seconds");
        }
        reopen();
    }

    private void setPercentage(String input) {
        Double value = Fmt.parsePercent(input);
        if (value == null) {
            say("&cThat is not a valid percentage. Type a number from 0 to 100.");
        } else {
            command("revonmines resetpercentage " + mineName + " " + Fmt.number(value));
        }
        reopen();
    }

    private void setDisplayName(String input) {
        if (input.isEmpty()) {
            say("&cThe display name cannot be empty.");
        } else {
            command("revonmines displayname " + mineName + " " + input);
        }
        reopen();
    }

    private void rename(String input) {
        if (!NAME.matcher(input).matches()) {
            say("&cInvalid name. Use letters, numbers, - _ . only (max 32).");
            reopen();
            return;
        }
        if (plugin.getMineManager().containsMine(input)) {
            say("&cA mine called &e" + input + " &calready exists.");
            reopen();
            return;
        }
        command("revonmines rename " + mineName + " " + input);
        String shown = plugin.getMineManager().containsMine(input) ? input : mineName;
        new MineGui(plugin, player, shown).open();
    }

    private void confirmDelete() {
        if (!Access.can(player, "delete", mineName)) {
            deny();
            return;
        }
        click();
        later(() -> new ConfirmGui(plugin, player, "&cDelete the mine &e" + mineName + "&c?",
                List.of("&7This removes the mine and its file.", "&7You can restore it with &f/rm undo&7."),
                () -> {
                    command("revonmines delete " + mineName);
                    new MineListGui(plugin, player).open();
                },
                this::reopen).open());
    }

    private static String modeName(ResetMode mode) {
        return Fmt.pretty(mode.name());
    }
}
