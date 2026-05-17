package pl.blackcode.honeybeartopki.service;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import pl.blackcode.honeybeartopki.util.TextUtil;

import java.io.File;

public final class MessageService {

    private final JavaPlugin plugin;
    private YamlConfiguration messages;

    public MessageService(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        this.messages = YamlConfiguration.loadConfiguration(file);
    }

    public String get(String path) {
        return messages.getString(path, "<#ff4d4d>Brak wiadomości: " + path);
    }

    public void send(CommandSender sender, String path, String... placeholders) {
        String prefix = get("prefix");
        String message = get(path);

        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            message = message.replace(placeholders[i], placeholders[i + 1]);
        }

        sender.sendMessage(TextUtil.color(prefix + message));
    }
}