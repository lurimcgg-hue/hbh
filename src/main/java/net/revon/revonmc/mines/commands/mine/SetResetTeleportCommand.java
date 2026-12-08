package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.Flag;
import net.revon.revonmc.mines.api.mine.PropertyHolder;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;
import org.bukkit.Location;

/** {@code /rm setresetteleport <target>}: where players inside are sent on reset. */
public class SetResetTeleportCommand extends SubCommand {

    public SetResetTeleportCommand(RevonMines plugin) {
        super(plugin, "setresetteleport", Message.SETRESETTELEPORT_USAGE, Message.SETRESETTELEPORT_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.COMPOSITION).executes(ctx -> {
            Location location = player(ctx).getLocation();
            return forEachTarget(ctx, (sender, target) -> {
                ((PropertyHolder) target.getTarget()).setFlag(Flag.RESET_TELEPORT_LOCATION, location);
                Message.SETRESETTELEPORT_SUCCESS.send(sender, target.toPath());
                return Outcome.CHANGED;
            });
        }));
    }
}
