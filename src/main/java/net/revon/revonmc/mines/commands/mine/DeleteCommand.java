package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MineTargetArgument.Depth;
import net.revon.revonmc.mines.utils.message.Message;

import java.io.IOException;

/** {@code /rm delete <target>}: deletes a mine, a region or a composition. */
public class DeleteCommand extends SubCommand {

    public DeleteCommand(RevonMines plugin) {
        super(plugin, "delete", Message.DELETE_USAGE, Message.DELETE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Depth.COMPOSITION).executes(ctx -> forEachTarget(ctx, (sender, target) -> {
            if (target.getComposition() != null) {
                target.getRegion().getCompositionManager().remove(target.getComposition());
                Message.DELETE_SUCCESS.send(sender, target.toPath());
                return Outcome.CHANGED;
            }
            if (target.getRegion() != null) {
                target.getMine().getRegionManager().remove(target.getRegion());
                Message.DELETE_SUCCESS.send(sender, target.toPath());
                return Outcome.CHANGED;
            }
            try {
                plugin.getMineManager().deleteMine(target.getMine());
            } catch (IOException e) {
                throw fail(sender, Message.DELETE_EXCEPTION);
            }
            Message.DELETE_SUCCESS.send(sender, target.toPath());
            return Outcome.PERSISTED;
        })));
    }
}
