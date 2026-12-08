package net.revon.revonmc.mines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.utils.message.Message;
import net.revon.revonmc.mines.utils.message.Messages;

public class ListCommand extends SubCommand {

    public ListCommand(RevonMines plugin) {
        super(plugin, "list", Message.LIST_USAGE, Message.LIST_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            Message.LIST_MINES_HEADER.send(sender(ctx));
            Messages.sendColorized(sender(ctx), "&a" + String.join("&d, &a", plugin.getMineManager().getMineList()));
            return Command.SINGLE_SUCCESS;
        });
    }
}
