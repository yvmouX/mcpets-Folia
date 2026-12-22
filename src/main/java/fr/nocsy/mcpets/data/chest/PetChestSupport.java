package fr.nocsy.mcpets.data.chest;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.data.Category;
import fr.nocsy.mcpets.data.CategoryType;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import fr.nocsy.mcpets.data.dialogs.DialogSupport;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Constructor;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Runtime compatibility gate for YLib 2.0 config-driven chest menus.
 *
 * <p>Deliberately avoids importing any {@code cn.yvmou.ylib.*} types so servers running
 * without YLib (or with {@code ChestMenu.Enabled: false}) cleanly fall back to
 * {@code DialogMenu} or classic Bukkit chest menus with zero {@link NoClassDefFoundError}.
 */
public final class PetChestSupport {

    private static final String MANAGER_CLASS = "fr.nocsy.mcpets.data.chest.PetChestManager";

    private static volatile PetChestBridge bridge;
    private static volatile boolean initialized;

    private PetChestSupport() {
    }

    /**
     * Whether the YLib 2.0 Menu v2 runtime is present and enabled on this server.
     */
    public static boolean isYLibAvailable() {
        try {
            if (Bukkit.getServer() == null || Bukkit.getPluginManager() == null) {
                return false;
            }
            if (!Bukkit.getPluginManager().isPluginEnabled("YLib")) {
                return false;
            }
            Class.forName("cn.yvmou.ylib.menu.Menus");
            return true;
        } catch (final Throwable ignored) {
            return false;
        }
    }

    public static boolean isInitialized() {
        return initialized && bridge != null;
    }

    /**
     * Whether config-driven YLib chest menus are currently active.
     */
    public static boolean isEnabled() {
        return GlobalConfig.getInstance().isChestMenuEnabled() && bridge != null && isYLibAvailable();
    }

    /**
     * Initialize and register all 5 config-driven chest menus when YLib is installed.
     */
    public static synchronized void init(@NotNull final MCPets plugin) {
        if (bridge != null) {
            return;
        }
        if (!isYLibAvailable()) {
            MCPets.getLog().info("[MCPets] YLib 2.0 not detected; config-driven chest menus will fall back to Dialog/legacy GUI.");
            return;
        }
        try {
            final Class<?> managerClass = Class.forName(MANAGER_CLASS);
            final Constructor<?> ctor = managerClass.getConstructor(Plugin.class);
            final PetChestBridge created = (PetChestBridge) ctor.newInstance(plugin);
            created.registerAll();
            bridge = created;
            initialized = true;
            MCPets.getLog().info("[MCPets] YLib 2.0 config-driven chest menus registered (5 menus).");
        } catch (final Throwable ex) {
            bridge = null;
            initialized = false;
            MCPets.getLog().log(Level.WARNING,
                    "[MCPets] Failed to initialize YLib chest menus; falling back to Dialog/legacy GUI.", ex);
        }
    }

    /**
     * Hot-reload all 5 chest menu YAML files and overlay/card specs.
     */
    public static synchronized void reload(@NotNull final MCPets plugin) {
        if (bridge == null) {
            if (GlobalConfig.getInstance().isChestMenuEnabled() && isYLibAvailable()) {
                init(plugin);
            }
            return;
        }
        try {
            bridge.reload();
        } catch (final Throwable ex) {
            MCPets.getLog().log(Level.WARNING, "[MCPets] Failed to reload YLib chest menus.", ex);
        }
    }

    /**
     * Cleanly unregister menus, listeners, and cached UI state during plugin disable.
     */
    public static synchronized void shutdown() {
        final PetChestBridge current = bridge;
        bridge = null;
        initialized = false;
        if (current != null) {
            try {
                current.shutdown();
            } catch (final Throwable ex) {
                MCPets.getLog().log(Level.WARNING, "[MCPets] Error while shutting down YLib chest menus.", ex);
            }
        }
    }

    public static void clearPlayer(@Nullable final UUID playerId) {
        final PetChestBridge current = bridge;
        if (current != null && playerId != null) {
            current.clearPlayer(playerId);
        }
    }

    private static boolean isBedrockViewer(@NotNull final Player viewer, @Nullable final PetChestBridge current) {
        if (DialogSupport.isBedrockPlayer(viewer)) {
            return true;
        }
        return current != null && current.isBedrock(viewer);
    }

    public static boolean openPets(@NotNull final Player viewer,
                                   @NotNull final Player targetOwner,
                                   @Nullable final Category filterCategory,
                                   final int page) {
        final PetChestBridge current = bridge;
        if (current == null || !GlobalConfig.getInstance().isChestMenuEnabled() || isBedrockViewer(viewer, current)) {
            return false;
        }
        try {
            return current.openPets(viewer, targetOwner, filterCategory, page);
        } catch (final Throwable ex) {
            MCPets.getLog().log(Level.WARNING, "[MCPets] Error opening chest pets menu; falling back.", ex);
            return false;
        }
    }

    public static boolean openMounts(@NotNull final Player viewer,
                                     @NotNull final Player targetOwner,
                                     final int page) {
        final PetChestBridge current = bridge;
        if (current == null || !GlobalConfig.getInstance().isChestMenuEnabled() || isBedrockViewer(viewer, current)) {
            return false;
        }
        try {
            return current.openMounts(viewer, targetOwner, page);
        } catch (final Throwable ex) {
            MCPets.getLog().log(Level.WARNING, "[MCPets] Error opening chest mounts menu; falling back.", ex);
            return false;
        }
    }

    public static boolean openCategories(@NotNull final Player viewer,
                                         @Nullable final CategoryType filterType,
                                         final int page) {
        final PetChestBridge current = bridge;
        if (current == null || !GlobalConfig.getInstance().isChestMenuEnabled() || isBedrockViewer(viewer, current)) {
            return false;
        }
        try {
            return current.openCategories(viewer, filterType, page);
        } catch (final Throwable ex) {
            MCPets.getLog().log(Level.WARNING, "[MCPets] Error opening chest categories menu; falling back.", ex);
            return false;
        }
    }

    public static boolean openInteraction(@NotNull final Player viewer,
                                          @NotNull final Pet pet,
                                          final boolean isMount,
                                          final boolean commandMode) {
        final PetChestBridge current = bridge;
        if (current == null || !GlobalConfig.getInstance().isChestMenuEnabled() || isBedrockViewer(viewer, current)) {
            return false;
        }
        try {
            return current.openInteraction(viewer, pet, isMount, commandMode);
        } catch (final Throwable ex) {
            MCPets.getLog().log(Level.WARNING, "[MCPets] Error opening chest interaction menu; falling back.", ex);
            return false;
        }
    }

    public static boolean openSkins(@NotNull final Player viewer,
                                    @NotNull final Pet pet,
                                    final int page) {
        final PetChestBridge current = bridge;
        if (current == null || !GlobalConfig.getInstance().isChestMenuEnabled() || isBedrockViewer(viewer, current)) {
            return false;
        }
        try {
            return current.openSkins(viewer, pet, page);
        } catch (final Throwable ex) {
            MCPets.getLog().log(Level.WARNING, "[MCPets] Error opening chest skins menu; falling back.", ex);
            return false;
        }
    }
}
