package net.revon.revonmc.mines.gui.impl;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.utils.message.Messages;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Asks a player for a value in chat ("type the new delay"). The next chat message of that player is eaten by
 * {@link GuiListener} and handed to the callback on the main thread. {@code cancel} or 60 seconds of silence
 * calls {@code onCancel} instead.
 */
public final class ChatPrompt {

    private static final long TIMEOUT_TICKS = 20L * 60;
    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    private record Pending(Consumer<String> onInput, Runnable onCancel, BukkitTask timeout) {
    }

    private ChatPrompt() {
    }

    public static void ask(RevonMines plugin, Player player, String question, Consumer<String> onInput,
            Runnable onCancel) {
        UUID id = player.getUniqueId();
        clear(id);

        BukkitTask timeout = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Pending expired = PENDING.remove(id);
            if (expired != null) {
                player.sendMessage(Messages.prefix("&cTimed out."));
                expired.onCancel().run();
            }
        }, TIMEOUT_TICKS);
        PENDING.put(id, new Pending(onInput, onCancel, timeout));

        // Next tick: the prompt is usually started from inside a click event.
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.closeInventory();
            player.sendMessage(Messages.prefix(question));
            player.sendMessage(Messages.prefix("&7Type &ccancel &7to go back."));
        });
    }

    public static boolean isWaiting(UUID id) {
        return PENDING.containsKey(id);
    }

    /**
     * Called for every chat message (possibly off the main thread).
     *
     * @return true when the message was the answer and must not reach the chat
     */
    public static boolean handle(RevonMines plugin, Player player, String message) {
        Pending pending = PENDING.remove(player.getUniqueId());
        if (pending == null) {
            return false;
        }
        pending.timeout().cancel();
        String text = message.trim();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (text.equalsIgnoreCase("cancel")) {
                pending.onCancel().run();
            } else {
                pending.onInput().accept(text);
            }
        });
        return true;
    }

    public static void clear(UUID id) {
        Pending pending = PENDING.remove(id);
        if (pending != null) {
            pending.timeout().cancel();
        }
    }

    public static void clearAll() {
        PENDING.keySet().forEach(ChatPrompt::clear);
    }
}
