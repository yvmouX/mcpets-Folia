package fr.nocsy.mcpets.utils;

import fr.nocsy.mcpets.MCPets;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.util.concurrent.TimeUnit;

/**
 * Native Folia / Paper 26.3 region-aware scheduling utilities.
 */
public final class FoliaScheduler {

    private FoliaScheduler() {
    }

    private static MCPets plugin() {
        return MCPets.getInstance();
    }

    public static ScheduledTask runGlobal(final Runnable task) {
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        return Bukkit.getGlobalRegionScheduler().run(plugin, t -> task.run());
    }

    public static ScheduledTask runGlobalLater(final Runnable task, final long delayTicks) {
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        if (delayTicks <= 0L) {
            return Bukkit.getGlobalRegionScheduler().run(plugin, t -> task.run());
        }
        return Bukkit.getGlobalRegionScheduler().runDelayed(plugin, t -> task.run(), delayTicks);
    }

    public static ScheduledTask runGlobalTimer(final Runnable task, final long delayTicks, final long periodTicks) {
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        return Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                plugin,
                t -> task.run(),
                Math.max(1L, delayTicks),
                Math.max(1L, periodTicks)
        );
    }

    public static ScheduledTask runAsync(final Runnable task) {
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        return Bukkit.getAsyncScheduler().runNow(plugin, t -> task.run());
    }

    public static ScheduledTask runAsyncLater(final Runnable task, final long delayTicks) {
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        final long delayMs = Math.max(1L, delayTicks) * 50L;
        return Bukkit.getAsyncScheduler().runDelayed(plugin, t -> task.run(), delayMs, TimeUnit.MILLISECONDS);
    }

    public static ScheduledTask runAsyncTimer(final Runnable task, final long delayTicks, final long periodTicks) {
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        final long delayMs = Math.max(1L, delayTicks) * 50L;
        final long periodMs = Math.max(1L, periodTicks) * 50L;
        return Bukkit.getAsyncScheduler().runAtFixedRate(plugin, t -> task.run(), delayMs, periodMs, TimeUnit.MILLISECONDS);
    }

    /**
     * Execute immediately if the current thread owns the entity's region (or during shutdown),
     * otherwise schedule on the entity's owning region thread.
     */
    public static void runEntity(final Entity entity, final Runnable task) {
        if (entity == null) return;
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled() || Bukkit.isOwnedByCurrentRegion(entity)) {
            task.run();
            return;
        }
        entity.getScheduler().run(plugin, t -> task.run(), null);
    }

    /**
     * Always schedule on the entity's owning region thread (next tick).
     */
    public static ScheduledTask runEntityNextTick(final Entity entity, final Runnable task) {
        return runEntityNextTick(entity, task, null);
    }

    public static ScheduledTask runEntityNextTick(final Entity entity, final Runnable task, final Runnable retired) {
        if (entity == null) return null;
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        return entity.getScheduler().run(plugin, t -> task.run(), retired);
    }

    public static ScheduledTask runEntityLater(final Entity entity, final Runnable task, final long delayTicks) {
        return runEntityLater(entity, task, null, delayTicks);
    }

    public static ScheduledTask runEntityLater(final Entity entity, final Runnable task, final Runnable retired, final long delayTicks) {
        if (entity == null) return null;
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        if (delayTicks <= 0L) {
            return entity.getScheduler().run(plugin, t -> task.run(), retired);
        }
        return entity.getScheduler().runDelayed(plugin, t -> task.run(), retired, delayTicks);
    }

    public static ScheduledTask runEntityTimer(final Entity entity, final Runnable task, final Runnable retired, final long delayTicks, final long periodTicks) {
        if (entity == null) return null;
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        return entity.getScheduler().runAtFixedRate(
                plugin,
                t -> task.run(),
                retired,
                Math.max(1L, delayTicks),
                Math.max(1L, periodTicks)
        );
    }

    /**
     * Execute immediately if the current thread owns the location's region (or during shutdown),
     * otherwise schedule on the region thread owning {@code loc}.
     */
    public static void runRegion(final Location loc, final Runnable task) {
        if (loc == null || loc.getWorld() == null) return;
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled() || Bukkit.isOwnedByCurrentRegion(loc)) {
            task.run();
            return;
        }
        Bukkit.getRegionScheduler().run(plugin, loc, t -> task.run());
    }

    public static ScheduledTask runRegionLater(final Location loc, final Runnable task, final long delayTicks) {
        if (loc == null || loc.getWorld() == null) return null;
        final MCPets plugin = plugin();
        if (plugin == null || !plugin.isEnabled()) return null;
        if (delayTicks <= 0L) {
            return Bukkit.getRegionScheduler().run(plugin, loc, t -> task.run());
        }
        return Bukkit.getRegionScheduler().runDelayed(plugin, loc, t -> task.run(), delayTicks);
    }

    public static void cancelAll() {
        final MCPets plugin = plugin();
        if (plugin == null) return;
        Bukkit.getGlobalRegionScheduler().cancelTasks(plugin);
        Bukkit.getAsyncScheduler().cancelTasks(plugin);
    }
}
