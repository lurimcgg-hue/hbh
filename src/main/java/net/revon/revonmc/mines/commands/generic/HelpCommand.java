package net.revon.revonmc.mines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.command.MinesCommand;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.utils.message.Message;
import net.revon.revonmc.mines.utils.message.Messages;
import org.bukkit.command.CommandSender;

public class HelpCommand extends SubCommand {

    private final MinesCommand root;

    public HelpCommand(RevonMines plugin, MinesCommand root) {
        super(plugin, "help", Message.HELP_USAGE, Message.HELP_DESCRIPTION);
        this.root = root;
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            show(sender(ctx));
            return Command.SINGLE_SUCCESS;
        });
    }

    /** Lists the commands the sender can use, or just the version banner without help permission. */
    public void show(CommandSender sender) {
        String version = plugin.getPluginMeta().getVersion();
        if (!hasAccess(sender)) {
            String versionString = "&7Running version &a" + version;
            String mineString = " ".repeat((versionString.length() - 11) / 2) + "&6&lRevonMines";
            sender.sendMessage("");
            Messages.sendColorized(sender, mineString);
            Messages.sendColorized(sender, versionString);
            sender.sendMessage("");
            return;
        }

        StringBuilder sb = new StringBuilder(Message.HELP_HEADER.format(sender, version));
        for (SubCommand command : root.getSubCommands()) {
            if (command.getUsage() == null || !command.hasAccess(sender))
                continue;
            sb.append("\n&7&l- &6").append(command.getUsage().format(sender));
        }
        Messages.sendColorized(sender, sb.toString());
    }
}
