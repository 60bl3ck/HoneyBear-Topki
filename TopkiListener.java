package pl.blackcode.honeybeartopki.listener;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import pl.blackcode.honeybeartopki.gui.TopCategory;
import pl.blackcode.honeybeartopki.gui.TopGuiHolder;
import pl.blackcode.honeybeartopki.gui.TopGuiService;
import pl.blackcode.honeybeartopki.service.StatsStorageService;

public final class TopkiListener implements Listener {

    private final JavaPlugin plugin;
    private final StatsStorageService statsStorageService;
    private final TopGuiService topGuiService;
    private final Economy economy;

    public TopkiListener(JavaPlugin plugin, StatsStorageService statsStorageService, TopGuiService topGuiService, Economy economy) {
        this.plugin = plugin;
        this.statsStorageService = statsStorageService;
        this.topGuiService = topGuiService;
        this.economy = economy;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        statsStorageService.updatePlayer(event.getPlayer(), economy);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        statsStorageService.updatePlayer(event.getPlayer(), economy);
        statsStorageService.save();
    }

    @EventHandler
    public void onLevelChange(PlayerLevelChangeEvent event) {
        statsStorageService.updatePlayer(event.getPlayer(), economy);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof TopGuiHolder holder)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getCurrentItem() == null) {
            return;
        }

        if (holder.isMainGui()) {
            int clickedSlot = event.getRawSlot();

            for (TopCategory category : TopCategory.values()) {
                int slot = plugin.getConfig().getInt("slots.categories." + category.id(), -1);

                if (clickedSlot == slot) {
                    topGuiService.openRanking(player, category);
                    return;
                }
            }

            return;
        }

        int backSlot = plugin.getConfig().getInt("slots.ranking.back", 40);

        if (event.getRawSlot() == backSlot) {
            topGuiService.openMain(player);
        }
    }
}