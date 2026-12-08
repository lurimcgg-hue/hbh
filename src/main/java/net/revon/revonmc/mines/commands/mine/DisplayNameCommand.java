package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm displayname <mine> <display name...>} */
public class DisplayNameCommand extends SubCommand {

    public DisplayNameCommand(RevonMines plugin) {
        super(plugin, "displayname", Message.DISPLAYNAME_USAGE, Message.DISPLAYNAME_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.MINE).then(argument("name", StringArgumentType.greedyString()).executes(ctx -> {
            String displayName = StringArgumentType.getString(ctx, "name");
            return forEachTarget(ctx, (sender, target) -> {
                String oldDisplayName = target.getMine().getDisplayName();
                target.getMine().setDisplayName(displayName);
                Message.DISPLAYNAME_SUCCESS.send(sender, oldDisplayName, displayName);
                return Outcome.CHANGED;
            });
        })));
    }
}
