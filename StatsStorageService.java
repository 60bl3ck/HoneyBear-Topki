package pl.blackcode.honeybeartopki.service;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class StatsStorageService {

    private static final ZoneId POLAND_ZONE = ZoneId.of("Europe/Warsaw");

    private final JavaPlugin plugin;
    private final File file;
    private final YamlConfiguration data;

    public StatsStorageService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "data.yml");

        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        this.data = YamlConfiguration.loadConfiguration(file);
        resetDailyIfNeeded();
    }

    public void updateOnlinePlayers() {
        updateOnlinePlayers(null);
    }

    public void updateOnlinePlayers(Economy economy) {
        resetDailyIfNeeded();

        for (Player player : Bukkit.getOnlinePlayers()) {
            updatePlayer(player, economy);
        }
    }

    public void updatePlayer(Player player) {
        updatePlayer(player, null);
    }

    public void updatePlayer(Player player, Economy economy) {
        resetDailyIfNeeded();

        UUID uuid = player.getUniqueId();

        data.set("players." + uuid + ".name", player.getName());

        int currentLevel = player.getLevel();
        int savedMaxLevel = getMaxLevel(uuid);

        if (currentLevel > savedMaxLevel) {
            data.set("players." + uuid + ".max-level", currentLevel);
        }

        data.set("players." + uuid + ".last-level", currentLevel);

        if (economy != null) {
            updateEconomyTrend(player, economy);
        }
    }

    private void updateEconomyTrend(Player player, Economy economy) {
        UUID uuid = player.getUniqueId();
        String path = "players." + uuid;

        double currentBalance;

        try {
            currentBalance = economy.getBalance(player);
        } catch (Exception exception) {
            return;
        }

        if (!data.isSet(path + ".economy.last-balance")) {
            data.set(path + ".economy.last-balance", currentBalance);
            return;
        }

        double lastBalance = data.getDouble(path + ".economy.last-balance", currentBalance);
        double difference = currentBalance - lastBalance;

        if (difference > 0) {
            double currentIncome = data.getDouble(path + ".economy.daily-income", 0.0);
            data.set(path + ".economy.daily-income", currentIncome + difference);
        } else if (difference < 0) {
            double currentExpense = data.getDouble(path + ".economy.daily-expense", 0.0);
            data.set(path + ".economy.daily-expense", currentExpense + Math.abs(difference));
        }

        data.set(path + ".economy.last-balance", currentBalance);
    }

    public void resetDailyIfNeeded() {
        String today = LocalDate.now(POLAND_ZONE).toString();
        String savedDate = data.getString("daily-reset-date", "");

        if (today.equals(savedDate)) {
            return;
        }

        if (data.getConfigurationSection("players") != null) {
            for (String uuid : data.getConfigurationSection("players").getKeys(false)) {
                data.set("players." + uuid + ".economy.daily-income", 0.0);
                data.set("players." + uuid + ".economy.daily-expense", 0.0);
            }
        }

        data.set("daily-reset-date", today);
        save();
    }

    public String getName(UUID uuid) {
        String name = data.getString("players." + uuid + ".name");

        if (name == null || name.isBlank()) {
            return "Nieznany";
        }

        return name;
    }

    public int getMaxLevel(UUID uuid) {
        return data.getInt("players." + uuid + ".max-level", 0);
    }

    public double getDailyIncome(UUID uuid) {
        resetDailyIfNeeded();
        return data.getDouble("players." + uuid + ".economy.daily-income", 0.0);
    }

    public double getDailyExpense(UUID uuid) {
        resetDailyIfNeeded();
        return data.getDouble("players." + uuid + ".economy.daily-expense", 0.0);
    }

    public Set<UUID> getKnownPlayers() {
        Set<UUID> uuids = new HashSet<>();

        if (data.getConfigurationSection("players") == null) {
            return uuids;
        }

        for (String key : data.getConfigurationSection("players").getKeys(false)) {
            try {
                uuids.add(UUID.fromString(key));
            } catch (IllegalArgumentException ignored) {
                // Pomijamy błędny UUID.
            }
        }

        return uuids;
    }

    public void save() {
        try {
            data.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Nie udalo sie zapisac data.yml: " + exception.getMessage());
        }
    }
}