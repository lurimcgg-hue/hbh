package net.revon.revonmc.mines.mine.components.composition;

import com.sk89q.worldedit.extension.input.InputParseException;
import com.sk89q.worldedit.world.block.BaseBlock;
import net.revon.revonmc.mines.api.serialization.DeserializationException;
import net.revon.revonmc.mines.api.serialization.SectionSerializable;
import net.revon.revonmc.mines.api.rewards.Reward;
import net.revon.revonmc.mines.api.rewards.RewardHolder;
import net.revon.revonmc.mines.mine.components.composition.drop.RevonMineItem;
import net.revon.revonmc.mines.mine.components.manager.choice.Choice;
import net.revon.revonmc.mines.utils.message.Message;
import net.revon.revonmc.mines.utils.worldedit.BaseBlockParser;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RevonMineBlock implements Choice, SectionSerializable, RewardHolder {

    private String blockString;
    private BaseBlock baseBlock;
    private double chance;

    private DropType dropType;
    private List<RevonMineItem> items;
    private List<Reward> rewards = new ArrayList<>();

    public RevonMineBlock(String blockString, double chance) throws InputParseException {
        this(blockString, chance, DropType.CUSTOM);
    }

    public RevonMineBlock(String blockString, double chance, DropType dropType) throws InputParseException {
        this(blockString, chance, dropType, new ArrayList<>());
    }

    public RevonMineBlock(String blockString, double chance, DropType dropType, List<RevonMineItem> items) throws InputParseException {
        if (chance < 0 || chance > 100) {
            throw new IllegalArgumentException(Message.SET_INVALID_CHANCE.getKey());
        }

        this.blockString = blockString;
        this.baseBlock = BaseBlockParser.parse(blockString);
        this.chance = Math.round(chance * 100) / 100d;
        this.dropType = dropType;
        this.items = items;
    }

    @Override
    public void serialize(ConfigurationSection section) {
        section.set("block", blockString);
        section.set("chance", chance);
        section.set("drop-type", dropType.toString());

        ConfigurationSection lootTableSection = section.createSection("loot-table");
        for (int i = 0; i < items.size(); i++) {
            items.get(i).serialize(lootTableSection.createSection("item-" + i));
        }

        if (!rewards.isEmpty()) {
            ConfigurationSection rewardsSection = section.createSection("rewards");
            for (Reward r : rewards) r.serialize(rewardsSection.createSection(r.getId()));
        }
    }

    public static RevonMineBlock deserialize(ConfigurationSection section) throws DeserializationException {

        String blockString = section.getString("block");
        if (blockString == null)
            throw new DeserializationException("Missing 'block' path");

        double chance = section.getDouble("chance", 0d);

        DropType dropType = DropType.valueOf(section.getString("drop-type", "CUSTOM"));

        ConfigurationSection itemsSection = section.getConfigurationSection("loot-table");
        List<RevonMineItem> itemList = new ArrayList<>();
        if (itemsSection != null) {
            for (String key : itemsSection.getKeys(false)) {
                ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
                if (itemSection == null)
                    continue;
                itemList.add(RevonMineItem.deserialize(itemSection));
            }
        }

        try {
            RevonMineBlock block = new RevonMineBlock(blockString, chance, dropType, itemList);
            if (section.contains("rewards")) {
                ConfigurationSection rSec = section.getConfigurationSection("rewards");
                for (String rId : rSec.getKeys(false)) {
                    block.addReward(Reward.deserialize(rId, rSec.getConfigurationSection(rId)));
                }
            }
            return block;
        } catch (InputParseException e) {
            throw new DeserializationException("Invalid block input: " + e.getMessage());
        }
    }

    public BaseBlock getBaseBlock() {
        return baseBlock;
    }

    /** The block exactly as it was typed (stored in the mine file). */
    public String getBlockString() {
        return blockString;
    }

    public void setBaseBlock(BaseBlock baseBlock) {
        this.baseBlock = baseBlock;
    }

    @Override
    public double getChance() {
        return chance;
    }

    public void setChance(double chance) {
        if (chance < 0 || chance > 100) {
            throw new IllegalArgumentException("Invalid chance");
        }
        this.chance = Math.round(chance * 100) / 100d;
    }

    public DropType getDropType() {
        return dropType;
    }

    public void setDropType(DropType dropType) {
        this.dropType = dropType;
    }

    public List<RevonMineItem> getItems() {
        return items;
    }

    public void setItems(List<RevonMineItem> items) {
        this.items = items;
    }

    @Override
    public List<Reward> getRewards() {
        return rewards;
    }

    @Override
    public void addReward(Reward reward) {
        if (reward != null && !rewards.contains(reward)) {
            rewards.add(reward);
        }
    }

    @Override
    public void removeReward(Reward reward) {
        rewards.remove(reward);
    }

    @Override
    public String toString() {
        return "RevonMineBlock{" +
                "baseBlock=" + baseBlock +
                ", chance=" + chance +
                ", dropType=" + dropType +
                ", drops=" + items +
                '}';
    }

    public enum DropType {
        CUSTOM, ALL, SINGLE;
    }
}
