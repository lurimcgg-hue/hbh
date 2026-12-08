package net.revon.revonmc.mines.gui.impl;

import org.bukkit.entity.Player;

/** Same permission rule as the {@code /rm} commands: {@code revonmines.<action>} or {@code revonmines.<action>.<mine>}. */
public final class Access {

    private Access() {
    }

    public static boolean can(Player player, String action, String mineName) {
        return player.hasPermission("revonmines." + action) || player.hasPermission("revonmines." + action + "." + mineName);
    }
}
