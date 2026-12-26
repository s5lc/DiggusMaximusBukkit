package cx.rain.mc.diggus_maximus_bukkit.config;

import cx.rain.mc.diggus_maximus_bukkit.utility.MaterialMatcher;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private final Logger logger;
    private final FileConfiguration config;

    private final MaterialMatcher matchBlockState;
    private final MaterialMatcher blocklist;
    private final MaterialMatcher allowlist;
    private final List<MaterialMatcher> customGroups = new ArrayList<>();
    private final List<CustomTool> customTools = new ArrayList<>();

    public ConfigManager(Plugin plugin) {
        plugin.saveDefaultConfig();

        logger = plugin.getSLF4JLogger();
        config = plugin.getConfig();

        matchBlockState = readBlocks("matchBlockState");
        blocklist = readBlocks("blocklist");
        allowlist = readBlocks("allowlist");

        var groups = config.getConfigurationSection("customGroup");
        if (groups != null) {
            for (var key : groups.getKeys(false)) {
                customGroups.add(readBlocks("customGroup." + key));
            }
        }

        var tools = config.getConfigurationSection("customToolsMatch");
        if (tools != null) {
            for (var key : tools.getKeys(false)) {
                var tool = MaterialMatcher.ofItem(key, spec ->
                    logger.warn("Unknown item or tag \"{}\" in customToolsMatch of config.yml, ignored.", spec));
                customTools.add(new CustomTool(tool, readBlocks("customToolsMatch." + key)));
            }
        }
    }

    private MaterialMatcher readBlocks(String path) {
        var entries = config.getList(path);
        if (entries != null && entries.contains(null)) {
            logger.warn("Empty entry in {} of config.yml, ignored. Tags must be quoted, like '#minecraft:logs'.", path);
        }

        return MaterialMatcher.ofBlocks(config.getStringList(path), spec ->
            logger.warn("Unknown block or tag \"{}\" in {} of config.yml, ignored.", spec, path));
    }

    public boolean isEnabled() {
        return config.getBoolean("enabled", true);
    }

    public boolean isSneakToExcavate() {
        return config.getBoolean("sneakToExcavate", false);
    }

    public int getMaxMineCount() {
        return config.getInt("maxMineCount", 40);
    }

    public int getMaxMineDistance() {
        return config.getInt("maxDistance", 11);
    }

    public boolean isEnableShape() {
        return config.getBoolean("enableShape", true);
    }

    public boolean shouldShapeIgnoresBlockMismatch() {
        return config.getBoolean("shapeIgnoresBlockMismatch", true);
    }

    public boolean isDiagonallyMine() {
        return config.getBoolean("diagonallyMine", true);
    }

    public boolean isAutoPickup() {
        return config.getBoolean("autoPickup", true);
    }

    public boolean willDamageTool() {
        return config.getBoolean("damageTool", true);
    }

    public boolean shouldDontBreakTool() {
        return config.getBoolean("dontBreakTool", true);
    }

    public boolean shouldStopAfterToolBreak() {
        return config.getBoolean("stopAfterToolBreak", true);
    }

    public boolean causePlayerExhaustion() {
        return config.getBoolean("causePlayerExhaustion", true);
    }

    public float getExhaustionMultiplier() {
        return (float) config.getDouble("exhaustionMultiplier", 1.0);
    }

    public boolean requireToolMatches() {
        return config.getBoolean("requireToolMatches", false);
    }

    public boolean shouldMatchBlockState(Material block) {
        return matchBlockState.matches(block);
    }

    public boolean isCustomMatchedTool(Material tool, Material block) {
        for (var customTool : customTools) {
            if (customTool.tool().matches(tool) && customTool.blocks().matches(block)) {
                return true;
            }
        }
        return false;
    }

    public boolean isInSameGroup(Material block, Material other) {
        for (var group : customGroups) {
            if (group.matches(block) && group.matches(other)) {
                return true;
            }
        }
        return false;
    }

    public boolean isBlockDisallowed(Material block) {
        boolean asAllowlist = config.getBoolean("enableAllowList", false);
        boolean listed = (asAllowlist ? allowlist : blocklist).matches(block);
        return asAllowlist != listed;
    }

    private record CustomTool(MaterialMatcher tool, MaterialMatcher blocks) {
    }
}
