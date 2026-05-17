package pl.blackcode.honeybeartopki.gui;

import net.kyori.adventure.text.Component;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;
import pl.blackcode.honeybeartopki.service.MessageService;
import pl.blackcode.honeybeartopki.service.TopkiService;
import pl.blackcode.honeybeartopki.service.TopkiService.TopEntry;
import pl.blackcode.honeybeartopki.util.TextUtil;

import java.util.ArrayList;
import java.util.List;

public final class TopGuiService {

    private final JavaPlugin plugin;
    private final MessageService messages;
    private final TopkiService topkiService;
    private final Economy economy;

    public TopGuiService(JavaPlugin plugin, MessageService messages, TopkiService topkiService, Economy economy) {
        this.plugin = plugin;
        this.messages = messages;
        this.topkiService = topkiService;
        this.economy = economy;
    }

    public void openMain(Player player) {
        int rows = plugin.getConfig().getInt("gui.rows", 5);
        String title = plugin.getConfig().getString("gui.main-title", "&0Topki serwera");

        TopGuiHolder holder = new TopGuiHolder(null);
        Inventory inventory = Bukkit.createInventory(holder, rows * 9, TextUtil.color(title));
        holder.setInventory(inventory);

        setCategoryItem(inventory, TopCategory.PLAYTIME);
        setCategoryItem(inventory, TopCategory.MOB_KILLS);
        setCategoryItem(inventory, TopCategory.DEATHS);
        setCategoryItem(inventory, TopCategory.RICHEST);
        setCategoryItem(inventory, TopCategory.DISTANCE);
        setCategoryItem(inventory, TopCategory.MAX_LEVEL);

        player.openInventory(inventory);
    }

    public void openRanking(Player player, TopCategory category) {
        int rows = plugin.getConfig().getInt("gui.rows", 5);
        String title = plugin.getConfig()
                .getString("gui.ranking-title", "&0Topka: %category%")
                .replace("%category%", category.displayName());

        TopGuiHolder holder = new TopGuiHolder(category);
        Inventory inventory = Bukkit.createInventory(holder, rows * 9, TextUtil.color(title));
        holder.setInventory(inventory);

        if (category == TopCategory.RICHEST && economy == null) {
            setNoDataItem(inventory, messages.get("vault-missing"));
            setBackItem(inventory);
            player.openInventory(inventory);
            return;
        }

        int limit = plugin.getConfig().getInt("settings.top-limit", 5);
        List<TopEntry> entries = topkiService.getTop(category, limit);

        if (entries.isEmpty()) {
            setNoDataItem(inventory, messages.get("no-data"));
        } else {
            setRankingItems(inventory, category, entries);
        }

        setYourPositionItem(inventory, player, category);
        setBackItem(inventory);

        player.openInventory(inventory);
    }

    private void setCategoryItem(Inventory inventory, TopCategory category) {
        int slot = plugin.getConfig().getInt("slots.categories." + category.id(), 10);

        ItemStack item = new ItemStack(category.material());
        item.editMeta(meta -> {
            meta.displayName(TextUtil.noItalic(TextUtil.color(category.itemName())));

            List<Component> lore = new ArrayList<>();
            lore.add(TextUtil.color(category.description()));
            lore.add(TextUtil.color(""));
            lore.add(TextUtil.color("<#7DFF26>▶ Kliknij, aby zobaczyć ranking TOP 5"));

            meta.lore(TextUtil.noItalicLore(lore));
        });

        inventory.setItem(slot, item);
    }

    private void setRankingItems(Inventory inventory, TopCategory category, List<TopEntry> entries) {
        int[] slots = new int[]{
                plugin.getConfig().getInt("slots.ranking.top-1", 13),
                plugin.getConfig().getInt("slots.ranking.top-2", 11),
                plugin.getConfig().getInt("slots.ranking.top-3", 15),
                plugin.getConfig().getInt("slots.ranking.top-4", 21),
                plugin.getConfig().getInt("slots.ranking.top-5", 23)
        };

        for (int i = 0; i < entries.size() && i < slots.length; i++) {
            TopEntry entry = entries.get(i);
            int place = i + 1;

            ItemStack item = createPlayerHead(entry, category, place);
            inventory.setItem(slots[i], item);
        }
    }

    private ItemStack createPlayerHead(TopEntry entry, TopCategory category, int place) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);

        item.editMeta(meta -> {
            if (meta instanceof SkullMeta skullMeta) {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(entry.uuid());
                skullMeta.setOwningPlayer(offlinePlayer);
            }

            meta.displayName(TextUtil.noItalic(TextUtil.color(getPlaceColor(place) + "#" + place + " <#FFD35C><bold>" + entry.name())));

            List<Component> lore = new ArrayList<>();
            lore.add(TextUtil.color("<dark_gray>" + category.displayName()));
            lore.add(TextUtil.color(""));
            lore.add(TextUtil.color("<gray>Gracz: <#FFD35C>" + entry.name()));
            lore.add(TextUtil.color("<gray>Wynik: <#38ffe4>" + topkiService.formatValue(category, entry.value())));

            if (category == TopCategory.RICHEST) {
                addEconomyTrendLore(lore, entry.uuid());
            }

            lore.add(TextUtil.color(""));
            lore.add(TextUtil.color(getPlaceDescription(place)));

            meta.lore(TextUtil.noItalicLore(lore));
        });

        return item;
    }

    private void setYourPositionItem(Inventory inventory, Player player, TopCategory category) {
        int slot = plugin.getConfig().getInt("slots.ranking.your-position", 31);

        int position = topkiService.getPosition(player.getUniqueId(), category);
        long value = topkiService.getValue(player.getUniqueId(), category);

        ItemStack item = new ItemStack(Material.NAME_TAG);
        item.editMeta(meta -> {
            meta.displayName(TextUtil.noItalic(TextUtil.color("<#FFD35C><bold>ᴛᴡᴏᴊᴀ ᴘᴏᴢʏᴄᴊᴀ")));

            List<Component> lore = new ArrayList<>();

            if (position <= 0) {
                lore.add(TextUtil.color("<#ff4d4d>Nie jesteś jeszcze w tej topce."));
            } else {
                lore.add(TextUtil.color("<gray>Pozycja: <#FFD35C>#" + position));
                lore.add(TextUtil.color("<gray>Twój wynik: <#38ffe4>" + topkiService.formatValue(category, value)));

                if (category == TopCategory.RICHEST) {
                    addEconomyTrendLore(lore, player.getUniqueId());
                }
            }

            lore.add(TextUtil.color(""));
            lore.add(TextUtil.color("<dark_gray>Kategoria: " + category.displayName()));

            meta.lore(TextUtil.noItalicLore(lore));
        });

        inventory.setItem(slot, item);
    }

    private void addEconomyTrendLore(List<Component> lore, java.util.UUID uuid) {
        double income = topkiService.getDailyIncome(uuid);
        double expense = topkiService.getDailyExpense(uuid);

        lore.add(TextUtil.color(""));
        lore.add(TextUtil.color("<#7DFF26>W ciągu 24h ↑"));
        lore.add(TextUtil.color("<dark_gray>• <#7DFF26>+" + topkiService.formatMoney(income)));
        lore.add(TextUtil.color(""));
        lore.add(TextUtil.color("<#ff4d4d>W ciągu 24h ↓"));
        lore.add(TextUtil.color("<dark_gray>• <#ff4d4d>-" + topkiService.formatMoney(expense)));
    }

    private void setBackItem(Inventory inventory) {
        int slot = plugin.getConfig().getInt("slots.ranking.back", 40);

        ItemStack item = new ItemStack(Material.ARROW);
        item.editMeta(meta -> {
            meta.displayName(TextUtil.noItalic(TextUtil.color("<#FFD35C><bold>ᴘᴏᴡʀᴏᴛ")));
            meta.lore(TextUtil.noItalicLore(List.of(
                    TextUtil.color("<gray>Kliknij, aby wrócić do kategorii.")
            )));
        });

        inventory.setItem(slot, item);
    }

    private void setNoDataItem(Inventory inventory, String message) {
        ItemStack item = new ItemStack(Material.BARRIER);
        item.editMeta(meta -> {
            meta.displayName(TextUtil.noItalic(TextUtil.color("<#ff4d4d><bold>ʙʀᴀᴋ ᴅᴀɴʏᴄʜ")));
            meta.lore(TextUtil.noItalicLore(List.of(
                    TextUtil.color(message)
            )));
        });

        inventory.setItem(22, item);
    }

    private String getPlaceColor(int place) {
        return switch (place) {
            case 1 -> "<#FFD35C><bold>";
            case 2 -> "<#D6D6D6><bold>";
            case 3 -> "<#CD7F32><bold>";
            default -> "<#ff9d47>";
        };
    }

    private String getPlaceDescription(int place) {
        return switch (place) {
            case 1 -> "<#FFD35C>★ Lider rankingu";
            case 2 -> "<#D6D6D6>★ Drugie miejsce";
            case 3 -> "<#CD7F32>★ Trzecie miejsce";
            default -> "<gray>Top graczy serwera";
        };
    }
}