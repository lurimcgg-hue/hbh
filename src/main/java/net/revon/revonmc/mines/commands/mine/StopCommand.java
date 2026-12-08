package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.Flag;
import net.revon.revonmc.mines.api.mine.PropertyHolder;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm stop <target>}: sets the stopped flag. */
public class StopCommand extends SubCommand {

    public StopCommand(RevonMines plugin) {
        super(plugin, "stop", Message.STOP_USAGE, Message.STOP_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.COMPOSITION).executes(ctx -> forEachTarget(ctx, (sender, target) -> {
            ((PropertyHolder) target.getTarget()).setFlag(Flag.STOPPED, true);
            Message.STOP_SUCCESS.send(sender, target.toPath());
            return Outcome.CHANGED;
        })));
    }
}
