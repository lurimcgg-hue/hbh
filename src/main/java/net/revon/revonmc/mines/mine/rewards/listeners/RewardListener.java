package net.revon.revonmc.mines.mine.rewards.listeners;

import com.sk89q.worldedit.world.block.BaseBlock;
import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.api.rewards.Reward;
import net.revon.revonmc.mines.api.rewards.RewardContext;
import net.revon.revonmc.mines.mine.components.composition.RevonMineBlock;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import net.revon.revonmc.mines.utils.worldedit.BaseBlockParser;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.*;

public class RewardListener implements Listener {

    private final RevonMines plugin;

    public RewardListener(RevonMines plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Optional<RevonMine> mineOpt = plugin.getMineManager().getMineAtLocation(event.getBlock().getLocation());
        if (!mineOpt.isPresent()) return;

        RevonMine mine = mineOpt.get();
        Optional<RevonMineRegion> regionOpt = plugin.getMineManager().getRegionAtLocation(mine, event.getBlock().getLocation());
        if (!regionOpt.isPresent()) return;

        RevonMineRegion region = regionOpt.get();
        Optional<RevonMineComposition> compOpt = region.getCompositionManager().getCurrent();
        if (!compOpt.isPresent()) return;

        RevonMineComposition composition = compOpt.get();

        // Find matching block type
        RevonMineBlock matchedBlock = null;
        try {
            BaseBlock baseBlockBroken = BaseBlockParser.parse(event.getBlock().getType().name());
            for (RevonMineBlock mb : composition.getBlocks()) {
                if (mb.getBaseBlock() != null && mb.getBaseBlock().equals(baseBlockBroken)) {
                    matchedBlock = mb;
                    break;
                }
            }
        } catch (Exception ignored) {}

        // 1. Gather & Override system
        RewardContext context = new RewardContext("BLOCK_BREAK")
                .setPlayer(event.getPlayer())
                .setLocation(event.getBlock().getLocation())
                .setMine(mine)
                .setRegion(region)
                .setComposition(composition)
                .setBlock(matchedBlock);

        // Collect all rewards from the 4 scopes
        List<Reward> collected = new ArrayList<>();
        if (matchedBlock != null) collected.addAll(matchedBlock.getRewards());
        collected.addAll(composition.getRewards());
        collected.addAll(region.getRewards());
        collected.addAll(mine.getRewards());

        Set<String> suppressedGroups = new HashSet<>();

        // 2. Evaluate
        for (Reward reward : collected) {
            // Check if group is suppressed by a smaller scoped reward
            if (reward.getGroup() != null && suppressedGroups.contains(reward.getGroup())) {
                continue;
            }

            if (reward.canTrigger(context)) {
                suppressedGroups.addAll(reward.getOverrides());
                reward.execute(context);
            }
        }
    }
}
