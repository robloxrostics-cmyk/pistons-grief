package ru.alphagrief.pistongrief;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.stream.Collectors;

public final class AlphaPistonGrief extends JavaPlugin {
    private RegionQuery query;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        query = container.createQuery();
        getServer().getPluginManager().registerEvents(new PistonListener(this), this);
        getLogger().info("AlphaPistonGrief enabled. WorldGuard integration active.");
    }

    public boolean isEnabledForWorld(String world) {
        if (!getConfig().getBoolean("settings.enabled", true)) return false;
        var worlds = getConfig().getStringList("settings.worlds");
        return worlds.isEmpty() || worlds.contains(world);
    }

    public boolean crossesRegionBoundary(Location from, Location to) {
        Set<String> a = query.getApplicableRegions(BukkitAdapter.adapt(from))
                .getRegions().stream().map(r -> r.getId().toLowerCase()).collect(Collectors.toSet());
        Set<String> b = query.getApplicableRegions(BukkitAdapter.adapt(to))
                .getRegions().stream().map(r -> r.getId().toLowerCase()).collect(Collectors.toSet());
        return !a.equals(b) && (!a.isEmpty() || !b.isEmpty());
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("apg")) return false;
        if (!sender.hasPermission("alphapistongrief.admin")) {
            sender.sendMessage(color(getConfig().getString("messages.prefix", "") +
                    getConfig().getString("messages.no-permission", "&cНедостаточно прав.")));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(color(getConfig().getString("messages.prefix", "") +
                    getConfig().getString("messages.reloaded", "&aГотово.")));
            return true;
        }
        sender.sendMessage(color("&6AlphaPistonGrief &8» &7Использование: &f/apg reload"));
        return true;
    }
}
