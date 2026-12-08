package net.revon.revonmc.mines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.utils.message.Message;
import net.revon.revonmc.mines.utils.undo.UndoManager;

public class RedoCommand extends SubCommand {

    public RedoCommand(RevonMines plugin) {
        super(plugin, "redo", Message.REDO_USAGE, Message.REDO_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            UndoManager.Result result = UndoManager.redoLast(sender(ctx), plugin);
            if (result == null)
                throw fail(sender(ctx), Message.REDO_EMPTY);
            Message.REDO_SUCCESS.send(sender(ctx), result.restored());
            Message.REDO_FOOTER.send(sender(ctx), result.description());
            return Command.SINGLE_SUCCESS;
        });
    }
}
