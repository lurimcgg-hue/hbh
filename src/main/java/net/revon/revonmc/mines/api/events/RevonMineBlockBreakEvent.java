package net.revon.revonmc.mines.api.events;

import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.mine.components.composition.RevonMineBlock;
import net.revon.revonmc.mines.mine.components.composition.RevonMineComposition;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

public class RevonMineBlockBreakEvent extends Event implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private boolean isCancelled;

    private final RevonMine cataMine;
    private final RevonMineRegion cataMineRegion;
    private final RevonMineComposition cataMineComposition;
    private final RevonMineBlock cataMineBlock;

    private final BlockBreakEvent blockBreakEvent;

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public RevonMineBlockBreakEvent(RevonMine cataMine, RevonMineRegion cataMineRegion, RevonMineComposition cataMineComposition, RevonMineBlock cataMineBlock, BlockBreakEvent blockBreakEvent) {
        this.cataMine = cataMine;
        this.cataMineRegion = cataMineRegion;
        this.cataMineComposition = cataMineComposition;
        this.cataMineBlock = cataMineBlock;
        this.blockBreakEvent = blockBreakEvent;
    }

    public RevonMine getRevonMine() {
        return cataMine;
    }

    public RevonMineRegion getRevonMineRegion() {
        return cataMineRegion;
    }

    public RevonMineComposition getRevonMineComposition() {
        return cataMineComposition;
    }

    public RevonMineBlock getRevonMineBlock() {
        return cataMineBlock;
    }

    public BlockBreakEvent getBlockBreakEvent() {
        return blockBreakEvent;
    }

    @Override
    public boolean isCancelled() {
        return isCancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.isCancelled = cancel;
    }
}
