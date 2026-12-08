package net.revon.revonmc.mines.managers;

import net.revon.revonmc.mines.RevonMines;
import net.revon.revonmc.mines.api.mine.RevonMine;
import net.revon.revonmc.mines.api.serialization.DeserializationException;
import net.revon.revonmc.mines.managers.blockmanagers.BlockApplicator;
import net.revon.revonmc.mines.managers.blockmanagers.BukkitBlockApplicationManager;
import net.revon.revonmc.mines.managers.blockmanagers.FastAsyncBlockApplicationManager;
import net.revon.revonmc.mines.mine.components.region.RevonMineRegion;
import net.revon.revonmc.mines.mine.mines.AdvancedRevonMine;
import net.revon.revonmc.mines.utils.helper.CompatibilityProvider;
import net.revon.revonmc.mines.utils.message.Message;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MineManager {

    private final Path minesPath;
    private final Path schematicsPath;

    private final RevonMines plugin;
    private BukkitTask minesTask;
    private BlockApplicator blockApplicator;

    private final List<RevonMine> mines = new ArrayList<>();

    public MineManager(RevonMines plugin) {
        this.plugin = plugin;
        minesPath = plugin.getMinesFolder().toPath().resolve("mines");
        schematicsPath = plugin.getMinesFolder().toPath().resolve("schematics");
        try {
            createDirectoriesIfNotExists(minesPath);
            createDirectoriesIfNotExists(schematicsPath);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to create mines and/or schematics directory");
            plugin.getLogger().severe(e.getMessage());
            return;
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> loadMinesFromFolder(minesPath), 2L);
        start();
    }

    public void start() {
        initBlockApplicator();
        initMineTask();
    }

    public void shutDown() {
        blockApplicator.cancel();
        minesTask.cancel();

        for (RevonMine mine : mines) {
            try {
                saveMine(mine);
            } catch (IOException e) {
                plugin.getLogger().severe(
                        Message.MINE_SAVE_EXCEPTION.format(plugin.getServer().getConsoleSender(), mine.getName()));
                plugin.getLogger().severe(e.getMessage());
            }
        }
    }

    /**
     * Initializes the BlockApplicationManager. It's responsible for Block efficient
     * Block manipulation as well as balancing workload.
     */
    private void initBlockApplicator() {
        Logger logger = plugin.getLogger();

        logger.info("Starting BlockApplicationManager...");

        if (blockApplicator != null) {
            logger.warning("BlockApplicationManager already running. Cancelling and running new manager.");
            blockApplicator.cancel();
        }

        if (CompatibilityProvider.isFaweEnabled()) {
            logger.info("Initializing FastAsyncBlockApplicationManager...");
            blockApplicator = new FastAsyncBlockApplicationManager(plugin);
        } else {
            logger.info("Initializing BukkitBlockApplicationManager...");
            blockApplicator = new BukkitBlockApplicationManager(plugin);
        }

        logger.info("Done initializing BlockApplicationManager.");

        logger.info("Starting BlockApplicationManager...");
        blockApplicator.start();
        logger.info("BlockApplicationManager started.");
    }

    /**
     * The mine task that ticks every mine once per second.
     */
    private void initMineTask() {
        Logger logger = plugin.getLogger();

        logger.info("Starting mine task...");

        if (minesTask != null) {
            logger.warning("Mine task already running. Overriding old mine task.");
            minesTask.cancel();
        }

        this.minesTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {

            for (RevonMine cataMine : mines) {
                cataMine.tick();
            }

        }, 0L, 20L);
    }

    /**
     * Queues this region for reset. Resetting means filling the region with blocks
     * configured by the region.
     *
     * @param region the mine to reset
     */
    public void resetRegion(RevonMineRegion region) {
        blockApplicator.queueForReset(region);
    }

    /**
     * Attempts to load all mines from a directory and returns it as a
     * List of RevonMines. If the directory does not exist, is not a folder or
     * does not contain any files ending with '.yml', then an empty
     * ArrayList is returned. Otherwise, attempts to load mines from all files
     * ending with '.yml'. Note that only direct children files of the folder are
     * affected. Another folder inside the folder will be ignored.
     *
     * @param folder the path to load the mines from
     * @return A list of successfully loaded mines of direct children paths
     */
    public List<RevonMine> getMinesFromFolder(Path folder) {
        Objects.requireNonNull(folder);
        List<RevonMine> cataMines = new ArrayList<>();

        if (!Files.isDirectory(folder)) {
            plugin.getLogger().severe("Path is not a directory: " + folder);
            return cataMines;
        }

        try (Stream<Path> stream = Files.list(folder)) {
            cataMines = stream
                    .map(this::deserializeRevonMineFromYaml)
                    .flatMap(Optional::stream)
                    .collect(Collectors.toList());
        } catch (IOException e) {
            plugin.getLogger().severe("Failed loading directory: " + folder);
        }

        plugin.getLogger().info("Loaded " + cataMines.size() + " mines");
        return cataMines;
    }

    private Optional<RevonMine> deserializeRevonMineFromYaml(Path path) {
        FileConfiguration cfg = YamlConfiguration.loadConfiguration(path.toFile());
        return deserializeRevonMine(cfg);
    }

    private Optional<RevonMine> deserializeRevonMine(ConfigurationSection section) {
        RevonMine mine = null;
        try {
            mine = AdvancedRevonMine.deserialize(plugin, section);
        } catch (DeserializationException e) {
            // ignore
            e.printStackTrace();
        }
        return Optional.ofNullable(mine);
    }

    /**
     * Loads all mines of folder into this MineManager
     * {@link #getMinesFromFolder(Path)}
     *
     * @param folder the folder to load the mines from
     */
    public void loadMinesFromFolder(Path folder) {
        mines.clear();
        mines.addAll(getMinesFromFolder(folder));
    }

    public void callBlockBreak(BlockBreakEvent event) {
        
    }

    public void callBlockPlace(BlockPlaceEvent event) {

    }

    /**
     * Returns the mine with matching ID (name). Returns null if not present
     *
     * @param id ID or name of the mine
     * @return the mine if found, otherwise null
     */
    public Optional<RevonMine> getMine(String id) {
        return mines.stream()
                .filter(cataMine -> cataMine.getName().equals(id))
                .findFirst();
    }

    public Optional<RevonMine> getMineAtLocation(org.bukkit.Location location) {
        for (RevonMine mine : mines) {
            for (RevonMineRegion region : mine.getRegionManager().getChoices()) {
                if (region.contains(location)) {
                    return Optional.of(mine);
                }
            }
        }
        return Optional.empty();
    }
    
    public Optional<RevonMineRegion> getRegionAtLocation(RevonMine mine, org.bukkit.Location location) {
        for (RevonMineRegion region : mine.getRegionManager().getChoices()) {
            if (region.contains(location)) return Optional.of(region);
        }
        return Optional.empty();
    }

    /**
     * Returns the list containing all registered mines.
     *
     * @return the registered mines
     */
    public List<RevonMine> getMines() {
        return mines;
    }

    /**
     * Returns a list of every mine name that is registered.
     *
     * @return a list of mine IDs
     */
    public List<String> getMineList() {
        return mines.stream().map(RevonMine::getName).collect(Collectors.toList());
    }

    /**
     * Returns true if a mine with matching ID (name) is registered.
     *
     * @param id ID or name of the mine
     * @return true if mine with matching ID is registered
     */
    public boolean containsMine(String id) {
        return mines.stream().anyMatch(mine -> mine.getName().equals(id));
    }

    /**
     * {@link #containsMine(String)}
     *
     * @param mine the cata mine
     * @return true if a mine with matching ID is registered
     */
    public boolean containsMine(RevonMine mine) {
        return containsMine(mine.getName());
    }

    /**
     * Registers a mine
     *
     * @param mine the mine to register
     * @throws IllegalArgumentException if the mine is already registered
     */
    public void registerMine(RevonMine mine) {
        if (containsMine(mine))
            throw new IllegalArgumentException();
        mines.add(mine);
    }

    public void deleteMine(RevonMine cataMine) throws IOException {
        mines.remove(cataMine);

        Files.deleteIfExists(plugin.getMinesFolder().toPath().resolve("mines").resolve(cataMine.getName() + ".yml"));
    }

    public void saveMine(RevonMine mine) throws IOException {
        Path file = plugin.getMinesFolder().toPath().resolve("mines").resolve(mine.getName() + ".yml");
        FileConfiguration fileCfg = new YamlConfiguration();

        mine.serialize(fileCfg);

        fileCfg.save(file.toFile());
    }

    public Path getMinesPath() {
        return minesPath;
    }

    private static void createDirectoriesIfNotExists(Path path) throws IOException {
        if (Files.exists(path) && (Files.isDirectory(path) || Files.isSymbolicLink(path))) {
            return;
        }

        try {
            Files.createDirectories(path);
        } catch (FileAlreadyExistsException e) {
            // ignore
        }
    }
}
