package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.gui.generic.MineGui;
import net.revon.revonmc.mines.gui.generic.MineListGui;
import net.revon.revonmc.mines.utils.message.Message;
import org.bukkit.entity.Player;

/** {@code /rm gui [mine]}: the mine list, or the menu of one mine. */
public class GuiCommand extends SubCommand {

    public GuiCommand(RevonMines plugin) {
        super(plugin, "gui", Message.GUI_USAGE, Message.GUI_DESCRIPTION, "menu");
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            new MineListGui(plugin, player(ctx)).open();
            return Command.SINGLE_SUCCESS;
        }).then(singleMine().executes(ctx -> forEachTarget(ctx, false, (sender, target) -> {
            if (!(sender instanceof Player player))
                throw fail(sender, Message.ONLY_PLAYERS);
            new MineGui(plugin, player, target.getMine().getName()).open();
            return Outcome.UNCHANGED;
        })));
    }
}
