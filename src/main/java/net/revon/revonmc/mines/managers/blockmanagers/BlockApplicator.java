package net.revon.revonmc.mines.managers.blockmanagers;

import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public abstract class BlockApplicator {

    private static final long MAX_BLOCK_UPDATES_PER_TICK = 5_000_000L;

    protected JavaPlugin plugin;
    // Filled from the main thread, drained by the (possibly async) applicator task.
    protected Queue<RevonMineRegion> resetQueue = new ConcurrentLinkedQueue<>();

    public BlockApplicator(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public abstract void start();

    public abstract void cancel();

    public void queueForReset(RevonMineRegion region) {
        resetQueue.offer(region);
    }

    protected void handleQueue() {
        long blockUpdates = 0L;

        RevonMineRegion region;
        while ((region = resetQueue.poll()) != null) {
            blockUpdates += region.getVolume();
            region.fill();

            if (blockUpdates > MAX_BLOCK_UPDATES_PER_TICK) break;
        }
    }
}
