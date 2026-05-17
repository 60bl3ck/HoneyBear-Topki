package pl.blackcode.honeybeartopki;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import pl.blackcode.honeybeartopki.command.TopkaCommand;
import pl.blackcode.honeybeartopki.gui.TopGuiService;
import pl.blackcode.honeybeartopki.listener.TopkiListener;
import pl.blackcode.honeybeartopki.service.MessageService;
import pl.blackcode.honeybeartopki.service.StatsStorageService;
import pl.blackcode.honeybeartopki.service.TopkiService;

public final class HoneyBearTopkiPlugin extends JavaPlugin {

    private MessageService messageService;
    private StatsStorageService statsStorageService;
    private TopkiService topkiService;
    private TopGuiService topGuiService;
    private Economy economy;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);

        this.messageService = new MessageService(this);
        this.statsStorageService = new StatsStorageService(this);
        this.economy = setupEconomy();

        this.topkiService = new TopkiService(this, statsStorageService, economy);
        this.topGuiService = new TopGuiService(this, messageService, topkiService, economy);

        TopkaCommand topkaCommand = new TopkaCommand(this, messageService, topGuiService);

        PluginCommand command = getCommand("topka");
        if (command != null) {
            command.setExecutor(topkaCommand);
            command.setTabCompleter(topkaCommand);
        }

        getServer().getPluginManager().registerEvents(
                new TopkiListener(this, statsStorageService, topGuiService, economy),
                this
        );

        startAutoSaveTask();
        startLevelUpdateTask();

        getLogger().info("HoneyBear-Topki zostal wlaczony.");
    }

    @Override
    public void onDisable() {
        if (statsStorageService != null) {
            statsStorageService.updateOnlinePlayers(economy);
            statsStorageService.save();
        }

        getLogger().info("HoneyBear-Topki zostal wylaczony.");
    }

    private Economy setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().warning("Vault nie zostal znaleziony. Topka najbogatszych bedzie niedostepna.");
            return null;
        }

        RegisteredServiceProvider<Economy> provider = getServer().getServicesManager().getRegistration(Economy.class);

        if (provider == null) {
            getLogger().warning("Nie znaleziono providera ekonomii Vault.");
            return null;
        }

        return provider.getProvider();
    }

    private void startAutoSaveTask() {
        int minutes = getConfig().getInt("settings.save-interval-minutes", 5);
        long period = Math.max(1, minutes) * 60L * 20L;

        getServer().getScheduler().runTaskTimer(this, () -> {
            statsStorageService.updateOnlinePlayers(economy);
            statsStorageService.save();
        }, period, period);
    }

    private void startLevelUpdateTask() {
        int seconds = getConfig().getInt("settings.max-level-update-interval-seconds", 30);
        long period = Math.max(5, seconds) * 20L;

        getServer().getScheduler().runTaskTimer(this, () -> statsStorageService.updateOnlinePlayers(economy), period, period);
    }

    public MessageService getMessageService() {
        return messageService;
    }

    public StatsStorageService getStatsStorageService() {
        return statsStorageService;
    }

    public TopkiService getTopkiService() {
        return topkiService;
    }

    public TopGuiService getTopGuiService() {
        return topGuiService;
    }

    public Economy getEconomy() {
        return economy;
    }
}