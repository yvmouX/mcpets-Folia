package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.menu.Items;
import cn.yvmou.ylib.menu.MenuItemSpec;
import cn.yvmou.ylib.utils.SafeYaml;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 配置驱动箱子菜单 {@code extra.*} 动态卡片、文案、空状态、底栏状态牌与材质回退表加载器。
 * 支持从磁盘配置覆盖内置默认配置，并随 {@code /mcpets reload} 热重载。
 */
public final class PetChestCardSpec {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private static final Map<String, Material> DEFAULT_FALLBACK_MATERIALS = Map.ofEntries(
            Map.entry("pt_menu:mcpets/ui_blank", Material.PAPER),
            Map.entry("pt_menu:mcpets/ui_btn_back", Material.ARROW),
            Map.entry("pt_menu:mcpets/ui_btn_prev", Material.SPECTRAL_ARROW),
            Map.entry("pt_menu:mcpets/ui_btn_next", Material.SPECTRAL_ARROW),
            Map.entry("pt_menu:mcpets/ui_btn_revoke", Material.RED_DYE),
            Map.entry("pt_menu:mcpets/ui_act_mount", Material.SADDLE),
            Map.entry("pt_menu:mcpets/ui_act_dismount", Material.IRON_BOOTS),
            Map.entry("pt_menu:mcpets/ui_act_carry", Material.LEAD),
            Map.entry("pt_menu:mcpets/ui_act_uncarry", Material.FEATHER),
            Map.entry("pt_menu:mcpets/ui_act_rename", Material.NAME_TAG),
            Map.entry("pt_menu:mcpets/ui_act_skins", Material.ARMOR_STAND),
            Map.entry("pt_menu:mcpets/ui_act_inv", Material.CHEST),
            Map.entry("pt_menu:mcpets/ui_act_stick", Material.BLAZE_ROD),
            Map.entry("pt_menu:mcpets/ui_act_disabled", Material.GRAY_DYE),
            Map.entry("pt_menu:mcpets/ui_badge_active", Material.LIME_DYE),
            Map.entry("pt_menu:mcpets/ui_empty_list", Material.BARRIER)
    );

    private final Map<String, Material> fallbackMaterials;
    private final Map<String, String> labels;
    private final Map<String, String> messages;
    private final Map<String, Items> emptyHints;
    private final Map<String, CardFormat> cardFormats;
    private final ActiveSummarySpec activeSummary;

    private PetChestCardSpec(
            final Map<String, Material> fallbackMaterials,
            final Map<String, String> labels,
            final Map<String, String> messages,
            final Map<String, Items> emptyHints,
            final Map<String, CardFormat> cardFormats,
            final ActiveSummarySpec activeSummary
    ) {
        this.fallbackMaterials = Map.copyOf(fallbackMaterials);
        this.labels = Map.copyOf(labels);
        this.messages = Map.copyOf(messages);
        this.emptyHints = Map.copyOf(emptyHints);
        this.cardFormats = Map.copyOf(cardFormats);
        this.activeSummary = activeSummary;
    }

    public static PetChestCardSpec loadAll(final Plugin plugin) {
        final Map<String, Material> fallbacks = new LinkedHashMap<>(DEFAULT_FALLBACK_MATERIALS);
        final Map<String, String> labels = new LinkedHashMap<>();
        final Map<String, String> messages = new LinkedHashMap<>();
        final Map<String, Items> emptyHints = new LinkedHashMap<>();
        final Map<String, CardFormat> formats = new LinkedHashMap<>();
        ActiveSummarySpec activeSummary = ActiveSummarySpec.DEFAULT;

        final Map<String, String> menuPaths = new LinkedHashMap<>();
        menuPaths.put(PetChestManager.MENU_ID_PETS, PetChestManager.PETS_CONFIG_PATH);
        menuPaths.put(PetChestManager.MENU_ID_MOUNTS, PetChestManager.MOUNTS_CONFIG_PATH);
        menuPaths.put(PetChestManager.MENU_ID_CATEGORIES, PetChestManager.CATEGORIES_CONFIG_PATH);
        menuPaths.put(PetChestManager.MENU_ID_INTERACTION, PetChestManager.INTERACTION_CONFIG_PATH);
        menuPaths.put(PetChestManager.MENU_ID_SKINS, PetChestManager.SKINS_CONFIG_PATH);

        for (final Map.Entry<String, String> entry : menuPaths.entrySet()) {
            final String menuId = entry.getKey();
            final String path = entry.getValue();
            final YamlConfiguration bundled = loadBundled(plugin, path);
            final YamlConfiguration disk = loadDisk(plugin, path);

            mergeFallbackMaterials(bundled, fallbacks);
            mergeFallbackMaterials(disk, fallbacks);

            mergeStringSection(bundled, "extra.labels", labels);
            mergeStringSection(disk, "extra.labels", labels);

            mergeStringSection(bundled, "extra.messages", messages);
            mergeStringSection(disk, "extra.messages", messages);

            final ActiveSummarySpec parsedSummary = parseActiveSummary(disk, bundled);
            if (parsedSummary != null) {
                activeSummary = parsedSummary;
            }

            final Items emptyHint = parseEmptyHint(plugin, disk, bundled);
            if (emptyHint != null) {
                emptyHints.put(menuId, emptyHint);
            }

            for (final String cardKey : List.of("pet-card", "mount-card", "category-card", "skin-card")) {
                final CardFormat fmt = parseCardFormat(disk, bundled, "extra." + cardKey);
                if (fmt != null) {
                    formats.put(menuId + ":" + cardKey, fmt);
                }
            }
        }

        return new PetChestCardSpec(fallbacks, labels, messages, emptyHints, formats, activeSummary);
    }

    public Material fallbackMaterial(final String ceId) {
        if (ceId == null || ceId.isBlank()) {
            return Material.PAPER;
        }
        String norm = ceId.trim().toLowerCase(Locale.ROOT);
        if (norm.startsWith("ce:")) {
            norm = norm.substring(3).trim();
        }
        return fallbackMaterials.getOrDefault(norm, Material.PAPER);
    }

    public String label(final String key, final String fallback) {
        return labels.getOrDefault(key, fallback);
    }

    public String message(final String key, final String fallback) {
        return messages.getOrDefault(key, fallback);
    }

    public @Nullable Items emptyHint(final String menuId) {
        return emptyHints.get(menuId);
    }

    public CardFormat cardFormat(final String menuId, final String cardKey) {
        return cardFormats.getOrDefault(menuId + ":" + cardKey, CardFormat.EMPTY);
    }

    public ActiveSummarySpec activeSummary() {
        return activeSummary;
    }

    public static Component parseRich(final String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }
        try {
            return MINI_MESSAGE.deserialize(text).decoration(TextDecoration.ITALIC, false);
        } catch (final Throwable ignored) {
            return Component.text(text).decoration(TextDecoration.ITALIC, false);
        }
    }

    public static String replaceVars(final String template, final Map<String, String> vars) {
        if (template == null || template.isEmpty() || vars == null || vars.isEmpty()) {
            return template == null ? "" : template;
        }
        final StringBuilder out = new StringBuilder(template.length() + 16);
        int i = 0;
        final int len = template.length();
        while (i < len) {
            final int open = template.indexOf('{', i);
            if (open < 0) {
                out.append(template, i, len);
                break;
            }
            out.append(template, i, open);
            final int close = template.indexOf('}', open + 1);
            if (close < 0) {
                out.append(template, open, len);
                break;
            }
            final String key = template.substring(open + 1, close);
            final String val = vars.get(key);
            if (val != null) {
                out.append(val);
            } else {
                out.append(template, open, close + 1);
            }
            i = close + 1;
        }
        return out.toString();
    }

    private static void mergeFallbackMaterials(@Nullable final YamlConfiguration yaml, final Map<String, Material> out) {
        if (yaml == null) {
            return;
        }
        final ConfigurationSection sec = yaml.getConfigurationSection("extra.fallback-materials");
        if (sec == null) {
            return;
        }
        for (final String key : sec.getKeys(false)) {
            final String matName = sec.getString(key);
            if (matName == null || matName.isBlank()) {
                continue;
            }
            final Material resolved = Items.resolve(matName);
            if (resolved != null) {
                out.put(key.trim().toLowerCase(Locale.ROOT), resolved);
            }
        }
    }

    private static void mergeStringSection(@Nullable final YamlConfiguration yaml,
                                           final String path,
                                           final Map<String, String> out) {
        if (yaml == null) {
            return;
        }
        final ConfigurationSection sec = yaml.getConfigurationSection(path);
        if (sec == null) {
            return;
        }
        for (final String key : sec.getKeys(false)) {
            if (sec.isString(key)) {
                out.put(key, sec.getString(key, ""));
            }
        }
    }

    private static @Nullable ActiveSummarySpec parseActiveSummary(@Nullable final YamlConfiguration disk,
                                                                  @Nullable final YamlConfiguration bundled) {
        final ConfigurationSection b = bundled == null ? null : bundled.getConfigurationSection("extra.active-summary");
        final ConfigurationSection d = disk == null ? null : disk.getConfigurationSection("extra.active-summary");
        if (b == null && d == null) {
            return null;
        }
        final String activeName = pickString(d, b, "active-name", ActiveSummarySpec.DEFAULT.activeName());
        final List<String> activeLore = pickListOrFallback(d, b, "active-lore", ActiveSummarySpec.DEFAULT.activeLore());
        final boolean activeGlow = d != null && d.contains("active-glow")
                ? d.getBoolean("active-glow", true)
                : (b == null || b.getBoolean("active-glow", true));
        final String emptyName = pickString(d, b, "empty-name", ActiveSummarySpec.DEFAULT.emptyName());
        final List<String> emptyLore = pickListOrFallback(d, b, "empty-lore", ActiveSummarySpec.DEFAULT.emptyLore());
        return new ActiveSummarySpec(activeName, activeLore, activeGlow, emptyName, emptyLore);
    }

    private static @Nullable Items parseEmptyHint(final Plugin plugin,
                                                  @Nullable final YamlConfiguration disk,
                                                  @Nullable final YamlConfiguration bundled) {
        final ConfigurationSection bundledSec = bundled == null ? null : bundled.getConfigurationSection("extra.empty-hint");
        final ConfigurationSection diskSec = disk == null ? null : disk.getConfigurationSection("extra.empty-hint");
        Items base = bundledSec == null ? null : MenuItemSpec.parseItem(plugin, bundledSec, null);
        if (diskSec != null) {
            base = MenuItemSpec.parseItem(plugin, diskSec, base);
        }
        return base;
    }

    private static @Nullable CardFormat parseCardFormat(@Nullable final YamlConfiguration disk,
                                                        @Nullable final YamlConfiguration bundled,
                                                        final String path) {
        final ConfigurationSection b = bundled == null ? null : bundled.getConfigurationSection(path);
        final ConfigurationSection d = disk == null ? null : disk.getConfigurationSection(path);
        if (b == null && d == null) {
            return null;
        }
        final boolean activeGlow = d != null && d.contains("active-glow")
                ? d.getBoolean("active-glow", true)
                : (b == null || b.getBoolean("active-glow", true));
        final String activePrefix = pickString(d, b, "active-prefix", "");
        final List<String> lore = pickList(d, b, "lore");
        final List<String> activeLore = pickList(d, b, "active-lore");
        final List<String> idleLore = pickList(d, b, "idle-lore");
        final List<String> readonlyLore = pickList(d, b, "readonly-lore");
        final List<String> availableLore = pickList(d, b, "available-lore");
        return new CardFormat(activeGlow, activePrefix, lore, activeLore, idleLore, readonlyLore, availableLore);
    }

    private static String pickString(@Nullable final ConfigurationSection primary,
                                     @Nullable final ConfigurationSection fallback,
                                     final String key,
                                     final String def) {
        if (primary != null && primary.isString(key)) {
            return primary.getString(key, def);
        }
        if (fallback != null && fallback.isString(key)) {
            return fallback.getString(key, def);
        }
        return def;
    }

    private static List<String> pickList(@Nullable final ConfigurationSection primary,
                                         @Nullable final ConfigurationSection fallback,
                                         final String key) {
        if (primary != null && primary.isList(key)) {
            return List.copyOf(primary.getStringList(key));
        }
        if (fallback != null && fallback.isList(key)) {
            return List.copyOf(fallback.getStringList(key));
        }
        return Collections.emptyList();
    }

    private static List<String> pickListOrFallback(@Nullable final ConfigurationSection primary,
                                                   @Nullable final ConfigurationSection fallback,
                                                   final String key,
                                                   final List<String> def) {
        if (primary != null && primary.isList(key)) {
            return List.copyOf(primary.getStringList(key));
        }
        if (fallback != null && fallback.isList(key)) {
            return List.copyOf(fallback.getStringList(key));
        }
        return def;
    }

    private static @Nullable YamlConfiguration loadBundled(@Nullable final Plugin plugin, final String path) {
        if (plugin == null) {
            return null;
        }
        try (InputStream in = plugin.getResource(path)) {
            if (in == null) {
                return null;
            }
            final YamlConfiguration yaml = new YamlConfiguration();
            yaml.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return yaml;
        } catch (final Exception ignored) {
            return null;
        }
    }

    private static @Nullable YamlConfiguration loadDisk(@Nullable final Plugin plugin, final String path) {
        if (plugin == null) {
            return null;
        }
        final File file = new File(plugin.getDataFolder(), path);
        if (!file.isFile()) {
            return null;
        }
        try {
            return SafeYaml.loadStrict(file);
        } catch (final Exception ignored) {
            return null;
        }
    }

    public record CardFormat(
            boolean activeGlow,
            String activePrefix,
            List<String> lore,
            List<String> activeLore,
            List<String> idleLore,
            List<String> readonlyLore,
            List<String> availableLore
    ) {
        public static final CardFormat EMPTY = new CardFormat(
                true, "", List.of(), List.of(), List.of(), List.of(), List.of());
    }

    public record ActiveSummarySpec(
            String activeName,
            List<String> activeLore,
            boolean activeGlow,
            String emptyName,
            List<String> emptyLore
    ) {
        public static final ActiveSummarySpec DEFAULT = new ActiveSummarySpec(
                "<bold><#52E585>当前出战 · {active_summary_name}</#52E585></bold>",
                List.of("<#FFD166>左键 <#9CA3AF>互动  <#6B7280>|  <#F87171>右键 <#9CA3AF>收回"),
                true,
                "<#9CA3AF>当前无出战伙伴</#9CA3AF>",
                List.of("<#6B7280>点击上方列表即可召唤</#6B7280>")
        );
    }
}
