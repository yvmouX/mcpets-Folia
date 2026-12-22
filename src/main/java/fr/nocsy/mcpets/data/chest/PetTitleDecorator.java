package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.bedrock.BedrockClients;
import cn.yvmou.ylib.hook.CraftEngineFacade;
import cn.yvmou.ylib.menu.MenuContext;
import cn.yvmou.ylib.menu.spi.MenuBackground;
import cn.yvmou.ylib.menu.spi.MenuTitleDecorator;
import cn.yvmou.ylib.utils.SafeYaml;
import fr.nocsy.mcpets.data.dialogs.DialogSupport;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCPets 10 行全屏 4-tile 2× HD 底板标题装饰器（零编译依赖软反射，全配置外置）：
 * <ul>
 *   <li>读取 5 份 {@code gui/chest_*.yml} 中的 {@code extra.ui-overlay}，支持 {@code /mcpets reload} 热重载；</li>
 *   <li>通过 CraftEngine {@code FontManager} 拼装 4 切片底板（tl / tr / bl / br）；</li>
 *   <li>基岩客户端、未安装 CraftEngine 或配置禁用时自动返回 {@code null}，由 YLib 回退纯文本标题。</li>
 * </ul>
 */
public final class PetTitleDecorator implements MenuTitleDecorator {

    private static final Map<String, String> MENU_FILES = Map.of(
            PetChestManager.MENU_ID_PETS, PetChestManager.PETS_CONFIG_PATH,
            PetChestManager.MENU_ID_MOUNTS, PetChestManager.MOUNTS_CONFIG_PATH,
            PetChestManager.MENU_ID_CATEGORIES, PetChestManager.CATEGORIES_CONFIG_PATH,
            PetChestManager.MENU_ID_INTERACTION, PetChestManager.INTERACTION_CONFIG_PATH,
            PetChestManager.MENU_ID_SKINS, PetChestManager.SKINS_CONFIG_PATH
    );

    private final Plugin plugin;
    private final Map<String, OverlaySpec> specs = new ConcurrentHashMap<>();
    private final Map<String, ResolvedGlyph> glyphCache = new ConcurrentHashMap<>();
    private final Map<Integer, String> offsetStringCache = new ConcurrentHashMap<>();
    private volatile CeFontHandles fontHandles;
    private volatile boolean reflectionAttempted;

    public PetTitleDecorator(final Plugin plugin) {
        this.plugin = plugin;
        reload();
    }

    /** 重新读取 5 份菜单配置中的 {@code extra.ui-overlay} 并清空字体缓存。 */
    public void reload() {
        specs.clear();
        clearFontCache();
        for (final Map.Entry<String, String> entry : MENU_FILES.entrySet()) {
            final YamlConfiguration yaml = loadMenuYaml(entry.getValue());
            if (yaml == null) {
                continue;
            }
            final ConfigurationSection overlay = yaml.getConfigurationSection("extra.ui-overlay");
            final OverlaySpec spec = OverlaySpec.fromSection(overlay);
            if (spec != null && spec.enabled) {
                specs.put(entry.getKey(), spec);
            }
        }
    }

    /** CraftEngine 热重载后清空反射与码点缓存，避免资源包刷新后字形错位。 */
    public void clearFontCache() {
        glyphCache.clear();
        offsetStringCache.clear();
        fontHandles = null;
        reflectionAttempted = false;
    }

    /**
     * 判断当前玩家查看指定菜单时是否激活了 4 切片底板。
     * 激活时 {@code Menus.titleUpdater} 必须返回 {@code true} 跳过 {@code InventoryView#setTitle(String)}，
     * 避免 Paper 26.3 剥离 Adventure 自定义字体并破坏虚拟下半区背包。
     */
    public boolean isOverlayActive(@Nullable final Player viewer, @Nullable final String menuKey) {
        if (viewer == null || menuKey == null || menuKey.isBlank()) {
            return false;
        }
        if (!CraftEngineFacade.isAvailable() || isBedrock(viewer)) {
            return false;
        }
        final OverlaySpec spec = specs.get(menuKey);
        return spec != null && spec.enabled;
    }

    static boolean isBedrock(@Nullable final Player viewer) {
        if (viewer == null) {
            return false;
        }
        return BedrockClients.isBedrock(viewer) || DialogSupport.isBedrockPlayer(viewer);
    }

    @Override
    public @Nullable Object decorate(
            final Player viewer,
            @Nullable final Object baseComponent,
            @Nullable final String legacyTitle,
            @Nullable final MenuBackground background,
            final MenuContext ctx
    ) {
        if (viewer == null || ctx == null || ctx.menu() == null || ctx.menu().definition() == null) {
            return null;
        }
        if (!CraftEngineFacade.isAvailable() || isBedrock(viewer)) {
            return null;
        }
        final OverlaySpec spec = specs.get(ctx.menu().definition().key());
        if (spec == null || !spec.enabled) {
            return null;
        }
        final CeFontHandles ce = resolveFontHandles();
        if (ce == null) {
            return null;
        }

        final ResolvedGlyph tl = resolveGlyph(ce, spec.tileTl);
        final ResolvedGlyph tr = resolveGlyph(ce, spec.tileTr);
        final ResolvedGlyph bl = resolveGlyph(ce, spec.tileBl);
        final ResolvedGlyph br = resolveGlyph(ce, spec.tileBr);
        if (tl == null || tr == null || bl == null || br == null) {
            return null;
        }

        final TextComponent.Builder out = Component.text();
        appendShift(out, ce, spec.shift);
        int cursorX = 0;

        out.append(Component.text(tl.glyph).color(NamedTextColor.WHITE).font(tl.font));
        cursorX += spec.tileAdvance;

        appendShift(out, ce, spec.tileWidth - cursorX);
        cursorX = spec.tileWidth;
        out.append(Component.text(tr.glyph).color(NamedTextColor.WHITE).font(tr.font));
        cursorX += spec.tileAdvance;

        appendShift(out, ce, -cursorX);
        cursorX = 0;
        out.append(Component.text(bl.glyph).color(NamedTextColor.WHITE).font(bl.font));
        cursorX += spec.tileAdvance;

        appendShift(out, ce, spec.tileWidth - cursorX);
        out.append(Component.text(br.glyph).color(NamedTextColor.WHITE).font(br.font));
        return out.build();
    }

    private void appendShift(final TextComponent.Builder out, final CeFontHandles ce, final int shift) {
        if (shift == 0) {
            return;
        }
        final String raw = offsetStringCache.computeIfAbsent(shift, s -> {
            try {
                final Object res = ce.createRawOffsets.invoke(ce.fontManager, Integer.valueOf(s));
                return res == null ? "" : String.valueOf(res);
            } catch (final Throwable ignored) {
                return "";
            }
        });
        if (!raw.isEmpty()) {
            out.append(Component.text(raw).font(ce.offsetFont));
        }
    }

    private @Nullable ResolvedGlyph resolveGlyph(final CeFontHandles ce, @Nullable final String imageId) {
        if (imageId == null || imageId.isBlank()) {
            return null;
        }
        final String trimmed = imageId.trim();
        final ResolvedGlyph cached = glyphCache.get(trimmed);
        if (cached != null) {
            return cached;
        }
        try {
            final Object key = ce.keyOf.invoke(null, trimmed);
            final Object opt = ce.bitmapImageById.invoke(ce.fontManager, key);
            final Object img = (opt instanceof final Optional<?> o) ? o.orElse(null) : opt;
            if (img == null) {
                return null;
            }
            final Object imgFontKey = img.getClass().getMethod("font").invoke(img);
            final String imgFontStr = String.valueOf(ce.keyAsString.invoke(imgFontKey));
            final int codepoint = ((Number) img.getClass().getMethod("codepointAt", int.class, int.class)
                    .invoke(img, Integer.valueOf(0), Integer.valueOf(0))).intValue();
            final ResolvedGlyph resolved = new ResolvedGlyph(Key.key(imgFontStr), new String(Character.toChars(codepoint)));
            glyphCache.put(trimmed, resolved);
            return resolved;
        } catch (final Throwable ignored) {
            return null;
        }
    }

    private @Nullable CeFontHandles resolveFontHandles() {
        final CeFontHandles existing = this.fontHandles;
        if (existing != null) {
            return existing;
        }
        if (reflectionAttempted) {
            return null;
        }
        synchronized (this) {
            if (this.fontHandles != null) {
                return this.fontHandles;
            }
            if (reflectionAttempted) {
                return null;
            }
            reflectionAttempted = true;
            try {
                final Plugin cePlugin = Bukkit.getPluginManager().getPlugin("CraftEngine");
                final ClassLoader cl = cePlugin != null ? cePlugin.getClass().getClassLoader() : getClass().getClassLoader();
                final Class<?> keyClass = Class.forName("net.momirealms.craftengine.core.util.Key", true, cl);
                final Method keyOf = keyClass.getMethod("of", String.class);
                final Method keyAsString = keyClass.getMethod("asString");
                final Class<?> ceClass = Class.forName("net.momirealms.craftengine.core.plugin.CraftEngine", true, cl);
                final Object ceInstance = ceClass.getMethod("instance").invoke(null);
                final Object fm = ceClass.getMethod("fontManager").invoke(ceInstance);
                Method bitmapById = null;
                for (final Method m : fm.getClass().getMethods()) {
                    if (m.getName().equals("bitmapImageById") && m.getParameterCount() == 1) {
                        bitmapById = m;
                        break;
                    }
                }
                if (bitmapById == null) {
                    return null;
                }
                final Method createRawOffsets = fm.getClass().getMethod("createRawOffsets", int.class);
                Method offsetFontMethod = null;
                for (final Method m : fm.getClass().getMethods()) {
                    if ((m.getName().equals("offsetFont") || m.getName().equals("defaultOffsetFont"))
                            && m.getParameterCount() == 0) {
                        offsetFontMethod = m;
                        break;
                    }
                }
                String offsetFontStr = "craftengine:offset";
                if (offsetFontMethod != null) {
                    Object fk = offsetFontMethod.invoke(fm);
                    if (fk != null) {
                        if (!keyClass.isInstance(fk)) {
                            fk = fk.getClass().getMethod("font").invoke(fk);
                        }
                        if (fk != null) {
                            offsetFontStr = String.valueOf(keyAsString.invoke(fk));
                        }
                    }
                }
                this.fontHandles = new CeFontHandles(fm, keyOf, keyAsString, bitmapById, createRawOffsets, Key.key(offsetFontStr));
                return this.fontHandles;
            } catch (final Throwable ignored) {
                return null;
            }
        }
    }

    private @Nullable YamlConfiguration loadMenuYaml(final String relativePath) {
        if (plugin == null) {
            return null;
        }
        final File disk = new File(plugin.getDataFolder(), relativePath);
        if (disk.isFile()) {
            try {
                return SafeYaml.loadStrict(disk);
            } catch (final Exception ignored) {
            }
        }
        try (InputStream in = plugin.getResource(relativePath)) {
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

    private record ResolvedGlyph(Key font, String glyph) {
    }

    private record CeFontHandles(
            Object fontManager,
            Method keyOf,
            Method keyAsString,
            Method bitmapImageById,
            Method createRawOffsets,
            Key offsetFont
    ) {
    }

    private record OverlaySpec(
            boolean enabled,
            int shift,
            int tileWidth,
            int tileAdvance,
            String tileTl,
            String tileTr,
            String tileBl,
            String tileBr
    ) {
        static @Nullable OverlaySpec fromSection(@Nullable final ConfigurationSection sec) {
            if (sec == null) {
                return null;
            }
            final String tl = sec.getString("tiles.tl", "");
            final String tr = sec.getString("tiles.tr", "");
            final String bl = sec.getString("tiles.bl", "");
            final String br = sec.getString("tiles.br", "");
            if (tl.isBlank() || tr.isBlank() || bl.isBlank() || br.isBlank()) {
                return null;
            }
            return new OverlaySpec(
                    sec.getBoolean("enabled", true),
                    sec.getInt("shift", -48),
                    sec.getInt("tile-width", 128),
                    sec.getInt("tile-advance", 129),
                    tl.trim(),
                    tr.trim(),
                    bl.trim(),
                    br.trim()
            );
        }
    }
}
