package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.ChoiceArgument;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.mine.components.manager.controller.RevonMineController.ResetMode;
import net.revon.revonmc.mines.utils.message.Message;

import java.util.Locale;

/** {@code /rm resetmode <mine> <time|percentage|time_percentage>} */
public class ResetModeCommand extends SubCommand {

    public ResetModeCommand(RevonMines plugin) {
        super(plugin, "resetmode", Message.RESETMODE_USAGE, Message.RESETMODE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.MINE)
                .then(argument("mode", ChoiceArgument.ofEnum(ResetMode.class, Message.RESETMODE_INVALID))
                        .executes(ctx -> {
                            ResetMode mode = ctx.getArgument("mode", ResetMode.class);
                            return forEachTarget(ctx, (sender, target) -> {
                                target.getMine().getController().setResetMode(mode);
                                Message.RESETMODE_SUCCESS.send(sender, target.getMine().getName(),
                                        mode.name().toLowerCase(Locale.ROOT));
                                return Outcome.CHANGED;
                            });
                        })));
    }
}
