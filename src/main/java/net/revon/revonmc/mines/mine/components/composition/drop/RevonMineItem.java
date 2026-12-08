package net.revon.revonmc.mines.mine.components.composition.drop;

import net.revon.revonmc.mines.api.serialization.DeserializationException;
import net.revon.revonmc.mines.api.serialization.SectionSerializable;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class RevonMineItem implements SectionSerializable {

    private ItemStack item;
    private double chance;
    private boolean fortune;

    public RevonMineItem(ItemStack item) {
        this.item = item;
    }

    @Override
    public void serialize(ConfigurationSection section) {
        section.set("item", item.serialize());
        section.set("chance", chance);
        section.set("fortune", fortune);
    }

    public static RevonMineItem deserialize(ConfigurationSection section) throws DeserializationException {
        ItemStack item = section.getItemStack("item");
        if (item == null) throw new DeserializationException("Could not deserialize item");

        double chance = section.getDouble("chance", 0d);
        boolean fortune = section.getBoolean("fortune", false);

        RevonMineItem mineItem = new RevonMineItem(item);
        mineItem.setChance(chance);
        mineItem.setFortune(fortune);

        return mineItem;
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack item) {
        this.item = item;
    }

    public double getChance() {
        return chance;
    }

    public void setChance(double chance) {
        this.chance = chance;
    }

    public boolean isFortune() {
        return fortune;
    }

    public void setFortune(boolean fortune) {
        this.fortune = fortune;
    }
}
