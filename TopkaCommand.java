package pl.blackcode.honeybeartopki.command;

import net.kyori.adventure.title.Title;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pl.blackcode.honeybeartopki.gui.TopGuiService;
import pl.blackcode.honeybeartopki.service.MessageService;
import pl.blackcode.honeybeartopki.util.TextUtil;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TopkaCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;
    private final MessageService messages;
    private final TopGuiService topGuiService;

    public TopkaCommand(JavaPlugin plugin, MessageService messages, TopGuiService topGuiService) {
        this.plugin = plugin;
        this.messages = messages;
        this.topGuiService = topGuiService;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Ta komenda jest tylko dla gracza.");
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("reload")) {
            if (!player.hasPermission("honeybear.topka.*")) {
                messages.send(player, "no-permission");
                return true;
            }

            plugin.reloadConfig();
            messages.reload();

            messages.send(player, "reload-success");

            player.showTitle(Title.title(
                    TextUtil.color("<#7DFF26><bold>ᴘʀᴢᴇʟᴀᴅᴏᴡᴀɴᴏ"),
                    TextUtil.color("<gray>HoneyBear-Topki"),
                    Title.Times.times(
                            Duration.ofMillis(150),
                            Duration.ofMillis(1500),
                            Duration.ofMillis(150)
                    )
            ));

            return true;
        }

        topGuiService.openMain(player);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!(sender instanceof Player player)) {
            return List.of();
        }

        if (args.length == 1 && player.hasPermission("honeybear.topka.*")) {
            return filter(List.of("reload"), args[0]);
        }

        return List.of();
    }

    private List<String> filter(List<String> values, String typed) {
        String lowerTyped = typed.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();

        for (String value : values) {
            if (value.toLowerCase(Locale.ROOT).startsWith(lowerTyped)) {
                result.add(value);
            }
        }

        return result;
    }
}