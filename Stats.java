package dev.greekgods;

import java.io.File;
import java.io.IOException;
import java.util.UUID;
import org.bukkit.configuration.file.YamlConfiguration;

/** Permanent player statistics in plugins/GreekGods/stats.yml. */
final class Stats {
    private final File file;
    private final YamlConfiguration data;

    Stats(File folder) {
        file = new File(folder, "stats.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    double get(UUID player, String key) { return data.getDouble(player + "." + key); }

    void add(UUID player, String key, double amount) { data.set(player + "." + key, get(player, key) + amount); }

    void max(UUID player, String key, double value) { if (value > get(player, key)) data.set(player + "." + key, value); }

    void save() {
        try { data.save(file); }
        catch (IOException e) { org.bukkit.Bukkit.getLogger().warning("Could not save stats: " + e.getMessage()); }
    }
}
