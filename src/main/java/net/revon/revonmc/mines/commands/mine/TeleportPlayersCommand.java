package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.Flag;
import net.revon.revonmc.mines.api.mine.PropertyHolder;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

/** {@code /rm teleportplayers <target> <true|false>}: whether players inside are teleported out on reset. */
public class TeleportPlayersCommand extends SubCommand {

    public TeleportPlayersCommand(RevonMines plugin) {
        super(plugin, "teleportplayers", Message.TELEPORTPLAYERS_USAGE, Message.TELEPORTPLAYERS_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.COMPOSITION)
                .then(argument("enabled", BoolArgumentType.bool()).executes(ctx -> {
                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                    return forEachTarget(ctx, (sender, target) -> {
                        ((PropertyHolder) target.getTarget()).setFlag(Flag.TELEPORT_PLAYERS, enabled);
                        Message.TELEPORTPLAYERS_SUCCESS.send(sender, enabled, target.toPath());
                        return Outcome.CHANGED;
                    });
                })));
    }
}
