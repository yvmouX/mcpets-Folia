package fr.nocsy.mcpets.data.dialogs;

import fr.nocsy.mcpets.data.config.GlobalConfig;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Runtime compatibility gate for Paper / Folia native Dialog menus (MC 1.21.6+, protocol >= 771).
 *
 * <p>Deliberately avoids importing any {@code io.papermc.paper.dialog.*} types so servers running
 * older Paper/Folia builds (e.g. 1.21.4–1.21.5) never trigger {@link NoClassDefFoundError} when
 * falling back to classic chest GUIs.
 *
 * <p>Also detects Bedrock players (Floodgate API, Geyser API, and standard zero-MSB UUID fallback)
 * and pre-1.21.6 Java clients behind ViaVersion/ViaBackwards so they transparently receive the
 * classic chest GUI.
 */
public final class DialogSupport {

    /** Minecraft 1.21.6 protocol version (first client release supporting native Dialogs). */
    public static final int MIN_DIALOG_PROTOCOL = 771;

    private static final boolean API_AVAILABLE = detectDialogApi();

    // Cached soft-reflection hooks resolved lazily on first player check (zero compile-time dependency)
    private static volatile boolean floodgateChecked;
    private static volatile Method floodgateInstanceMethod;
    private static volatile Method floodgateIsPlayerMethod;

    private static volatile boolean geyserChecked;
    private static volatile Method geyserApiMethod;
    private static volatile Method geyserIsBedrockMethod;

    private static volatile boolean viaChecked;
    private static volatile Method viaGetApiMethod;
    private static volatile Method viaGetPlayerVersionMethod;

    private DialogSupport() {
    }

    /**
     * Whether the running Paper/Folia server exposes the native Dialog API.
     */
    public static boolean isApiAvailable() {
        return API_AVAILABLE;
    }

    /**
     * Whether native Dialog menus should be used for the given player.
     */
    public static boolean shouldUseDialog(@Nullable final Player player) {
        if (!API_AVAILABLE) return false;
        if (player == null || !player.isOnline()) return false;
        if (!GlobalConfig.getInstance().isDialogMenuEnabled()) return false;
        if (isBedrockPlayer(player)) return false;
        return supportsDialogProtocol(player);
    }

    /**
     * Detect Bedrock Edition players via Floodgate API, Geyser API, or standard Floodgate UUID prefix.
     */
    public static boolean isBedrockPlayer(@NotNull final Player player) {
        final UUID uuid = player.getUniqueId();

        if (checkFloodgate(uuid)) {
            return true;
        }
        if (checkGeyser(uuid)) {
            return true;
        }
        return uuid.getMostSignificantBits() == 0L;
    }

    /**
     * Check whether the player's Minecraft client supports native Dialog packets (MC 1.21.6+ / protocol >= 771).
     * Checks ViaVersion first (if installed) for accurate client version behind ViaBackwards, then falls back
     * to Paper's {@link com.destroystokyo.paper.network.NetworkClient#getProtocolVersion()}.
     */
    public static boolean supportsDialogProtocol(@NotNull final Player player) {
        final int viaVersion = getViaVersionProtocol(player.getUniqueId());
        if (viaVersion > 0) {
            return viaVersion >= MIN_DIALOG_PROTOCOL;
        }
        try {
            final int protocol = player.getProtocolVersion();
            if (protocol > 0) {
                return protocol >= MIN_DIALOG_PROTOCOL;
            }
        } catch (final Throwable ignored) {
            // Non-Paper implementation or unavailable protocol query; allow showDialog try/catch fallback
        }
        return true;
    }

    private static boolean detectDialogApi() {
        try {
            Class.forName("io.papermc.paper.dialog.Dialog");
            Class.forName("io.papermc.paper.registry.data.dialog.DialogBase");
            Class.forName("io.papermc.paper.registry.data.dialog.type.DialogType");
            return true;
        } catch (final Throwable ignored) {
            return false;
        }
    }

    private static boolean checkFloodgate(@NotNull final UUID uuid) {
        if (!floodgateChecked) {
            try {
                final Class<?> apiClass = Class.forName("org.geysermc.floodgate.api.FloodgateApi");
                floodgateInstanceMethod = apiClass.getMethod("getInstance");
                floodgateIsPlayerMethod = apiClass.getMethod("isFloodgatePlayer", UUID.class);
            } catch (final Throwable ignored) {
                floodgateInstanceMethod = null;
                floodgateIsPlayerMethod = null;
            }
            floodgateChecked = true;
        }
        if (floodgateInstanceMethod == null || floodgateIsPlayerMethod == null) {
            return false;
        }
        try {
            final Object instance = floodgateInstanceMethod.invoke(null);
            return instance != null && Boolean.TRUE.equals(floodgateIsPlayerMethod.invoke(instance, uuid));
        } catch (final Throwable ignored) {
            return false;
        }
    }

    private static boolean checkGeyser(@NotNull final UUID uuid) {
        if (!geyserChecked) {
            try {
                final Class<?> apiClass = Class.forName("org.geysermc.geyser.api.GeyserApi");
                geyserApiMethod = apiClass.getMethod("api");
                geyserIsBedrockMethod = apiClass.getMethod("isBedrockPlayer", UUID.class);
            } catch (final Throwable ignored) {
                geyserApiMethod = null;
                geyserIsBedrockMethod = null;
            }
            geyserChecked = true;
        }
        if (geyserApiMethod == null || geyserIsBedrockMethod == null) {
            return false;
        }
        try {
            final Object api = geyserApiMethod.invoke(null);
            return api != null && Boolean.TRUE.equals(geyserIsBedrockMethod.invoke(api, uuid));
        } catch (final Throwable ignored) {
            return false;
        }
    }

    private static int getViaVersionProtocol(@NotNull final UUID uuid) {
        if (!viaChecked) {
            try {
                final Class<?> viaClass = Class.forName("com.viaversion.viaversion.api.Via");
                viaGetApiMethod = viaClass.getMethod("getAPI");
                final Class<?> apiClass = Class.forName("com.viaversion.viaversion.api.ViaAPI");
                viaGetPlayerVersionMethod = apiClass.getMethod("getPlayerVersion", UUID.class);
            } catch (final Throwable ignored) {
                viaGetApiMethod = null;
                viaGetPlayerVersionMethod = null;
            }
            viaChecked = true;
        }
        if (viaGetApiMethod == null || viaGetPlayerVersionMethod == null) {
            return -1;
        }
        try {
            final Object api = viaGetApiMethod.invoke(null);
            if (api == null) return -1;
            final Object version = viaGetPlayerVersionMethod.invoke(api, uuid);
            return version instanceof final Integer v ? v : -1;
        } catch (final Throwable ignored) {
            return -1;
        }
    }
}
