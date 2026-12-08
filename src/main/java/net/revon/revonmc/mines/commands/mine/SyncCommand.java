package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm sync}: reloads the mines from their files. */
public class SyncCommand extends SubCommand {

    public SyncCommand(RevonMines plugin) {
        super(plugin, "sync", Message.SYNC_USAGE, Message.SYNC_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            plugin.getMineManager().loadMinesFromFolder(plugin.getMineManager().getMinesPath());
            Message.SYNC_SUCCESS.send(sender(ctx));
            return Command.SINGLE_SUCCESS;
        });
    }
}
