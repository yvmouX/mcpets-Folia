package fr.nocsy.mcpets.compat;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * Zero compile-time dependency soft-reflection bridge for CraftEngine custom items.
 */
public final class CraftEngineCompat {

    private static volatile boolean initialized = false;
    private static volatile Method byIdMethod;
    private static volatile Method buildBukkitItemMethod;

    private CraftEngineCompat() {
    }

    /**
     * Build a fresh clone of a CraftEngine custom item by its namespaced ID (e.g. {@code pt_other:item/pet_icon_maodie_cat}).
     * Returns {@code null} if CraftEngine is absent, not loaded yet, or the item ID is unknown.
     */
    public static @Nullable ItemStack buildItem(@Nullable final String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return null;
        }
        if (!Bukkit.getPluginManager().isPluginEnabled("CraftEngine")) {
            return null;
        }
        if (!ensureResolved()) {
            return null;
        }
        try {
            final Object definition = byIdMethod.invoke(null, itemId.trim());
            if (definition == null) {
                return null;
            }
            if (buildBukkitItemMethod == null) {
                buildBukkitItemMethod = definition.getClass().getMethod("buildBukkitItem");
            }
            final Object result = buildBukkitItemMethod.invoke(definition);
            if (result instanceof final ItemStack stack && !stack.getType().isAir()) {
                return stack.clone();
            }
        } catch (final Throwable ignored) {
            return null;
        }
        return null;
    }

    private static boolean ensureResolved() {
        if (initialized) {
            return byIdMethod != null;
        }
        synchronized (CraftEngineCompat.class) {
            if (initialized) {
                return byIdMethod != null;
            }
            try {
                final Class<?> apiClass = Class.forName("net.momirealms.craftengine.bukkit.api.CraftEngineItems");
                byIdMethod = apiClass.getMethod("byId", String.class);
            } catch (final Throwable ignored) {
                byIdMethod = null;
            }
            initialized = true;
            return byIdMethod != null;
        }
    }
}
