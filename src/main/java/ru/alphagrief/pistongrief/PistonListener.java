package ru.alphagrief.pistongrief;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;

public final class PistonListener implements Listener {
    private final AlphaPistonGrief plugin;

    public PistonListener(AlphaPistonGrief plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onExtend(BlockPistonExtendEvent event) {
        if (!plugin.isEnabledForWorld(event.getBlock().getWorld().getName())) return;
        if (!plugin.getConfig().getBoolean("settings.allow-extension-across-regions", true)) return;
        if (shouldAllow(event.getBlocks(), event.getDirection(), false)) event.setCancelled(false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onRetract(BlockPistonRetractEvent event) {
        if (!plugin.isEnabledForWorld(event.getBlock().getWorld().getName())) return;
        if (!plugin.getConfig().getBoolean("settings.allow-retraction-across-regions", true)) return;
        if (shouldAllow(event.getBlocks(), event.getDirection(), true)) event.setCancelled(false);
    }

    private boolean shouldAllow(java.util.List<Block> moved, BlockFace direction, boolean retract) {
        boolean onlyCross = plugin.getConfig().getBoolean("settings.only-cross-region", true);
        BlockFace movement = retract ? direction.getOppositeFace() : direction;
        for (Block block : moved) {
            Block destination = block.getRelative(movement);
            if (!onlyCross || plugin.crossesRegionBoundary(block.getLocation(), destination.getLocation())) return true;
        }
        return false;
    }
}
