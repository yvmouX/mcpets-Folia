package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.menu.MenuBuilder;
import cn.yvmou.ylib.menu.MenuConfig;
import cn.yvmou.ylib.menu.MenuContainerType;
import cn.yvmou.ylib.menu.MenuDefinition;
import cn.yvmou.ylib.menu.MenuLayouts;
import cn.yvmou.ylib.menu.MenuTemplate;
import cn.yvmou.ylib.menu.Menus;
import cn.yvmou.ylib.menu.action.ActionResult;
import cn.yvmou.ylib.menu.internal.MenuConfigLoader;
import cn.yvmou.ylib.menu.yaml.YamlMenuLoader;
import cn.yvmou.ylib.menu.yaml.YamlMenuSpec;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.annotation.Annotation;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 校验 MCPets 5 套 10 行全屏配置驱动箱子菜单：
 * <ol>
 *   <li>Java 模板可被 YLib 2.0 布局解析器无告警构建（6+4 行 × 9 列）；</li>
 *   <li>5 份 {@code gui/chest_*.yml} 可通过 YLib {@code YamlMenuLoader} 与 {@code MenuConfigLoader}
 *       混合合并管线无任何告警解析；</li>
 *   <li>每份配置均启用 {@code hide-player-inventory: true} 且 4-tile {@code extra.ui-overlay} 完整；</li>
 *   <li>源码资源与 {@code 生存一区/plugins/MCPets/gui/} 字节级完全一致且为 UTF-8 无 BOM。</li>
 * </ol>
 */
final class PetChestLayoutTest {

    private final List<String> capturedWarnings = new ArrayList<>();

    @BeforeEach
    void registerTestHooks() {
        capturedWarnings.clear();
        Menus.logger(null, capturedWarnings::add);
        Menus.registerCondition(null, "mcpets", (plugin, raw) -> ctx -> true);
        Menus.registerAction(null, "mcpets_back_menu", (plugin, raw) -> ctx -> ActionResult.CONTINUE);
    }

    @AfterEach
    void cleanupTestHooks() {
        Menus.logger(null, null);
        Menus.registerCondition(null, "mcpets", null);
        Menus.registerAction(null, "mcpets_back_menu", null);
    }

    @Test
    void allFiveChestMenusParseCleanlyWithZeroWarnings() throws Exception {
        final PetChestManager manager = new PetChestManager(null);

        verifyMenu(
                new PetsChestMenu(manager),
                PetChestManager.PETS_CONFIG_PATH,
                "pets",
                Map.of("P", 28, "tab_pets", 9, "tab_mounts", 9, "tab_cats", 9, "manage_active", 5)
        );
        verifyMenu(
                new MountsChestMenu(manager),
                PetChestManager.MOUNTS_CONFIG_PATH,
                "mounts",
                Map.of("M", 28, "tab_pets", 9, "tab_mounts", 9, "tab_cats", 9, "manage_active", 5)
        );
        verifyMenu(
                new CategoriesChestMenu(manager),
                PetChestManager.CATEGORIES_CONFIG_PATH,
                "categories",
                Map.of("C", 28, "tab_pets", 9, "tab_mounts", 9, "tab_cats", 9, "manage_active", 5)
        );
        verifyMenu(
                new PetInteractionChestMenu(manager),
                PetChestManager.INTERACTION_CONFIG_PATH,
                "interaction",
                Map.of(
                        "pet_card", 1,
                        "act_carry", 1,
                        "act_mount", 1,
                        "act_inv", 1,
                        "act_stick", 1,
                        "act_rename", 9,
                        "act_skins", 9,
                        "act_revoke", 9,
                        "toggle_primary", 5
                )
        );
        verifyMenu(
                new PetSkinsChestMenu(manager),
                PetChestManager.SKINS_CONFIG_PATH,
                "skins",
                Map.of("S", 28, "pet_card", 1, "tab_pets", 9, "tab_mounts", 9, "tab_interact", 9, "reset_skin", 5)
        );
    }

    @Test
    void bundledAndLiveServerYamlsAreByteIdenticalAndBomFree() throws Exception {
        final Path resourcesDir = Path.of("src", "main", "resources");
        final Path liveDir = Path.of("..", "..", "生存一区", "plugins", "MCPets");

        for (final String rel : PetChestManager.ALL_CONFIG_PATHS) {
            final Path bundledPath = resourcesDir.resolve(rel);
            final Path livePath = liveDir.resolve(rel);

            assertTrue(Files.isRegularFile(bundledPath), "Missing bundled YAML: " + bundledPath.toAbsolutePath());
            assertTrue(Files.isRegularFile(livePath), "Missing live server YAML: " + livePath.toAbsolutePath());

            final byte[] bundledBytes = Files.readAllBytes(bundledPath);
            final byte[] liveBytes = Files.readAllBytes(livePath);

            assertFalse(hasUtf8Bom(bundledBytes), "UTF-8 BOM detected in " + bundledPath);
            assertFalse(hasUtf8Bom(liveBytes), "UTF-8 BOM detected in " + livePath);
            assertArrayEquals(bundledBytes, liveBytes, "Bundled and live YAML differ for " + rel);
        }
    }

    @Test
    void ylibVersionMetadataPresentInClasspath() throws Exception {
        try (InputStream in = PetChestLayoutTest.class.getClassLoader()
                .getResourceAsStream("META-INF/ylib-version.properties")) {
            assertNotNull(in, "Missing META-INF/ylib-version.properties");
            final String content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(content.contains("ylib.version=2.0.0"), "Expected ylib.version=2.0.0");
            assertFalse(content.contains("${"), "Unfiltered Maven placeholder in ylib-version.properties: " + content);
        }
    }

    private void verifyMenu(final MenuTemplate template,
                            final String resourcePath,
                            final String overlaySlug,
                            final Map<String, Integer> expectedSlotCounts) throws Exception {
        capturedWarnings.clear();

        // 1. 校验 Java 模板独立构建
        assertTrue(template.hidePlayerInventory(), template.menuId() + " must hide player inventory");
        final MenuBuilder baseBuilder = new MenuBuilder();
        template.declare(baseBuilder);
        final MenuDefinition baseDef = baseBuilder.build(template, null);
        assertNotNull(baseDef);
        assertEquals(54, baseDef.size(), template.menuId() + " top inventory must be 54 slots (6 rows)");
        assertEquals(List.of(), baseDef.warnings(), template.menuId() + " Java template must have zero warnings");

        // 2. 读取内置 YAML 并通过 YLib YamlMenuLoader 解析校验
        final YamlConfiguration yaml = loadBundledYaml(resourcePath);
        assertEquals(2, yaml.getInt("version"), resourcePath + " version must be 2");
        assertEquals(template.menuId(), yaml.getString("id"), resourcePath + " id mismatch");
        assertTrue(yaml.getBoolean("hide-player-inventory"), resourcePath + " hide-player-inventory must be true");

        final List<String> topRows = yaml.getStringList("layout");
        final List<String> bottomRows = yaml.getStringList("player-layout");
        assertEquals(6, topRows.size(), resourcePath + " layout must have 6 rows");
        assertEquals(4, bottomRows.size(), resourcePath + " player-layout must have 4 rows");

        final var parsedTop = MenuLayouts.parse(topRows.toArray(new String[0]), MenuContainerType.CHEST);
        assertEquals(54, parsedTop.size(), resourcePath + " layout must resolve to 54 slots");
        final var parsedBottom = MenuLayouts.parse(bottomRows.toArray(new String[0]), 9);
        assertEquals(36, parsedBottom.size(), resourcePath + " player-layout must resolve to 36 slots");

        final YamlMenuSpec spec = YamlMenuLoader.parse(null, template.menuId(), yaml);
        assertEquals(template.menuId(), spec.id());
        assertTrue(spec.hidePlayerInventory());

        // 3. 校验 4-tile 2× HD Overlay 配置完整
        final ConfigurationSection overlay = yaml.getConfigurationSection("extra.ui-overlay");
        assertNotNull(overlay, "Missing extra.ui-overlay in " + resourcePath);
        assertTrue(overlay.getBoolean("enabled"), "extra.ui-overlay.enabled must be true in " + resourcePath);
        for (final String quad : List.of("tl", "tr", "bl", "br")) {
            final String expected = "pt_menu:mcpets/bg_mcpets_" + overlaySlug + "_" + quad;
            assertEquals(expected, overlay.getString("tiles." + quad, ""),
                    "Overlay tile mismatch for " + quad + " in " + resourcePath);
        }

        // 4. 完整模拟 YLib @MenuConfig 混合合并加载并断言零告警
        final MenuBuilder hybridBuilder = new MenuBuilder();
        template.declare(hybridBuilder);
        final MenuConfig readOnlyConfig = readOnlyMenuConfig(resourcePath, 2);
        final List<String[]> layoutPages = MenuConfigLoader.prepareHybrid(
                null, hybridBuilder, yaml, resourcePath, template);
        final MenuDefinition hybridDef = hybridBuilder.build(template, readOnlyConfig, layoutPages);
        MenuConfigLoader.readItems(null, hybridDef, yaml, readOnlyConfig);

        assertEquals(List.of(), hybridDef.warnings(),
                resourcePath + " hybrid definition warnings must be empty");
        assertEquals(List.of(), capturedWarnings,
                resourcePath + " MenuLog warnings must be empty: " + capturedWarnings);

        // 5. 校验各关键符号的槽位数量（同时覆盖顶部与虚拟下半区布局）
        for (final Map.Entry<String, Integer> entry : expectedSlotCounts.entrySet()) {
            final String sym = entry.getKey();
            final int topCount = hybridDef.layoutAt(0).slotsBySymbol().getOrDefault(sym, List.of()).size();
            final int bottomCount = hybridDef.playerLayout() == null
                    ? 0
                    : hybridDef.playerLayout().slotsBySymbol().getOrDefault(sym, List.of()).size();
            assertEquals(entry.getValue().intValue(), topCount + bottomCount,
                    resourcePath + " slot count mismatch for symbol '" + sym + "'");
        }
    }

    private static YamlConfiguration loadBundledYaml(final String resourcePath) throws Exception {
        try (InputStream in = PetChestLayoutTest.class.getClassLoader().getResourceAsStream(resourcePath)) {
            assertNotNull(in, "Missing bundled resource: " + resourcePath);
            final YamlConfiguration yaml = new YamlConfiguration();
            yaml.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return yaml;
        }
    }

    private static boolean hasUtf8Bom(final byte[] bytes) {
        return bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB
                && (bytes[2] & 0xFF) == 0xBF;
    }

    private static MenuConfig readOnlyMenuConfig(final String path, final int version) {
        return new MenuConfig() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return MenuConfig.class;
            }

            @Override
            public String path() {
                return "res://" + path;
            }

            @Override
            public int version() {
                return version;
            }

            @Override
            public boolean generateDefault() {
                return false;
            }

            @Override
            public int sessionTtl() {
                return 1800;
            }

            @Override
            public String migrate() {
                return "";
            }
        };
    }
}
