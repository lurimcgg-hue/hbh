package net.revon.revonmc.mines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.regions.RegionSelector;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.command.SubCommand;
import net.revon.revonmc.mines.command.argument.MinePathArgument;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import net.revon.revonmc.mines.mine.components.region.impl.SchematicRegion;
import net.revon.revonmc.mines.mine.components.region.impl.SelectionRegion;
import net.revon.revonmc.mines.mine.mines.AdvancedRevonMine;
import net.revon.revonmc.mines.utils.message.Message;
import net.revon.revonmc.mines.utils.undo.UndoManager;
import net.revon.revonmc.mines.utils.worldedit.WorldEditUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * {@code /rm create <mine[:region[:composition]]> [schematic]}: creates whatever part of the path is missing.
 */
public class CreateCommand extends SubCommand {

    private static final String DEFAULT = "default";

    public CreateCommand(RevonMines plugin) {
        super(plugin, "create", Message.CREATE_USAGE, Message.CREATE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(argument("path", new MinePathArgument(plugin))
                .executes(ctx -> create(ctx, null))
                .then(argument("schematic", StringArgumentType.string())
                        .suggests((ctx, builder) -> {
                            String partial = builder.getRemainingLowerCase();
                            schematicFiles().stream()
                                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(partial))
                                    .map(name -> name.chars().allMatch(c -> StringReader.isAllowedInUnquotedString((char) c))
                                            ? name : '"' + name + '"')
                                    .forEach(builder::suggest);
                            return builder.buildFuture();
                        })
                        .executes(ctx -> create(ctx, StringArgumentType.getString(ctx, "schematic")))));
    }

    private List<String> schematicFiles() {
        File[] files = new File(plugin.getMinesFolder(), "schematics").listFiles(File::isFile);
        return files == null ? List.of() : java.util.Arrays.stream(files).map(File::getName).sorted().toList();
    }

    private int create(CommandContext<CommandSourceStack> ctx, @Nullable String schematic) throws CommandSyntaxException {
        CommandSender sender = sender(ctx);
        String[] parts = ctx.getArgument("path", String[].class);
        String mineName = parts[0];
        String regionName = parts.length > 1 ? parts[1] : DEFAULT;
        String compName = parts.length > 2 ? parts[2] : DEFAULT;

        RevonMine mine = plugin.getMineManager().getMine(mineName).orElse(null);
        if (mine == null) {
            if (!canUse(sender, mineName))
                throw fail(sender, Message.NO_PERMISSION);
            mine = new AdvancedRevonMine(plugin, mineName);
            mine.getRegionManager().add(createRegion(ctx, regionName, compName, schematic));
            UndoManager.recordCreation(sender, mineName);
            plugin.getMineManager().registerMine(mine);
            save(sender, mine);
            Message.CREATE_SUCCESS.send(sender, mineName);
            return Command.SINGLE_SUCCESS;
        }

        if (!canUse(sender, mineName))
            throw fail(sender, Message.NO_PERMISSION);
        if (parts.length < 2)
            throw fail(sender, Message.CREATE_MINE_EXISTS, mineName);

        RevonMineRegion region = mine.getRegionManager().get(regionName).orElse(null);
        if (region == null) {
            RevonMineRegion created = createRegion(ctx, regionName, compName, schematic);
            UndoManager.record(sender, List.of(mine), "create region " + regionName);
            mine.getRegionManager().add(created);
            save(sender, mine);
            Message.CREATE_REGION_SUCCESS.send(sender, regionName, mineName);
            return Command.SINGLE_SUCCESS;
        }

        if (parts.length < 3)
            throw fail(sender, Message.CREATE_REGION_EXISTS, regionName);
        if (region.getCompositionManager().contains(compName))
            throw fail(sender, Message.CREATE_COMPOSITION_EXISTS, compName);

        UndoManager.record(sender, List.of(mine), "create composition " + compName);
        region.getCompositionManager().add(new RevonMineComposition(compName));
        save(sender, mine);
        Message.CREATE_COMPOSITION_SUCCESS.send(sender, compName, regionName, mineName);
        return Command.SINGLE_SUCCESS;
    }

    /** A region from the player's WorldEdit selection, or from a schematic pasted at the selection. */
    private RevonMineRegion createRegion(CommandContext<CommandSourceStack> ctx, String regionName, String compName,
            @Nullable String schematic) throws CommandSyntaxException {
        Player player = player(ctx);
        RegionSelector selector = WorldEditUtils.getSelector(player);

        RevonMineRegion region;
        try {
            region = schematic == null
                    ? new SelectionRegion(regionName, selector)
                    : new SchematicRegion(regionName, schematic, selector);
        } catch (IncompleteRegionException e) {
            throw fail(player, Message.CREATE_INCOMPLETE_REGION);
        } catch (IllegalArgumentException e) {
            throw fail(player, Message.CREATE_INVALID_SCHEMATIC, schematic);
        }
        region.getCompositionManager().add(new RevonMineComposition(compName));
        return region;
    }

    private void save(CommandSender sender, RevonMine mine) {
        try {
            plugin.getMineManager().saveMine(mine);
        } catch (IOException e) {
            Message.MINE_SAVE_EXCEPTION.send(sender, mine.getName());
        }
    }
}
