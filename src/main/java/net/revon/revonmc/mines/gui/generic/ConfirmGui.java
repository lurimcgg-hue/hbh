package net.revon.revonmc.mines.gui.generic;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.gui.impl.BaseGui;
import net.revon.revonmc.mines.gui.impl.Items;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import java.util.List;

/** "Are you sure?" for destructive actions. The callbacks run on the tick after the click. */
public class ConfirmGui extends BaseGui {

    private static final int CONFIRM = 11;
    private static final int INFO = 13;
    private static final int CANCEL = 15;

    private final String question;
    private final List<String> details;
    private final Runnable onConfirm;
    private final Runnable onCancel;

    public ConfirmGui(RevonMines plugin, Player player, String question, List<String> details, Runnable onConfirm,
            Runnable onCancel) {
        super(plugin, player);
        this.question = question;
        this.details = details;
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
    }

    @Override
    protected String title() {
        return "&6ʀᴇᴠᴏɴᴍɪɴᴇꜱ &8» &cConfirm";
    }

    @Override
    protected int rows() {
        return 3;
    }

    @Override
    protected void render(Inventory inv) {
        inv.setItem(INFO, Items.make(Material.PAPER, question, details));
        inv.setItem(CONFIRM, Items.make(Material.LIME_CONCRETE, "&aYes, do it"));
        inv.setItem(CANCEL, Items.make(Material.RED_CONCRETE, "&cNo, go back"));
        Items.fillEmpty(inv, Items.filler());
    }

    @Override
    protected void onClick(InventoryClickEvent event, int slot) {
        if (slot == CONFIRM) {
            click();
            later(onConfirm);
        } else if (slot == CANCEL) {
            click();
            later(onCancel);
        }
    }
}
