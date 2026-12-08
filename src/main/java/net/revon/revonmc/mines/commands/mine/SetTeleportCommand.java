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

/** {@code /rm setteleport <target>}: sets the teleport location to the player's position. */
public class SetTeleportCommand extends SubCommand {

    public SetTeleportCommand(RevonMines plugin) {
        super(plugin, "setteleport", Message.SETTELEPORT_USAGE, Message.SETTELEPORT_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.COMPOSITION).executes(ctx -> {
            Location location = player(ctx).getLocation();
            return forEachTarget(ctx, (sender, target) -> {
                ((PropertyHolder) target.getTarget()).setFlag(Flag.TELEPORT_LOCATION, location);
                Message.SETTELEPORT_SUCCESS.send(sender, target.toPath());
                return Outcome.CHANGED;
            });
        }));
    }
}
