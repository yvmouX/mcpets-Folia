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
import fr.nocsy.mcpets.data.dialogs.DialogSupport;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.annotation.Annotation;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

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
    private Plugin testPlugin;

    @BeforeEach
    void registerTestHooks() {
        capturedWarnings.clear();
        testPlugin = fakePlugin();
        Menus.logger(testPlugin, capturedWarnings::add);
        Menus.registerCondition(testPlugin, "mcpets", (plugin, raw) -> ctx -> true);
        Menus.registerAction(testPlugin, "mcpets_back_menu", (plugin, raw) -> ctx -> ActionResult.CONTINUE);
    }

    @AfterEach
    void cleanupTestHooks() {
        Menus.logger(testPlugin, null);
        Menus.registerCondition(testPlugin, "mcpets", null);
        Menus.registerAction(testPlugin, "mcpets_back_menu", null);
        testPlugin = null;
    }

    @Test
    void allFiveChestMenusParseCleanlyWithZeroWarnings() throws Exception {
        final PetChestManager manager = new PetChestManager(null);

        verifyMenu(
                new PetsChestMenu(manager),
                PetChestManager.PETS_CONFIG_PATH,
                "pets",
                Map.ofEntries(
                        Map.entry("info", 1),
                        Map.entry("prev", 1),
                        Map.entry("next", 1),
                        Map.entry("P", 28),
                        Map.entry("tab_pets", 9),
                        Map.entry("tab_mounts", 9),
                        Map.entry("tab_cats", 9),
                        Map.entry("back_menu", 1),
                        Map.entry("active_bar", 2),
                        Map.entry("active_icon", 1),
                        Map.entry("close", 1)
                ),
                List.of("revoke_active", "manage_active")
        );
        verifyMenu(
                new MountsChestMenu(manager),
                PetChestManager.MOUNTS_CONFIG_PATH,
                "mounts",
                Map.ofEntries(
                        Map.entry("info", 1),
                        Map.entry("prev", 1),
                        Map.entry("next", 1),
                        Map.entry("M", 28),
                        Map.entry("tab_pets", 9),
                        Map.entry("tab_mounts", 9),
                        Map.entry("tab_cats", 9),
                        Map.entry("back_menu", 1),
                        Map.entry("active_bar", 2),
                        Map.entry("active_icon", 1),
                        Map.entry("close", 1)
                ),
                List.of("revoke_active", "manage_active")
        );
        verifyMenu(
                new CategoriesChestMenu(manager),
                PetChestManager.CATEGORIES_CONFIG_PATH,
                "categories",
                Map.ofEntries(
                        Map.entry("info", 1),
                        Map.entry("prev", 1),
                        Map.entry("next", 1),
                        Map.entry("C", 28),
                        Map.entry("tab_pets", 9),
                        Map.entry("tab_mounts", 9),
                        Map.entry("tab_cats", 9),
                        Map.entry("back_menu", 1),
                        Map.entry("active_bar", 2),
                        Map.entry("active_icon", 1),
                        Map.entry("close", 1)
                ),
                List.of("revoke_active", "manage_active")
        );
        verifyMenu(
                new PetInteractionChestMenu(manager),
                PetChestManager.INTERACTION_CONFIG_PATH,
                "interaction",
                Map.ofEntries(
                        Map.entry("status_badge", 1),
                        Map.entry("pet_card", 1),
                        Map.entry("act_carry", 1),
                        Map.entry("act_mount", 1),
                        Map.entry("act_inv", 1),
                        Map.entry("act_stick", 1),
                        Map.entry("act_rename", 9),
                        Map.entry("act_skins", 9),
                        Map.entry("act_revoke", 9),
                        Map.entry("back", 1),
                        Map.entry("close", 1)
                ),
                List.of("info", "toggle_primary")
        );
        verifyMenu(
                new PetSkinsChestMenu(manager),
                PetChestManager.SKINS_CONFIG_PATH,
                "skins",
                Map.ofEntries(
                        Map.entry("pet_card", 1),
                        Map.entry("prev", 1),
                        Map.entry("next", 1),
                        Map.entry("S", 28),
                        Map.entry("cur_skin", 12),
                        Map.entry("reset_skin", 12),
                        Map.entry("back", 1),
                        Map.entry("close", 1)
                ),
                List.of("back_interact", "tab_pets", "tab_mounts", "tab_interact")
        );
    }

    @Test
    void listMenusShareUnifiedChromeAndHiddenPagingFallback() throws Exception {
        final YamlConfiguration pets = loadBundledYaml(PetChestManager.PETS_CONFIG_PATH);
        final YamlConfiguration mounts = loadBundledYaml(PetChestManager.MOUNTS_CONFIG_PATH);
        final YamlConfiguration categories = loadBundledYaml(PetChestManager.CATEGORIES_CONFIG_PATH);
        final YamlConfiguration skins = loadBundledYaml(PetChestManager.SKINS_CONFIG_PATH);

        // 三张顶层列表页的 Row 0 与 4 行虚拟下区结构 100% 统一
        assertEquals("`info`......`prev``next`", pets.getStringList("layout").get(0));
        assertEquals(pets.getStringList("layout").get(0), mounts.getStringList("layout").get(0));
        assertEquals(pets.getStringList("layout").get(0), categories.getStringList("layout").get(0));
        assertEquals(pets.getStringList("player-layout"), mounts.getStringList("player-layout"));
        assertEquals(pets.getStringList("player-layout"), categories.getStringList("player-layout"));

        // 三张顶层列表页的 active_bar 状态文案完全一致
        assertEquals(pets.getList("icons.active_bar.states"), mounts.getList("icons.active_bar.states"));
        assertEquals(pets.getList("icons.active_bar.states"), categories.getList("icons.active_bar.states"));
        assertNotNull(pets.getConfigurationSection("extra.active-summary"),
                "chest_pets.yml must define extra.active-summary");

        // 四张分页页面的 prev / next 不可翻页态均使用 ui_blank 透明隐藏而非灰圈
        for (final YamlConfiguration yaml : List.of(pets, mounts, categories, skins)) {
            assertHiddenPagingState(yaml, "prev");
            assertHiddenPagingState(yaml, "next");
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void uxFixContractsVerifiedAcrossAllFiveMenus() throws Exception {
        final YamlConfiguration pets = loadBundledYaml(PetChestManager.PETS_CONFIG_PATH);
        final YamlConfiguration mounts = loadBundledYaml(PetChestManager.MOUNTS_CONFIG_PATH);
        final YamlConfiguration categories = loadBundledYaml(PetChestManager.CATEGORIES_CONFIG_PATH);
        final YamlConfiguration interaction = loadBundledYaml(PetChestManager.INTERACTION_CONFIG_PATH);
        final YamlConfiguration skins = loadBundledYaml(PetChestManager.SKINS_CONFIG_PATH);

        // 1. 明确 5 份 YAML 的返回按钮目标文案与皮肤预览弱化提示
        assertEquals("<#F8FAFC>◀ 返回图鉴与装扮</#F8FAFC>", pets.getString("icons.back_menu.name"));
        assertEquals("<#F8FAFC>◀ 返回图鉴与装扮</#F8FAFC>", mounts.getString("icons.back_menu.name"));
        assertEquals("<#F8FAFC>◀ 返回图鉴与装扮</#F8FAFC>", categories.getString("icons.back_menu.name"));
        assertEquals("<#F8FAFC>◀ 返回列表</#F8FAFC>", interaction.getString("icons.back.name"));
        assertEquals("<#F8FAFC>◀ 返回伙伴互动</#F8FAFC>", skins.getString("icons.back.name"));
        final List<String> curSkinLore = skins.getStringList("icons.cur_skin.lore");
        assertFalse(curSkinLore.isEmpty());
        assertEquals("<#6B7280>仅展示当前穿戴状态</#6B7280>", curSkinLore.get(curSkinLore.size() - 1));

        // 2. 分类页头像使用 target_owner 以兼容管理员只读视角
        assertEquals("head:{target_owner}", categories.getString("icons.info.material"));

        // 3. 坐骑页右键骑乘文案与配置消息完整性
        assertTrue(mounts.getStringList("extra.mount-card.active-lore").stream().anyMatch(s -> s.contains("右键骑乘")));
        assertTrue(mounts.getStringList("extra.mount-card.idle-lore").stream().anyMatch(s -> s.contains("右键召唤并骑乘")));
        assertNotNull(pets.getString("extra.messages.skin-already-active"));
        assertNotNull(pets.getString("extra.messages.op-pet-revoked"));

        // 4. 互动页 pet_card 微光、五枚按钮 pet_inactive 优先态及 act_revoke 三态
        assertTrue(interaction.getBoolean("extra.pet-card.active-glow"));
        for (final String sym : List.of("act_carry", "act_mount", "act_inv", "act_stick", "act_skins")) {
            final List<?> states = interaction.getList("icons." + sym + ".states");
            assertNotNull(states, "Missing states for " + sym);
            final Map<String, Object> first = (Map<String, Object>) states.get(0);
            final Map<String, Object> cond = (Map<String, Object>) first.get("condition");
            assertNotNull(cond, sym + " first state must guard pet_inactive");
            assertEquals("pet_inactive", cond.get("mcpets"), sym + " first state must check pet_inactive");
            final List<String> lore = (List<String>) first.get("lore");
            assertTrue(lore != null && lore.stream().anyMatch(s -> s.contains("宠物当前未出战")),
                    sym + " pet_inactive state must display 宠物当前未出战");
        }
        final List<?> revokeStates = interaction.getList("icons.act_revoke.states");
        assertNotNull(revokeStates);
        assertEquals(3, revokeStates.size(), "act_revoke must have active, owner-resummon, and non-owner-inactive states");
    }

    @Test
    void bedrockPlayersFallBackCleanlyBeforeOpeningChestMenus() {
        final Player bedrockDummy = fakePlayer(new UUID(0L, 987654321L));
        final Player javaDummy = fakePlayer(UUID.randomUUID());

        assertTrue(DialogSupport.isBedrockPlayer(bedrockDummy), "Zero-MSB UUID must be detected as Bedrock");
        assertTrue(PetTitleDecorator.isBedrock(bedrockDummy), "PetTitleDecorator must treat Bedrock player as Bedrock");
        assertFalse(DialogSupport.isBedrockPlayer(javaDummy), "Standard Java UUID must not be detected as Bedrock");

        final PetChestManager manager = new PetChestManager(null);
        assertTrue(manager.isBedrock(bedrockDummy));
        assertFalse(manager.openPets(bedrockDummy, bedrockDummy, null, 0), "Bedrock openPets must return false for fallback");
        assertFalse(manager.openMounts(bedrockDummy, bedrockDummy, 0), "Bedrock openMounts must return false for fallback");
        assertFalse(manager.openCategories(bedrockDummy, null, 0), "Bedrock openCategories must return false for fallback");
    }

    private static Plugin fakePlugin() {
        return (Plugin) Proxy.newProxyInstance(
                Plugin.class.getClassLoader(),
                new Class<?>[]{Plugin.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getName" -> "MCPets";
                    case "isEnabled" -> true;
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    case "toString" -> "FakePlugin(MCPets)";
                    default -> {
                        final Class<?> rt = method.getReturnType();
                        if (!rt.isPrimitive()) {
                            yield null;
                        }
                        if (rt == boolean.class) {
                            yield false;
                        }
                        if (rt == int.class) {
                            yield 0;
                        }
                        if (rt == long.class) {
                            yield 0L;
                        }
                        if (rt == double.class) {
                            yield 0D;
                        }
                        if (rt == float.class) {
                            yield 0F;
                        }
                        if (rt == short.class) {
                            yield (short) 0;
                        }
                        if (rt == byte.class) {
                            yield (byte) 0;
                        }
                        if (rt == char.class) {
                            yield '\0';
                        }
                        yield null;
                    }
                }
        );
    }

    private static Player fakePlayer(final UUID uuid) {
        return (Player) Proxy.newProxyInstance(
                Player.class.getClassLoader(),
                new Class<?>[]{Player.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getUniqueId" -> uuid;
                    case "isOnline" -> true;
                    case "getName" -> "TestPlayer";
                    case "hashCode" -> uuid.hashCode();
                    case "equals" -> proxy == args[0];
                    case "toString" -> "FakePlayer(" + uuid + ")";
                    default -> null;
                }
        );
    }

    @SuppressWarnings("unchecked")
    private static void assertHiddenPagingState(final YamlConfiguration yaml, final String sym) {
        final List<?> states = yaml.getList("icons." + sym + ".states");
        assertNotNull(states, yaml.getString("id") + " missing states for " + sym);
        assertEquals(2, states.size(), yaml.getString("id") + " " + sym + " should have enabled + hidden states");
        final Map<String, Object> hidden = (Map<String, Object>) states.get(1);
        assertEquals("ce:pt_menu:mcpets/ui_blank", hidden.get("material"),
                yaml.getString("id") + " " + sym + " hidden state must use ui_blank");
        assertEquals(" ", hidden.get("name"),
                yaml.getString("id") + " " + sym + " hidden state name must be single space");
        assertEquals(Boolean.TRUE, hidden.get("hide-tooltip"),
                yaml.getString("id") + " " + sym + " hidden state must set hide-tooltip: true");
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
                            final Map<String, Integer> expectedSlotCounts,
                            final List<String> forbiddenIcons) throws Exception {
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

        final ConfigurationSection iconsSection = yaml.getConfigurationSection("icons");
        assertNotNull(iconsSection, resourcePath + " missing icons section");
        for (final String forbidden : forbiddenIcons) {
            assertFalse(iconsSection.contains(forbidden),
                    resourcePath + " must not declare removed icon '" + forbidden + "'");
        }

        final List<String> topRows = yaml.getStringList("layout");
        final List<String> bottomRows = yaml.getStringList("player-layout");
        assertEquals(6, topRows.size(), resourcePath + " layout must have 6 rows");
        assertEquals(4, bottomRows.size(), resourcePath + " player-layout must have 4 rows");

        final var parsedTop = MenuLayouts.parse(topRows.toArray(new String[0]), MenuContainerType.CHEST);
        assertEquals(54, parsedTop.size(), resourcePath + " layout must resolve to 54 slots");
        final var parsedBottom = MenuLayouts.parse(bottomRows.toArray(new String[0]), 9);
        assertEquals(36, parsedBottom.size(), resourcePath + " player-layout must resolve to 36 slots");

        final YamlMenuSpec spec = YamlMenuLoader.parse(testPlugin, template.menuId(), yaml);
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

        // 4. 完整模拟 YLib @MenuConfig 混合合并加载并断言零告警（使用非 null Plugin 确保 MenuLog.sink 真实生效）
        final MenuBuilder hybridBuilder = new MenuBuilder();
        template.declare(hybridBuilder);
        final MenuConfig readOnlyConfig = readOnlyMenuConfig(resourcePath, 2);
        final List<String[]> layoutPages = MenuConfigLoader.prepareHybrid(
                testPlugin, hybridBuilder, yaml, resourcePath, template);
        final MenuDefinition hybridDef = hybridBuilder.build(template, readOnlyConfig, layoutPages);
        MenuConfigLoader.readItems(testPlugin, hybridDef, yaml, readOnlyConfig);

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
