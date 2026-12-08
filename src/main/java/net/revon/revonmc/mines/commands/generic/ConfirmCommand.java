package net.revon.revonmc.mines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.managers.ConfirmationManager;
import net.revon.revonmc.mines.utils.message.Message;

public class ConfirmCommand extends SubCommand {

    public ConfirmCommand(RevonMines plugin) {
        super(plugin, "confirm", Message.CONFIRM_USAGE, Message.CONFIRM_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            if (!ConfirmationManager.confirm(sender(ctx)))
                throw fail(sender(ctx), Message.NO_PENDING_CONFIRMATION);
            return Command.SINGLE_SUCCESS;
        });
    }
}
