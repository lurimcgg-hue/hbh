package net.revon.revonmc.mines.gui.impl;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.revon.revonmc.mines.RevonMines;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;

/** Routes clicks to the open {@link BaseGui} and feeds {@link ChatPrompt}. Menu items can never be taken. */
public class GuiListener implements Listener {

    private final RevonMines plugin;

    public GuiListener(RevonMines plugin) {
        this.plugin = plugin;
    }

    private static BaseGui guiOf(Inventory inventory) {
        return inventory != null && inventory.getHolder(false) instanceof BaseGui gui ? gui : null;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        BaseGui gui = guiOf(event.getView().getTopInventory());
        if (gui == null) {
            return;
        }
        // Whatever is clicked (also shift-click from the player's inventory), nothing may move.
        event.setCancelled(true);
        if (event.getClickedInventory() == null || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player clicker) || !clicker.equals(gui.getPlayer())) {
            return;
        }
        try {
            gui.handleClick(event);
        } catch (RuntimeException ex) {
            plugin.getLogger().log(java.util.logging.Level.WARNING, "RevonMines menu click failed", ex);
            clicker.closeInventory();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (guiOf(event.getView().getTopInventory()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        if (!ChatPrompt.isWaiting(event.getPlayer().getUniqueId())) {
            return;
        }
        String message = PlainTextComponentSerializer.plainText().serialize(event.originalMessage());
        if (ChatPrompt.handle(plugin, event.getPlayer(), message)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        ChatPrompt.clear(event.getPlayer().getUniqueId());
    }
}
