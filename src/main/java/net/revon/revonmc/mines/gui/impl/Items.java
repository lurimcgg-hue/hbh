package net.revon.revonmc.mines.gui.impl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.revon.revonmc.Text;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

/** Builds the icons of the menus. Texts use {@code &} color codes. */
public final class Items {

    private Items() {
    }

    public static ItemStack make(Material material, String name, String... lore) {
        return make(material, name, List.of(lore));
    }

    public static ItemStack make(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(Icons.safe(material, Material.PAPER));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(plain(name));
            if (!lore.isEmpty()) {
                meta.lore(lore.stream().map(Items::plain).toList());
            }
            meta.addItemFlags(ItemFlag.values());
            item.setItemMeta(meta);
        }
        return item;
    }

    /** The grey pane that fills empty slots. */
    public static ItemStack filler() {
        return make(Material.GRAY_STAINED_GLASS_PANE, " ");
    }

    public static void fillEmpty(Inventory inventory, ItemStack item) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (inventory.getItem(slot) == null) {
                inventory.setItem(slot, item.clone());
            }
        }
    }

    /** Text without the default italic of item names and lore. */
    private static Component plain(String legacy) {
        return Text.color(legacy).decoration(TextDecoration.ITALIC, false);
    }
}
