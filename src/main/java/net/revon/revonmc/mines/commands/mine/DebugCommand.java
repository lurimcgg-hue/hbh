package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

public class DebugCommand extends SubCommand {

    public DebugCommand(RevonMines plugin) {
        super(plugin, "debug", Message.DEBUG_USAGE, Message.DEBUG_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.MINE).executes(ctx -> forEachTarget(ctx, false, (sender, target) -> {
            sender.sendMessage(target.getMine().toString());
            return Outcome.UNCHANGED;
        })));
    }
}
