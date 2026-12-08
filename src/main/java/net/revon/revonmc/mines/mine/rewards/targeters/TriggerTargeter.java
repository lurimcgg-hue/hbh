package net.revon.revonmc.mines.mine.rewards.targeters;

import net.revon.revonmc.mines.api.rewards.RewardContext;
import net.revon.revonmc.mines.api.rewards.Targeter;
import org.bukkit.entity.Entity;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class TriggerTargeter implements Targeter {
    @Override
    public Collection<Entity> getTargets(RewardContext context, Map<String, String> args) {
        if (context.getPlayer() != null) {
            return Collections.singletonList(context.getPlayer());
        }
        return Collections.emptyList();
    }
}
