package net.revon.revonmc.mines.utils.message;

import net.revon.revonmc.mines.RevonMines;

import java.nio.file.Path;

public class LocaleBootstrap {

    private final RevonMines plugin;

    public LocaleBootstrap(RevonMines plugin) {
        this.plugin = plugin;
    }

    public void init() {
        saveDefaultLang("messages_en.yml");

        Path langFolder = plugin.getMinesFolder().toPath().resolve("lang");
        LocaleManager localeManager = new LocaleManager(plugin);
        localeManager.loadLocales(langFolder);

        MessageService.init(localeManager);
    }

    /** Re-reads the language files without touching them on disk. */
    public void reload() {
        LocaleManager localeManager = new LocaleManager(plugin);
        localeManager.loadLocales(plugin.getMinesFolder().toPath().resolve("lang"));
        MessageService.init(localeManager);
    }

    private void saveDefaultLang(String fileName) {
        String resourcePath = RevonMines.RESOURCE_DIR + "/lang/" + fileName;
        plugin.saveResource(resourcePath, true);
    }
}
