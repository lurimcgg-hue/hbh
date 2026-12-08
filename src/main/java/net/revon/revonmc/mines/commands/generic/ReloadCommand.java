package net.revon.revonmc.mines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.utils.message.Message;

public class ReloadCommand extends SubCommand {

    public ReloadCommand(RevonMines plugin) {
        super(plugin, "reload", Message.RELOAD_USAGE, Message.RELOAD_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            plugin.reloadMines();
            Message.RELOAD_SUCCESS.send(sender(ctx));
            return Command.SINGLE_SUCCESS;
        });
    }
}
