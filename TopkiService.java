package pl.blackcode.honeybeartopki.service;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import pl.blackcode.honeybeartopki.gui.TopCategory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class TopkiService {

    private final JavaPlugin plugin;
    private final StatsStorageService storage;
    private final Economy economy;

    public TopkiService(JavaPlugin plugin, StatsStorageService storage, Economy economy) {
        this.plugin = plugin;
        this.storage = storage;
        this.economy = economy;
    }

    public List<TopEntry> getTop(TopCategory category, int limit) {
        storage.updateOnlinePlayers(economy);

        List<TopEntry> entries = getAllEntries(category);

        entries.sort(Comparator.comparingLong(TopEntry::value).reversed());

        if (entries.size() <= limit) {
            return entries;
        }

        return new ArrayList<>(entries.subList(0, limit));
    }

    public int getPosition(UUID uuid, TopCategory category) {
        storage.updateOnlinePlayers(economy);

        List<TopEntry> entries = getAllEntries(category);
        entries.sort(Comparator.comparingLong(TopEntry::value).reversed());

        int position = 1;

        for (TopEntry entry : entries) {
            if (entry.uuid().equals(uuid)) {
                return position;
            }

            position++;
        }

        return -1;
    }

    public long getValue(UUID uuid, TopCategory category) {
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
        return getValue(offlinePlayer, category);
    }

    public double getDailyIncome(UUID uuid) {
        return storage.getDailyIncome(uuid);
    }

    public double getDailyExpense(UUID uuid) {
        return storage.getDailyExpense(uuid);
    }

    private List<TopEntry> getAllEntries(TopCategory category) {
        storage.resetDailyIfNeeded();

        Set<UUID> uuids = new HashSet<>();

        for (OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            if (offlinePlayer.getName() != null) {
                uuids.add(offlinePlayer.getUniqueId());
            }
        }

        uuids.addAll(storage.getKnownPlayers());

        List<TopEntry> entries = new ArrayList<>();

        for (UUID uuid : uuids) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(uuid);
            long value = getValue(offlinePlayer, category);

            if (value <= 0) {
                continue;
            }

            String name = offlinePlayer.getName();

            if (name == null || name.isBlank()) {
                name = storage.getName(uuid);
            }

            entries.add(new TopEntry(uuid, name, value));
        }

        return entries;
    }

    private long getValue(OfflinePlayer offlinePlayer, TopCategory category) {
        try {
            return switch (category) {
                case PLAYTIME -> offlinePlayer.getStatistic(Statistic.PLAY_ONE_MINUTE);
                case MOB_KILLS -> offlinePlayer.getStatistic(Statistic.MOB_KILLS);
                case DEATHS -> offlinePlayer.getStatistic(Statistic.DEATHS);
                case RICHEST -> getBalance(offlinePlayer);
                case DISTANCE -> getDistance(offlinePlayer);
                case MAX_LEVEL -> getMaxLevel(offlinePlayer);
            };
        } catch (Exception exception) {
            return 0;
        }
    }

    private long getBalance(OfflinePlayer offlinePlayer) {
        if (economy == null) {
            return 0;
        }

        try {
            return Math.round(economy.getBalance(offlinePlayer));
        } catch (Exception exception) {
            return 0;
        }
    }

    private long getMaxLevel(OfflinePlayer offlinePlayer) {
        Player online = offlinePlayer.getPlayer();

        if (online != null) {
            storage.updatePlayer(online, economy);
        }

        return storage.getMaxLevel(offlinePlayer.getUniqueId());
    }

    private long getDistance(OfflinePlayer player) {
        long total = 0;

        total += getStatistic(player, Statistic.WALK_ONE_CM);
        total += getStatistic(player, Statistic.SPRINT_ONE_CM);
        total += getStatistic(player, Statistic.SWIM_ONE_CM);
        total += getStatistic(player, Statistic.FLY_ONE_CM);
        total += getStatistic(player, Statistic.BOAT_ONE_CM);
        total += getStatistic(player, Statistic.MINECART_ONE_CM);
        total += getStatistic(player, Statistic.HORSE_ONE_CM);
        total += getStatistic(player, Statistic.AVIATE_ONE_CM);

        return total;
    }

    private long getStatistic(OfflinePlayer player, Statistic statistic) {
        try {
            return player.getStatistic(statistic);
        } catch (Exception exception) {
            return 0;
        }
    }

    public String formatValue(TopCategory category, long value) {
        return switch (category) {
            case PLAYTIME -> formatPlayTime(value);
            case MOB_KILLS, DEATHS, MAX_LEVEL -> String.valueOf(value);
            case RICHEST -> value + " diamentów";
            case DISTANCE -> formatDistance(value);
        };
    }

    public String formatMoney(double value) {
        long rounded = Math.round(value);
        return rounded + " diamentów";
    }

    private String formatPlayTime(long ticks) {
        long seconds = ticks / 20;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        long displayHours = hours % 24;
        long displayMinutes = minutes % 60;

        if (days > 0) {
            return days + "d " + displayHours + "h";
        }

        if (hours > 0) {
            return hours + "h " + displayMinutes + "m";
        }

        return Math.max(1, minutes) + "m";
    }

    private String formatDistance(long centimeters) {
        double meters = centimeters / 100.0;
        double kilometers = meters / 1000.0;

        if (kilometers >= 1) {
            return String.format(java.util.Locale.US, "%.2f km", kilometers);
        }

        return String.format(java.util.Locale.US, "%.0f m", meters);
    }

    public record TopEntry(UUID uuid, String name, long value) {
    }
}