package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.Flag;
import net.revon.revonmc.mines.api.mine.PropertyHolder;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm start <target>}: clears the stopped flag. */
public class StartCommand extends SubCommand {

    public StartCommand(RevonMines plugin) {
        super(plugin, "start", Message.START_USAGE, Message.START_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.COMPOSITION).executes(ctx -> forEachTarget(ctx, (sender, target) -> {
            ((PropertyHolder) target.getTarget()).setFlag(Flag.STOPPED, false);
            Message.START_SUCCESS.send(sender, target.toPath());
            return Outcome.CHANGED;
        })));
    }
}
