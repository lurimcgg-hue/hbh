package net.revon.revonmc.mines.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.commands.generic.ConfirmCommand;
import net.revon.revonmc.mines.commands.generic.HelpCommand;
import net.revon.revonmc.mines.commands.generic.ListCommand;
import net.revon.revonmc.mines.commands.generic.RedoCommand;
import net.revon.revonmc.mines.commands.generic.ReloadCommand;
import net.revon.revonmc.mines.commands.generic.RewardDebugCommand;
import net.revon.revonmc.mines.commands.generic.UndoCommand;
import net.revon.revonmc.mines.commands.mine.*;

import java.util.List;

/**
 * The {@code /revonmines} (alias {@code /rm}) root command. Register new subcommands in the list below.
 */
public final class MinesCommand {

    private static final List<String> ALIASES = List.of("rm");

    private final HelpCommand help;
    private final List<SubCommand> subCommands;

    public MinesCommand(RevonMines plugin) {
        this.help = new HelpCommand(plugin, this);
        this.subCommands = List.of(
                help,
                new ListCommand(plugin),
                new ReloadCommand(plugin),
                new ConfirmCommand(plugin),
                new UndoCommand(plugin),
                new RedoCommand(plugin),
                new RewardDebugCommand(plugin),
                new CreateCommand(plugin),
                new DeleteCommand(plugin),
                new RenameCommand(plugin),
                new DisplayNameCommand(plugin),
                new RedefineCommand(plugin),
                new SetCommand(plugin),
                new UnsetCommand(plugin),
                new ResetCommand(plugin),
                new ResetModeCommand(plugin),
                new ResetPercentageCommand(plugin),
                new TimerCommand(plugin),
                new StartCommand(plugin),
                new StopCommand(plugin),
                new StartTasksCommand(plugin),
                new StopTasksCommand(plugin),
                new SetTeleportCommand(plugin),
                new SetResetTeleportCommand(plugin),
                new TeleportCommand(plugin),
                new TeleportPlayersCommand(plugin),
                new GuiCommand(plugin),
                new SyncCommand(plugin),
                new DebugCommand(plugin));
    }

    public void register(Commands registrar) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("revonmines")
                .executes(ctx -> {
                    help.show(ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                });
        subCommands.forEach(sub -> sub.createNodes().forEach(root::then));
        registrar.register(root.build(), "RevonMines command", ALIASES);
    }

    public List<SubCommand> getSubCommands() {
        return subCommands;
    }
}
