package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.utils.message.Message;

public class StartTasksCommand extends SubCommand {

    public StartTasksCommand(RevonMines plugin) {
        super(plugin, "starttasks", Message.STARTTASKS_USAGE, Message.STARTTASKS_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            plugin.getMineManager().start();
            Message.STARTTASKS_SUCCESS.send(sender(ctx));
            return Command.SINGLE_SUCCESS;
        });
    }
}
