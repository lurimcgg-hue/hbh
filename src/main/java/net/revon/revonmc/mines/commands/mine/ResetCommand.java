package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm reset <mine[:region]>} */
public class ResetCommand extends SubCommand {

    public ResetCommand(RevonMines plugin) {
        super(plugin, "reset", Message.RESET_USAGE, Message.RESET_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.REGION).executes(ctx -> forEachTarget(ctx, false, (sender, target) -> {
            if (target.getRegion() != null) {
                plugin.getMineManager().resetRegion(target.getRegion());
            } else {
                target.getMine().reset(plugin);
            }
            Message.RESET_SUCCESS.send(sender, target.toPath());
            return Outcome.UNCHANGED;
        })));
    }
}
