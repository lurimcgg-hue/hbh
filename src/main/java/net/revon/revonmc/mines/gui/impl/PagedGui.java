package net.revon.revonmc.mines.gui.impl;

import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * A 6-row menu with 45 entries per page. The bottom row holds: previous page (45), back (49), page number
 * (50), next page (53); subclasses may use slots 46-48 and 51-52 for extra buttons.
 */
public abstract class PagedGui<T> extends BaseGui {

    protected static final int PER_PAGE = 45;
    protected static final int PREVIOUS = 45;
    protected static final int BACK = 49;
    protected static final int PAGE_INFO = 50;
    protected static final int NEXT = 53;

    private int page;
    private List<T> shown = List.of();

    protected PagedGui(net.revon.revonmc.mines.RevonMines plugin, org.bukkit.entity.Player player) {
        super(plugin, player);
    }

    /** Everything to list, in display order. Called on every render. */
    protected abstract List<T> entries();

    protected abstract ItemStack icon(T entry);

    protected abstract void onEntry(InventoryClickEvent event, T entry);

    /** The back button (slot 49). */
    protected abstract ItemStack backItem();

    protected abstract void onBack();

    /** Extra buttons in the free footer slots. */
    protected void renderFooter(Inventory inv) {
    }

    /** A click on a footer slot that this class does not handle itself. */
    protected void onFooter(InventoryClickEvent event, int slot) {
    }

    @Override
    protected int rows() {
        return 6;
    }

    @Override
    protected void render(Inventory inv) {
        List<T> all = entries();
        int pages = Math.max(1, (all.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.max(0, Math.min(page, pages - 1));

        int from = page * PER_PAGE;
        int to = Math.min(all.size(), from + PER_PAGE);
        shown = List.copyOf(all.subList(from, to));
        for (int i = 0; i < shown.size(); i++) {
            inv.setItem(i, icon(shown.get(i)));
        }

        if (page > 0) {
            inv.setItem(PREVIOUS, Items.make(Material.ARROW, "&ePrevious page", "&7Page " + page + "/" + pages));
        }
        if (page < pages - 1) {
            inv.setItem(NEXT, Items.make(Material.ARROW, "&eNext page", "&7Page " + (page + 2) + "/" + pages));
        }
        inv.setItem(BACK, backItem());
        inv.setItem(PAGE_INFO, Items.make(Material.PAPER, "&7Page &f" + (page + 1) + "&7/&f" + pages,
                "&7" + all.size() + " entries"));
        renderFooter(inv);

        for (int slot = PER_PAGE; slot < rows() * 9; slot++) {
            if (inv.getItem(slot) == null) {
                inv.setItem(slot, Items.filler());
            }
        }
    }

    @Override
    protected void onClick(InventoryClickEvent event, int slot) {
        if (slot < 0) {
            return;
        }
        if (slot < PER_PAGE) {
            if (slot < shown.size()) {
                click();
                onEntry(event, shown.get(slot));
            }
            return;
        }
        switch (slot) {
            case PREVIOUS -> {
                if (page > 0) {
                    page--;
                    click();
                    refresh();
                }
            }
            case NEXT -> {
                page++;
                click();
                refresh();
            }
            case BACK -> {
                click();
                onBack();
            }
            default -> onFooter(event, slot);
        }
    }
}
