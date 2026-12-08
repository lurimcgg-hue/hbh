package net.revon.revonmc.mines.gui.impl;

import net.revon.revonmc.Text;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.utils.message.Message;
import net.revon.revonmc.mines.utils.message.Messages;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A chest menu of one player. The menu is its own {@link InventoryHolder}, so {@link GuiListener} recognises
 * clicks in it. Menus keep only the NAME of the mine they show and look it up on every render, so they stay
 * correct after {@code /rm undo}, rename or delete.
 * <p>
 * Everything a menu changes goes through the normal {@code /revonmines} commands where one exists, so
 * permissions, undo history and saving behave exactly as when typing the command.
 */
public abstract class BaseGui implements InventoryHolder {

    protected final RevonMines plugin;
    protected final Player player;
    private Inventory inventory;

    protected BaseGui(RevonMines plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    /** Title with {@code &} color codes. */
    protected abstract String title();

    protected abstract int rows();

    /** Fills {@code inv}; called on open and on every refresh. */
    protected abstract void render(Inventory inv);

    /** A click in the top inventory of this menu. The event is already cancelled. */
    protected abstract void onClick(InventoryClickEvent event, int slot);

    public final void open() {
        inventory = Bukkit.createInventory(this, rows() * 9, Text.color(title()));
        render(inventory);
        player.openInventory(inventory);
    }

    /** Redraws the open menu in place. */
    public final void refresh() {
        if (inventory == null) {
            return;
        }
        inventory.clear();
        render(inventory);
    }

    @NotNull
    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public final Player getPlayer() {
        return player;
    }

    final void handleClick(InventoryClickEvent event) {
        onClick(event, event.getRawSlot());
    }

    // ---- helpers for the menus ----

    protected final @Nullable RevonMine mine(String name) {
        var manager = plugin.getMineManager();
        return manager == null ? null : manager.getMine(name).orElse(null);
    }

    /** Runs {@code action} on the next tick: menus must not open other menus from inside a click event. */
    protected final void later(Runnable action) {
        Bukkit.getScheduler().runTask(plugin, action);
    }

    protected final void say(String message) {
        player.sendMessage(Messages.prefix(message));
    }

    protected final void deny() {
        Message.NO_PERMISSION.send(player);
    }

    protected final void click() {
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.6f, 1.0f);
    }

    /** Runs a command as the player (so it checks the player's own permissions). */
    protected final void command(String command) {
        player.performCommand(command);
    }
}
