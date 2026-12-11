package gg.chaossmp.riftinfo;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class RiftInfoPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private String riftIp = "riftsmpgood.falixsrv.me";
    private int riftPort = 25565;
    private List<String> infoLines = Collections.emptyList();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();

        var command = getCommand("riftsmp");
        if (command != null) {
            command.setExecutor(this);
            command.setTabCompleter(this);
        }

        getLogger().info("RiftInfo включён. Целевой IP Rift SMP: " + riftIp + ":" + riftPort);
    }

    private void loadSettings() {
        reloadConfig();
        String configuredIp = getConfig().getString("rift-smp.ip", "riftsmpgood.falixsrv.me");
        riftIp = (configuredIp == null || configuredIp.isBlank()) ? "riftsmpgood.falixsrv.me" : configuredIp.trim();
        riftPort = getConfig().getInt("rift-smp.port", 25565);

        List<String> lines = getConfig().getStringList("rift-smp.info-lines");
        if (lines.isEmpty()) {
            infoLines = List.of(
                    "<dark_purple>----------------------------------------</dark_purple>",
                    "<bold><light_purple>RIFT SMP</bold> <gray>- новый параллельный сервер</gray>",
                    "<gray>IP сервера: <yellow><click:copy_to_clipboard:'{ip}'><hover:show_text:'<green>Нажмите, чтобы скопировать IP'>{ip}</hover></click></yellow>",
                    "<gray>Особенности: <red>хардкор (бан на 1 день за смерть)</red>, <gold>орбиталки</gold>, <aqua>полная свобода действий</aqua>.",
                    "<dark_purple>----------------------------------------</dark_purple>"
            );
        } else {
            infoLines = lines;
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload") && sender.hasPermission("riftsmp.admin")) {
            loadSettings();
            sender.sendMessage(miniMessage.deserialize("<green>Конфигурация RiftInfo перезагружена."));
            return true;
        }

        String addressText = (riftPort == 25565) ? riftIp : (riftIp + ":" + riftPort);
        for (String line : infoLines) {
            String formatted = line
                    .replace("{ip}", addressText)
                    .replace("{host}", riftIp)
                    .replace("{port}", String.valueOf(riftPort));
            sender.sendMessage(miniMessage.deserialize(formatted));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && sender.hasPermission("riftsmp.admin")) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            if ("reload".startsWith(prefix)) {
                return List.of("reload");
            }
        }
        return Collections.emptyList();
    }
}
