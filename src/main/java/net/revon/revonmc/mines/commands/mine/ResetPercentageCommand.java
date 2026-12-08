package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm resetpercentage <mine> <0-100>} */
public class ResetPercentageCommand extends SubCommand {

    public ResetPercentageCommand(RevonMines plugin) {
        super(plugin, "resetpercentage", Message.RESETPERCENTAGE_USAGE, Message.RESETPERCENTAGE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.MINE)
                .then(argument("percentage", DoubleArgumentType.doubleArg(0, 100)).executes(ctx -> {
                    double percentage = DoubleArgumentType.getDouble(ctx, "percentage");
                    return forEachTarget(ctx, (sender, target) -> {
                        target.getMine().getController().setResetPercentage(percentage);
                        Message.RESETPERCENTAGE_SUCCESS.send(sender, target.getMine().getName(), percentage);
                        return Outcome.CHANGED;
                    });
                })));
    }
}
