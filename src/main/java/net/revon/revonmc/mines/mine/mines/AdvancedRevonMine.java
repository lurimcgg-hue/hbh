package net.revon.revonmc.mines.mine.mines;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.serialization.DeserializationException;
import net.revon.revonmc.mines.mine.abstraction.AbstractRevonMine;
import net.revon.revonmc.mines.mine.components.MineFlags;

import net.revon.revonmc.mines.mine.components.manager.controller.RevonMineController;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import net.revon.revonmc.mines.mine.components.region.impl.SchematicRegion;
import net.revon.revonmc.mines.mine.components.region.impl.SelectionRegion;
import org.bukkit.configuration.ConfigurationSection;

public class AdvancedRevonMine extends AbstractRevonMine {    

    public AdvancedRevonMine(RevonMines plugin, String name) {
        super(plugin, name);
    }

    @Override
    public void serialize(ConfigurationSection section) {
        section.set("plugin-version", plugin.getPluginMeta().getVersion());
        section.set("name", name);
        section.set("display-name", displayName);
        flags.serialize(section.createSection("flags"));
        controller.serialize(section.createSection("controller"));
        ConfigurationSection regionsSection = section.createSection("regions");
        for (int i = 0; i < regionManager.getChoices().size(); i++) {
            regionManager.getChoices().get(i).serialize(regionsSection.createSection("region-" + i));
        }
    }

    public static AdvancedRevonMine deserialize(RevonMines plugin, ConfigurationSection section)
            throws DeserializationException {
        String name = section.getString("name");
        if (name == null)
            throw new DeserializationException();

        AdvancedRevonMine cataMine = new AdvancedRevonMine(plugin, name);

        String displayName = section.getString("display-name", name);
        cataMine.setDisplayName(displayName);

        ConfigurationSection flagsSection = section.getConfigurationSection("flags");
        if (flagsSection != null)
            cataMine.flags = MineFlags.deserialize(flagsSection);

        ConfigurationSection controllerSection = section.getConfigurationSection("controller");
        if (controllerSection == null)
            throw new DeserializationException();

        cataMine.controller = RevonMineController.deserialize(controllerSection, cataMine);

        ConfigurationSection regionsSection = section.getConfigurationSection("regions");
        if (regionsSection == null)
            throw new DeserializationException();

        for (String key : regionsSection.getKeys(false)) {
            ConfigurationSection regionSection = regionsSection.getConfigurationSection(key);
            if (regionSection == null)
                continue;

            RevonMineRegion.RegionType regionType = RevonMineRegion.RegionType
                    .valueOf(regionSection.getString("region-type"));
            if (regionType == RevonMineRegion.RegionType.SELECTION) {
                cataMine.getRegionManager().add(SelectionRegion.deserialize(regionSection));
            } else if (regionType == RevonMineRegion.RegionType.SCHEMATIC) {
                cataMine.getRegionManager().add(SchematicRegion.deserialize(regionSection));
            }
        }

        return cataMine;
    }



    @Override
    public String toString() {
        return "AdvancedRevonMine{" +
                "name='" + name + '\'' +
                ", displayName='" + displayName + '\'' +
                ", regions=" + regionManager +
                '}';
    }

}
