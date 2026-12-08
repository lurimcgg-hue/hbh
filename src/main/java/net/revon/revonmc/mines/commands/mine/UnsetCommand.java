package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.Flag;
import net.revon.revonmc.mines.api.mine.PropertyHolder;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.ChoiceArgument;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm unset <target> <flag>}: clears a flag so it inherits from the parent again. */
public class UnsetCommand extends SubCommand {

    public UnsetCommand(RevonMines plugin) {
        super(plugin, "unset", Message.UNSET_USAGE, Message.UNSET_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.COMPOSITION)
                .then(argument("flag", ChoiceArgument.of(Flag.VALUES, Flag::getName, Message.UNSET_UNKNOWN_FLAG))
                        .executes(ctx -> {
                            Flag<?> flag = ctx.getArgument("flag", Flag.class);
                            return forEachTarget(ctx, (sender, target) -> {
                                ((PropertyHolder) target.getTarget()).setFlag(flag, null);
                                Message.UNSET_SUCCESS.send(sender, flag.getName(), target.toPath());
                                return Outcome.CHANGED;
                            });
                        })));
    }
}
