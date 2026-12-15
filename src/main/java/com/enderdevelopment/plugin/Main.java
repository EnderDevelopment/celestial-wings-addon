package com.enderdevelopment.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;

/** Entry point: registers the listener, the /animalraces command and the race manager. */
public final class Main extends JavaPlugin implements CommandExecutor, TabCompleter {
    private RaceManager raceManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        raceManager = new RaceManager(this);
        getServer().getPluginManager().registerEvents(new RaceListener(this, raceManager), this);
        org.bukkit.command.PluginCommand command = getCommand("animalraces");
        if (command != null) {
            command.setExecutor(this);
            command.setTabCompleter(this);
        }
        getLogger().info("AnimalRaces enabled with six permanent races.");
    }

    @Override
    public void onDisable() {
        saveConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("open")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Only players can open the race menu.", NamedTextColor.RED));
                return true;
            }
            if (!sender.hasPermission("animalraces.use")) {
                sender.sendMessage(Component.text("You need animalraces.use.", NamedTextColor.RED));
                return true;
            }
            RaceMenu.open(player, raceManager);
            return true;
        }
        if (!sender.hasPermission("animalraces.admin")) {
            sender.sendMessage(Component.text("You need animalraces.admin.", NamedTextColor.RED));
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "list" -> sender.sendMessage(Component.text("Races: " + Arrays.stream(Race.values())
                    .map(Race::displayName).reduce((a, b) -> a + ", " + b).orElse(""), NamedTextColor.GREEN));
            case "reload" -> {
                reloadConfig();
                sender.sendMessage(Component.text("AnimalRaces config reloaded.", NamedTextColor.GREEN));
            }
            case "set" -> setRace(sender, args);
            case "clear" -> clearRace(sender, args);
            default -> sender.sendMessage(Component.text("Usage: /animalraces [open|list|set|clear|reload]", NamedTextColor.YELLOW));
        }
        return true;
    }

    private void setRace(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(Component.text("Usage: /animalraces set <player> <race>", NamedTextColor.YELLOW));
            return;
        }
        Player target = getServer().getPlayerExact(args[1]);
        Race race = Race.fromName(args[2]);
        if (target == null || race == null) {
            sender.sendMessage(Component.text("Player must be online and race must be valid.", NamedTextColor.RED));
            return;
        }
        raceManager.setRace(target.getUniqueId(), race);
        raceManager.applyRace(target);
        sender.sendMessage(Component.text("Assigned " + race.displayName() + " to " + target.getName() + ".", NamedTextColor.GREEN));
        target.sendMessage(Component.text("An admin set your race to " + race.displayName() + ".", NamedTextColor.GREEN));
    }

    private void clearRace(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /animalraces clear <player>", NamedTextColor.YELLOW));
            return;
        }
        Player target = getServer().getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("That player must be online.", NamedTextColor.RED));
            return;
        }
        raceManager.setRace(target.getUniqueId(), null);
        raceManager.clearRaceEffects(target);
        sender.sendMessage(Component.text("Cleared the race of " + target.getName() + ".", NamedTextColor.GREEN));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("open", "list", "set", "clear", "reload").stream()
                    .filter(value -> value.startsWith(args[0].toLowerCase())).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            return null;
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            return Arrays.stream(Race.values()).map(Race::name)
                    .filter(value -> value.toLowerCase().startsWith(args[2].toLowerCase())).toList();
        }
        return List.of();
    }
}
