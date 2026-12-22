package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.hook.CraftEngineFacade;
import cn.yvmou.ylib.hook.PlaceholderService;
import cn.yvmou.ylib.menu.Items;
import cn.yvmou.ylib.menu.MenuContext;
import cn.yvmou.ylib.menu.MenuDefinition;
import cn.yvmou.ylib.menu.MenuView;
import cn.yvmou.ylib.menu.Menus;
import cn.yvmou.ylib.menu.action.ActionResult;
import cn.yvmou.ylib.menu.spi.MenuItemProvider;
import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.data.Category;
import fr.nocsy.mcpets.data.CategoryType;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.PetSkin;
import fr.nocsy.mcpets.data.config.FormatArg;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.sql.PlayerData;
import fr.nocsy.mcpets.listeners.PetInteractionMenuListener;
import fr.nocsy.mcpets.utils.FoliaScheduler;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 基于 YLib 2.0 Menu v2 的 MCPets 配置驱动箱子菜单管理器。
 *
 * <p>托管 5 套 10 行全屏箱子菜单：
 * <ul>
 *   <li>{@code mcpets:pets} ({@code gui/chest_pets.yml})</li>
 *   <li>{@code mcpets:mounts} ({@code gui/chest_mounts.yml})</li>
 *   <li>{@code mcpets:categories} ({@code gui/chest_categories.yml})</li>
 *   <li>{@code mcpets:interaction} ({@code gui/chest_interaction.yml})</li>
 *   <li>{@code mcpets:skins} ({@code gui/chest_skins.yml})</li>
 * </ul>
 * 不触碰真实储物背包 {@link fr.nocsy.mcpets.data.inventories.PetInventory}。
 */
public final class PetChestManager implements PetChestBridge {

    public static final String MENU_ID_PETS = "mcpets:pets";
    public static final String MENU_ID_MOUNTS = "mcpets:mounts";
    public static final String MENU_ID_CATEGORIES = "mcpets:categories";
    public static final String MENU_ID_INTERACTION = "mcpets:interaction";
    public static final String MENU_ID_SKINS = "mcpets:skins";

    public static final String PETS_CONFIG_PATH = "gui/chest_pets.yml";
    public static final String MOUNTS_CONFIG_PATH = "gui/chest_mounts.yml";
    public static final String CATEGORIES_CONFIG_PATH = "gui/chest_categories.yml";
    public static final String INTERACTION_CONFIG_PATH = "gui/chest_interaction.yml";
    public static final String SKINS_CONFIG_PATH = "gui/chest_skins.yml";

    public static final List<String> ALL_CONFIG_PATHS = List.of(
            PETS_CONFIG_PATH,
            MOUNTS_CONFIG_PATH,
            CATEGORIES_CONFIG_PATH,
            INTERACTION_CONFIG_PATH,
            SKINS_CONFIG_PATH
    );

    private final Plugin plugin;
    private final ConcurrentHashMap<UUID, PlayerUiState> states = new ConcurrentHashMap<>();

    private final PetsChestMenu petsMenu;
    private final MountsChestMenu mountsMenu;
    private final CategoriesChestMenu categoriesMenu;
    private final PetInteractionChestMenu interactionMenu;
    private final PetSkinsChestMenu skinsMenu;

    private volatile PetChestCardSpec cardSpec;
    private PetTitleDecorator titleDecorator;
    private AutoCloseable ceReloadHandle;

    public PetChestManager(final Plugin plugin) {
        this.plugin = plugin;
        this.petsMenu = new PetsChestMenu(this);
        this.mountsMenu = new MountsChestMenu(this);
        this.categoriesMenu = new CategoriesChestMenu(this);
        this.interactionMenu = new PetInteractionChestMenu(this);
        this.skinsMenu = new PetSkinsChestMenu(this);
    }

    @Override
    public void registerAll() {
        ensureBundledConfigs();
        this.cardSpec = PetChestCardSpec.loadAll(plugin);

        Menus.init(plugin);
        Menus.scheduler(plugin, FoliaScheduler::runGlobal);
        Menus.entityScheduler(plugin, FoliaScheduler::runEntity);

        // CraftEngine 自定义图标提供者：基岩端或无 CE / 图标未注册时自动回退原版语义材质
        Menus.itemProvider(plugin, "ce", new MenuItemProvider() {
            @Override
            public ItemStack resolve(final String id, final MenuContext ctx) {
                final Player viewer = ctx == null ? null : ctx.viewer();
                return resolveCeIcon(viewer, id);
            }

            @Override
            public boolean matches(final ItemStack stack, final String id, final MenuContext ctx) {
                return CraftEngineFacade.matches(stack, id);
            }
        });

        // 插件隔离占位符解析器：展开 MCPets 动态变量并串联 PlaceholderAPI
        Menus.placeholderResolver(plugin, (viewer, text, ctx) -> {
            if (text == null || text.isEmpty() || viewer == null) {
                return text;
            }
            String expanded = text;
            if (expanded.indexOf('{') >= 0) {
                expanded = PetChestCardSpec.replaceVars(expanded, buildVariables(viewer));
            }
            if (expanded.indexOf('%') >= 0) {
                final String papi = PlaceholderService.setPlaceholders(viewer, expanded);
                if (papi != null) {
                    expanded = papi;
                }
            }
            return expanded;
        });

        // 注册 MCPets 条件工厂（mcpets:*）
        Menus.registerCondition(plugin, "mcpets", (p, raw) -> {
            final Object valObj = raw.containsKey("mcpets") ? raw.get("mcpets") : raw.get("value");
            final String check = valObj == null ? "" : String.valueOf(valObj).trim().toLowerCase(Locale.ROOT);
            return ctx -> evaluateCondition(ctx, check);
        });

        // 注册 MCPets 动作工厂（配置化返回命令、快捷切换与交互动作）
        Menus.registerAction(plugin, "mcpets_back_menu", (p, raw) -> {
            final Object val = raw.containsKey("mcpets_back_menu") ? raw.get("mcpets_back_menu") : raw.get("value");
            final String explicitCmd = val == null ? "" : String.valueOf(val).trim();
            return ctx -> {
                final Player viewer = ctx.viewer();
                playClickSound(viewer);
                ctx.close();
                dispatchBackMenuCommand(viewer, explicitCmd);
                return ActionResult.CONTINUE;
            };
        });
        Menus.registerAction(plugin, "mcpets_open_pets", (p, raw) -> ctx -> {
            playClickSound(ctx.viewer());
            openPets(ctx.viewer(), ctx.viewer(), null, 0);
            return ActionResult.CONTINUE;
        });
        Menus.registerAction(plugin, "mcpets_open_mounts", (p, raw) -> ctx -> {
            playClickSound(ctx.viewer());
            openMounts(ctx.viewer(), ctx.viewer(), 0);
            return ActionResult.CONTINUE;
        });
        Menus.registerAction(plugin, "mcpets_open_categories", (p, raw) -> ctx -> {
            playClickSound(ctx.viewer());
            openCategories(ctx.viewer(), null, 0);
            return ActionResult.CONTINUE;
        });
        Menus.registerAction(plugin, "mcpets_manage_active", (p, raw) -> ctx -> {
            handleManageActive(ctx.viewer(), false);
            return ActionResult.CONTINUE;
        });
        Menus.registerAction(plugin, "mcpets_revoke_active", (p, raw) -> ctx -> {
            handleRevokeAllActive(ctx.viewer(), ctx.menuContext());
            return ActionResult.CONTINUE;
        });
        Menus.registerAction(plugin, "mcpets_toggle_primary", (p, raw) -> ctx -> {
            handleTogglePrimary(ctx.viewer(), ctx.menuContext());
            return ActionResult.CONTINUE;
        });
        Menus.registerAction(plugin, "mcpets_reset_skin", (p, raw) -> ctx -> {
            handleResetSkin(ctx.viewer(), ctx.menuContext());
            return ActionResult.CONTINUE;
        });

        // 注册 4-tile 标题装饰器 + Paper 26.3 titleUpdater 保护
        this.titleDecorator = new PetTitleDecorator(plugin);
        Menus.titleDecorator(plugin, this.titleDecorator);
        Menus.titleUpdater(plugin, (viewer, view, componentTitle, legacyTitle) -> {
            final String key = (view == null || view.definition() == null) ? null : view.definition().key();
            // 4-tile 位图底板激活时跳过 Bukkit InventoryView#setTitle(String)，避免剥离 .font(...) 或破坏虚拟背包
            return this.titleDecorator != null && this.titleDecorator.isOverlayActive(viewer, key);
        });
        this.ceReloadHandle = CraftEngineFacade.registerReloadListener(plugin, first -> {
            if (this.titleDecorator != null) {
                this.titleDecorator.clearFontCache();
            }
        });

        Menus.register(plugin, petsMenu);
        Menus.register(plugin, mountsMenu);
        Menus.register(plugin, categoriesMenu);
        Menus.register(plugin, interactionMenu);
        Menus.register(plugin, skinsMenu);
    }

    @Override
    public void reload() {
        ensureBundledConfigs();
        this.cardSpec = PetChestCardSpec.loadAll(plugin);
        if (this.titleDecorator != null) {
            this.titleDecorator.reload();
        }
        Menus.reloadAll(plugin);
    }

    @Override
    public void shutdown() {
        if (this.ceReloadHandle != null) {
            try {
                this.ceReloadHandle.close();
            } catch (final Exception ignored) {
            }
            this.ceReloadHandle = null;
        }
        this.titleDecorator = null;
        states.clear();
        Menus.unregister(petsMenu);
        Menus.unregister(mountsMenu);
        Menus.unregister(categoriesMenu);
        Menus.unregister(interactionMenu);
        Menus.unregister(skinsMenu);
        Menus.shutdown(plugin);
    }

    @Override
    public void clearPlayer(@Nullable final UUID playerId) {
        if (playerId != null) {
            states.remove(playerId);
        }
    }

    // ==================== Public Menu Open Entrypoints ====================

    @Override
    public boolean openPets(@NotNull final Player viewer,
                            @NotNull final Player targetOwner,
                            @Nullable final Category filterCategory,
                            final int page) {
        if (!viewer.isOnline()) {
            return false;
        }
        PlayerData.get(targetOwner.getUniqueId());
        final PlayerUiState st = stateFor(viewer);
        st.targetOwnerUuid = targetOwner.getUniqueId();
        st.targetOwnerName = targetOwner.getName();
        st.filterCategoryId = filterCategory == null ? null : filterCategory.getId();
        st.returnPage = ReturnPage.PETS;

        final int safePage = Math.max(0, page);
        FoliaScheduler.runEntity(viewer, () -> {
            if (viewer.isOnline()) {
                Menus.open(petsMenu, viewer, session -> session.page(safePage));
            }
        });
        return true;
    }

    @Override
    public boolean openMounts(@NotNull final Player viewer,
                              @NotNull final Player targetOwner,
                              final int page) {
        if (!viewer.isOnline()) {
            return false;
        }
        PlayerData.get(targetOwner.getUniqueId());
        final PlayerUiState st = stateFor(viewer);
        st.targetOwnerUuid = targetOwner.getUniqueId();
        st.targetOwnerName = targetOwner.getName();
        st.filterCategoryId = null;
        st.returnPage = ReturnPage.MOUNTS;

        final int safePage = Math.max(0, page);
        FoliaScheduler.runEntity(viewer, () -> {
            if (viewer.isOnline()) {
                Menus.open(mountsMenu, viewer, session -> session.page(safePage));
            }
        });
        return true;
    }

    @Override
    public boolean openCategories(@NotNull final Player viewer,
                                  @Nullable final CategoryType filterType,
                                  final int page) {
        if (!viewer.isOnline()) {
            return false;
        }
        final PlayerUiState st = stateFor(viewer);
        st.targetOwnerUuid = viewer.getUniqueId();
        st.targetOwnerName = viewer.getName();
        st.categoryFilterType = filterType;
        st.returnPage = ReturnPage.CATEGORIES;

        final int safePage = Math.max(0, page);
        FoliaScheduler.runEntity(viewer, () -> {
            if (viewer.isOnline()) {
                Menus.open(categoriesMenu, viewer, session -> session.page(safePage));
            }
        });
        return true;
    }

    @Override
    public boolean openInteraction(@NotNull final Player viewer,
                                   @NotNull final Pet pet,
                                   final boolean isMount,
                                   final boolean commandMode) {
        if (!viewer.isOnline() || !pet.isStillHere() || pet.getTamingProgress() < 1) {
            return false;
        }
        if (pet.getOwner() != null && pet.getOwner().equals(viewer.getUniqueId())) {
            pet.setLastInteractedWith(viewer);
        } else if (viewer.hasPermission(PPermission.ADMIN.getPermission())) {
            pet.setLastOpInteracted(viewer);
        }

        final PlayerUiState st = stateFor(viewer);
        st.selectedPet = pet;
        st.selectedPetId = pet.getId();
        st.selectedIsMount = isMount || pet.isMount();
        st.commandMode = commandMode;
        if (st.returnPage == null) {
            st.returnPage = st.selectedIsMount ? ReturnPage.MOUNTS : ReturnPage.PETS;
        }

        FoliaScheduler.runEntity(viewer, () -> {
            if (viewer.isOnline()) {
                Menus.open(interactionMenu, viewer, session -> session.page(0));
            }
        });
        return true;
    }

    @Override
    public boolean openSkins(@NotNull final Player viewer,
                             @NotNull final Pet pet,
                             final int page) {
        if (!viewer.isOnline() || !pet.isStillHere()) {
            return false;
        }
        final PlayerUiState st = stateFor(viewer);
        st.selectedPet = pet;
        st.selectedPetId = pet.getId();
        st.selectedIsMount = pet.isMount();

        final int safePage = Math.max(0, page);
        FoliaScheduler.runEntity(viewer, () -> {
            if (viewer.isOnline()) {
                Menus.open(skinsMenu, viewer, session -> session.page(safePage));
            }
        });
        return true;
    }

    // ==================== Data Queries & Rendering ====================

    Plugin plugin() {
        return plugin;
    }

    PetChestCardSpec cardSpec() {
        return cardSpec;
    }

    PlayerUiState stateFor(@NotNull final Player viewer) {
        return states.computeIfAbsent(viewer.getUniqueId(), id -> {
            final PlayerUiState s = new PlayerUiState();
            s.targetOwnerUuid = viewer.getUniqueId();
            s.targetOwnerName = viewer.getName();
            return s;
        });
    }

    Player resolveTargetOwner(@NotNull final Player viewer) {
        final PlayerUiState st = stateFor(viewer);
        if (st.targetOwnerUuid != null && !st.targetOwnerUuid.equals(viewer.getUniqueId())) {
            final Player online = Bukkit.getPlayer(st.targetOwnerUuid);
            if (online != null) {
                return online;
            }
        }
        return viewer;
    }

    boolean isViewingSelf(@NotNull final Player viewer) {
        final Player target = resolveTargetOwner(viewer);
        return target.getUniqueId().equals(viewer.getUniqueId());
    }

    @Nullable Category resolveFilterCategory(@NotNull final Player viewer) {
        final PlayerUiState st = stateFor(viewer);
        if (st.filterCategoryId == null || st.filterCategoryId.isBlank()) {
            return null;
        }
        return Category.getFromId(st.filterCategoryId);
    }

    List<Pet> queryPets(@NotNull final Player viewer) {
        final Player owner = resolveTargetOwner(viewer);
        PlayerData.get(owner.getUniqueId());
        final Category filter = resolveFilterCategory(viewer);
        if (filter != null) {
            final List<Pet> list = new ArrayList<>();
            for (final Pet template : filter.getPets()) {
                if (!template.has(owner)) {
                    continue;
                }
                final Pet copy = template.copy();
                copy.setOwner(owner.getUniqueId());
                copy.setPetStats();
                list.add(copy);
            }
            return list;
        }
        return Pet.getAvailablePets(owner);
    }

    List<Pet> queryMounts(@NotNull final Player viewer) {
        final Player owner = resolveTargetOwner(viewer);
        PlayerData.get(owner.getUniqueId());
        final List<Pet> out = new ArrayList<>();
        for (final Pet pet : Pet.getAvailablePets(owner)) {
            if (pet.isMountable() || pet.isMount()) {
                out.add(pet);
            }
        }
        return out;
    }

    List<CategoryEntry> queryCategories(@NotNull final Player viewer) {
        final PlayerUiState st = stateFor(viewer);
        final List<Category> all = st.categoryFilterType == null
                ? Category.getCategories()
                : Category.getCategories(st.categoryFilterType);
        final List<CategoryEntry> ownedList = new ArrayList<>();
        for (final Category cat : all) {
            int owned = 0;
            for (final Pet pet : cat.getPets()) {
                if (pet.has(viewer)) {
                    owned++;
                }
            }
            if (owned > 0) {
                ownedList.add(new CategoryEntry(cat, owned, cat.getPets().size()));
            }
        }
        return ownedList;
    }

    @Nullable Pet resolveSelectedPet(@NotNull final Player viewer) {
        final PlayerUiState st = stateFor(viewer);
        if (st.selectedPet != null && st.selectedPet.isStillHere()) {
            return st.selectedPet;
        }
        if (st.selectedPetId != null) {
            for (final Pet active : Pet.getActivePetsForOwner(viewer.getUniqueId())) {
                if (active.isStillHere() && active.getId().equals(st.selectedPetId)) {
                    st.selectedPet = active;
                    return active;
                }
            }
        }
        final Pet last = Pet.getFromLastInteractedWith(viewer);
        if (last != null && last.isStillHere()) {
            st.selectedPet = last;
            st.selectedPetId = last.getId();
            return last;
        }
        final List<Pet> activeList = activePetsOf(viewer);
        if (!activeList.isEmpty()) {
            st.selectedPet = activeList.getFirst();
            st.selectedPetId = st.selectedPet.getId();
            return st.selectedPet;
        }
        return st.selectedPet;
    }

    List<PetSkin> queryAllowedSkins(@NotNull final Player viewer, @Nullable final Pet pet) {
        if (pet == null) {
            return Collections.emptyList();
        }
        final List<PetSkin> all = PetSkin.getSkins(pet);
        if (all == null || all.isEmpty()) {
            return Collections.emptyList();
        }
        final List<PetSkin> allowed = new ArrayList<>();
        for (final PetSkin skin : all) {
            final String perm = skin.getPermission();
            if (perm == null || perm.isEmpty() || viewer.hasPermission(perm)) {
                allowed.add(skin);
            }
        }
        return allowed;
    }

    List<Pet> activePetsOf(@NotNull final Player player) {
        final List<Pet> out = new ArrayList<>();
        for (final Pet active : Pet.getActivePetsForOwner(player.getUniqueId())) {
            if (active != null && active.isStillHere()) {
                out.add(active);
            }
        }
        return out;
    }

    Map<String, Pet> indexActivePets(@NotNull final Player player) {
        final Map<String, Pet> map = new LinkedHashMap<>();
        for (final Pet active : activePetsOf(player)) {
            map.putIfAbsent(active.getId(), active);
        }
        return map;
    }

    ItemStack resolveCeIcon(@Nullable final Player viewer, @Nullable final String ceId) {
        final String trimmed = ceId == null ? "" : ceId.trim();
        if (!trimmed.isEmpty() && !PetTitleDecorator.isBedrock(viewer) && CraftEngineFacade.isAvailable()) {
            final ItemStack ceItem = CraftEngineFacade.createItem(trimmed, viewer, 1);
            if (ceItem != null && !ceItem.getType().isAir()) {
                return ceItem;
            }
        }
        final PetChestCardSpec spec = this.cardSpec;
        final Material fallback = spec == null ? Material.PAPER : spec.fallbackMaterial(trimmed);
        return new ItemStack(fallback);
    }

    List<ItemStack> buildEmptyCenteredPage(@NotNull final Player viewer,
                                           @NotNull final String menuId,
                                           final int page,
                                           final int perPage) {
        if (page > 0 || perPage <= 0) {
            return Collections.emptyList();
        }
        final int centerIdx = Math.min(10, perPage / 2);
        final List<ItemStack> out = new ArrayList<>(perPage);
        for (int i = 0; i < perPage; i++) {
            if (i == centerIdx) {
                out.add(buildEmptyHintItem(viewer, menuId));
            } else {
                out.add(new ItemStack(Material.AIR));
            }
        }
        return out;
    }

    ItemStack buildEmptyHintItem(@NotNull final Player viewer, @NotNull final String menuId) {
        final PetChestCardSpec spec = this.cardSpec;
        final Items hintSpec = spec == null ? null : spec.emptyHint(menuId);
        final Map<String, String> vars = buildVariables(viewer);
        if (hintSpec == null) {
            return Items.markUiItem(new ItemStack(Material.BARRIER));
        }
        final ItemStack base;
        if (hintSpec.customExpr() != null && hintSpec.customExpr().toLowerCase(Locale.ROOT).startsWith("ce:")) {
            base = resolveCeIcon(viewer, hintSpec.customExpr().substring(3));
        } else if (hintSpec.material() != null) {
            base = new ItemStack(hintSpec.material());
        } else {
            base = resolveCeIcon(viewer, "pt_menu:mcpets/ui_empty_list");
        }
        final ItemMeta meta = base.getItemMeta();
        if (meta != null) {
            if (hintSpec.name() != null) {
                meta.displayName(PetChestCardSpec.parseRich(PetChestCardSpec.replaceVars(hintSpec.name(), vars)));
            }
            if (hintSpec.lore() != null && !hintSpec.lore().isEmpty()) {
                final List<Component> lines = new ArrayList<>(hintSpec.lore().size());
                for (final String line : hintSpec.lore()) {
                    lines.add(PetChestCardSpec.parseRich(PetChestCardSpec.replaceVars(line, vars)));
                }
                meta.lore(lines);
            }
            meta.addItemFlags(ItemFlag.values());
            base.setItemMeta(meta);
        }
        return Items.markUiItem(base);
    }

    ItemStack renderPetListEntry(@NotNull final Player viewer,
                                 @NotNull final Pet pet,
                                 @Nullable final Pet activeInstance,
                                 final boolean viewingSelf,
                                 @NotNull final String menuId,
                                 @NotNull final String cardKey) {
        final ItemStack raw = pet.getIcon();
        final ItemStack stack = (raw != null && !raw.getType().isAir())
                ? pet.buildItem(raw.clone(), true)
                : new ItemStack(Material.PAPER);
        final PetChestCardSpec spec = this.cardSpec;
        final PetChestCardSpec.CardFormat fmt = spec == null
                ? PetChestCardSpec.CardFormat.EMPTY
                : spec.cardFormat(menuId, cardKey);
        final boolean active = activeInstance != null && activeInstance.isStillHere();

        final ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (active && !fmt.activePrefix().isEmpty()) {
                final Component existing = meta.displayName();
                final Component baseName = existing != null
                        ? existing.decoration(TextDecoration.ITALIC, false)
                        : Component.text(pet.getId()).decoration(TextDecoration.ITALIC, false);
                meta.displayName(PetChestCardSpec.parseRich(fmt.activePrefix()).append(baseName));
            }
            final List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            final List<String> appendLines = !viewingSelf
                    ? fmt.readonlyLore()
                    : (active ? fmt.activeLore() : fmt.idleLore());
            final Map<String, String> vars = buildVariables(viewer);
            for (final String line : appendLines) {
                lore.add(line.isEmpty()
                        ? Component.empty()
                        : PetChestCardSpec.parseRich(PetChestCardSpec.replaceVars(line, vars)));
            }
            meta.lore(lore);
            if (active && fmt.activeGlow()) {
                meta.setEnchantmentGlintOverride(Boolean.TRUE);
            }
            meta.addItemFlags(ItemFlag.values());
            stack.setItemMeta(meta);
        }
        return stack;
    }

    ItemStack renderCategoryEntry(@NotNull final Player viewer, @NotNull final CategoryEntry entry) {
        final ItemStack raw = entry.category().getIcon();
        final ItemStack stack = (raw != null && !raw.getType().isAir())
                ? raw.clone()
                : new ItemStack(Material.BOOK);
        final PetChestCardSpec spec = this.cardSpec;
        final PetChestCardSpec.CardFormat fmt = spec == null
                ? PetChestCardSpec.CardFormat.EMPTY
                : spec.cardFormat(MENU_ID_CATEGORIES, "category-card");
        final Map<String, String> vars = new LinkedHashMap<>(buildVariables(viewer));
        vars.put("cat_owned", String.valueOf(entry.ownedCount()));
        vars.put("cat_total", String.valueOf(entry.totalCount()));

        final ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            final List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            for (final String line : fmt.lore()) {
                lore.add(line.isEmpty()
                        ? Component.empty()
                        : PetChestCardSpec.parseRich(PetChestCardSpec.replaceVars(line, vars)));
            }
            meta.lore(lore);
            meta.addItemFlags(ItemFlag.values());
            stack.setItemMeta(meta);
        }
        return stack;
    }

    ItemStack renderSkinEntry(@NotNull final Player viewer,
                              @NotNull final PetSkin skin,
                              final boolean isActive) {
        final ItemStack raw = skin.getIcon();
        final ItemStack stack = (raw != null && !raw.getType().isAir())
                ? raw.clone()
                : new ItemStack(Material.ARMOR_STAND);
        final PetChestCardSpec spec = this.cardSpec;
        final PetChestCardSpec.CardFormat fmt = spec == null
                ? PetChestCardSpec.CardFormat.EMPTY
                : spec.cardFormat(MENU_ID_SKINS, "skin-card");
        final Map<String, String> vars = buildVariables(viewer);

        final ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (isActive && !fmt.activePrefix().isEmpty()) {
                final Component existing = meta.displayName();
                final Component baseName = existing != null
                        ? existing.decoration(TextDecoration.ITALIC, false)
                        : Component.text(skin.getMythicMobId()).decoration(TextDecoration.ITALIC, false);
                meta.displayName(PetChestCardSpec.parseRich(fmt.activePrefix()).append(baseName));
            }
            final List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            final List<String> appendLines = isActive ? fmt.activeLore() : fmt.availableLore();
            for (final String line : appendLines) {
                lore.add(line.isEmpty()
                        ? Component.empty()
                        : PetChestCardSpec.parseRich(PetChestCardSpec.replaceVars(line, vars)));
            }
            meta.lore(lore);
            if (isActive && fmt.activeGlow()) {
                meta.setEnchantmentGlintOverride(Boolean.TRUE);
            }
            meta.addItemFlags(ItemFlag.values());
            stack.setItemMeta(meta);
        }
        return stack;
    }

    ItemStack buildPetCard(@NotNull final Player viewer, @NotNull final String menuId) {
        final Pet pet = resolveSelectedPet(viewer);
        if (pet == null) {
            return buildEmptyHintItem(viewer, MENU_ID_PETS);
        }
        final ItemStack raw = pet.getIcon();
        final ItemStack stack = (raw != null && !raw.getType().isAir())
                ? pet.buildItem(raw.clone(), true)
                : new ItemStack(Material.PAPER);
        final PetChestCardSpec spec = this.cardSpec;
        final PetChestCardSpec.CardFormat fmt = spec == null
                ? PetChestCardSpec.CardFormat.EMPTY
                : spec.cardFormat(menuId, "pet-card");
        final Map<String, String> vars = buildVariables(viewer);
        final ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            final List<Component> lore = meta.lore() == null ? new ArrayList<>() : new ArrayList<>(meta.lore());
            for (final String line : fmt.lore()) {
                lore.add(line.isEmpty()
                        ? Component.empty()
                        : PetChestCardSpec.parseRich(PetChestCardSpec.replaceVars(line, vars)));
            }
            meta.lore(lore);
            meta.addItemFlags(ItemFlag.values());
            stack.setItemMeta(meta);
        }
        return Items.markUiItem(stack);
    }

    // ==================== Shared Interaction Handlers ====================

    void handlePetSlotClick(@NotNull final MenuContext ctx,
                            @NotNull final Pet clickedPet,
                            final boolean fromMounts) {
        final Player viewer = ctx.viewer();
        if (!isViewingSelf(viewer)) {
            return;
        }
        final Pet active = indexActivePets(viewer).get(clickedPet.getId());
        if (active != null && active.isStillHere()) {
            if (ctx.clickType() != null && ctx.clickType().shift()) {
                PetInteractionMenuListener.revoke(viewer, active);
                playClickSound(viewer);
                refreshCurrentView(viewer, fromMounts ? MENU_ID_MOUNTS : MENU_ID_PETS);
                return;
            }
            if (active.getTamingProgress() >= 1) {
                playClickSound(viewer);
                final PlayerUiState st = stateFor(viewer);
                st.returnPage = fromMounts ? ReturnPage.MOUNTS : ReturnPage.PETS;
                openInteraction(viewer, active, fromMounts || active.isMount(), false);
                return;
            }
        }

        final boolean openAfterSpawn = ctx.clickType() != null && ctx.clickType().isRight();
        closeMenu(viewer, ctx);
        final Pet template = Pet.getFromId(clickedPet.getId());
        if (template == null) {
            playDenySound(viewer);
            return;
        }
        template.spawnWithMessage(viewer);
        playActionSound(viewer);

        if (openAfterSpawn) {
            final String spawnedId = clickedPet.getId();
            FoliaScheduler.runEntityLater(viewer, () -> {
                if (!viewer.isOnline()) {
                    return;
                }
                final Pet spawned = indexActivePets(viewer).get(spawnedId);
                if (spawned != null && spawned.isStillHere() && spawned.getTamingProgress() >= 1) {
                    final PlayerUiState st = stateFor(viewer);
                    st.returnPage = fromMounts ? ReturnPage.MOUNTS : ReturnPage.PETS;
                    openInteraction(viewer, spawned, fromMounts || spawned.isMount(), false);
                }
            }, 3L);
        }
    }

    void handleRevokeAllActive(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final List<Pet> active = activePetsOf(viewer);
        if (active.isEmpty()) {
            playDenySound(viewer);
            sendConfiguredMessage(viewer, "no-active-to-revoke", "");
            return;
        }
        int count = 0;
        for (final Pet pet : new ArrayList<>(active)) {
            if (pet.isStillHere()) {
                pet.despawn(fr.nocsy.mcpets.data.PetDespawnReason.REVOKE);
                count++;
            }
        }
        playActionSound(viewer);
        if (count == 1) {
            Language.REVOKED.sendMessage(viewer);
        } else if (count > 1) {
            sendConfiguredMessage(viewer, "revoked-all", "", Map.of("count", String.valueOf(count)));
        }
        if (ctx != null && ctx.menu() != null) {
            final MenuDefinition def = ctx.menu().definition();
            refreshCurrentView(viewer, def == null ? null : def.key());
        }
    }

    void handleManageActive(@NotNull final Player viewer, final boolean preferMounts) {
        final List<Pet> active = activePetsOf(viewer);
        if (!active.isEmpty()) {
            Pet chosen = active.getFirst();
            if (preferMounts) {
                for (final Pet p : active) {
                    if (p.isMount() || p.isMountable()) {
                        chosen = p;
                        break;
                    }
                }
            }
            if (chosen.isStillHere() && chosen.getTamingProgress() >= 1) {
                playClickSound(viewer);
                openInteraction(viewer, chosen, preferMounts || chosen.isMount(), false);
                return;
            }
        }

        final List<Pet> pool = preferMounts ? queryMounts(viewer) : queryPets(viewer);
        if (!pool.isEmpty()) {
            final Pet first = Pet.getFromId(pool.getFirst().getId());
            if (first != null) {
                viewer.closeInventory();
                first.spawnWithMessage(viewer);
                playActionSound(viewer);
                return;
            }
        }
        playDenySound(viewer);
        sendConfiguredMessage(viewer, "no-pets-available", "");
    }

    void handleCarryAction(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        final PlayerUiState st = stateFor(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (st.commandMode || !GlobalConfig.getInstance().isCarryable() || !pet.isCarryable()) {
            playDenySound(viewer);
            return;
        }
        final boolean currentlyCarried = pet.isCurrentlyCarriedBy(viewer) || pet.isCarriedOnHead();
        final boolean ok = pet.setCarriedByOwner(viewer, !currentlyCarried);
        if (ok) {
            playActionSound(viewer);
            (!currentlyCarried ? Language.PET_CARRIED : Language.PET_UNCARRIED)
                    .sendMessageFormatted(viewer, new FormatArg("%pet%", plainPetName(pet)));
            if (!currentlyCarried) {
                closeMenu(viewer, ctx);
            } else {
                refreshCurrentView(viewer, MENU_ID_INTERACTION);
            }
        } else {
            playDenySound(viewer);
        }
    }

    void handleMountAction(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        final PlayerUiState st = stateFor(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (st.commandMode || !GlobalConfig.getInstance().isMountable() || !pet.isMountable()) {
            playDenySound(viewer);
            return;
        }
        closeMenu(viewer, ctx);
        if (pet.hasMount(viewer)) {
            pet.dismount(viewer);
            playClickSound(viewer);
        } else {
            PetInteractionMenuListener.mount(viewer, pet);
            playActionSound(viewer);
        }
    }

    void handleInventoryAction(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        final PlayerUiState st = stateFor(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (st.commandMode || pet.getInventorySize() <= 0) {
            playDenySound(viewer);
            return;
        }
        playClickSound(viewer);
        closeMenu(viewer, ctx);
        // 完整保留原版真实物品储存容器 PetInventory
        FoliaScheduler.runEntityNextTick(viewer, () -> {
            if (viewer.isOnline() && pet.isStillHere()) {
                PetInteractionMenuListener.inventory(viewer, pet);
            }
        });
    }

    void handleSignalStickAction(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        final PlayerUiState st = stateFor(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (st.commandMode || !hasSignalStick(pet)) {
            playDenySound(viewer);
            return;
        }
        closeMenu(viewer, ctx);
        pet.giveStickSignals(viewer);
        playActionSound(viewer);
    }

    void handleRenameAction(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (!GlobalConfig.getInstance().isNameable()) {
            playDenySound(viewer);
            return;
        }
        if (pet.getOwner() != null && pet.getOwner().equals(viewer.getUniqueId())) {
            pet.setLastInteractedWith(viewer);
        } else if (viewer.hasPermission(PPermission.ADMIN.getPermission())) {
            pet.setLastOpInteracted(viewer);
        }
        playClickSound(viewer);
        closeMenu(viewer, ctx);
        PetInteractionMenuListener.changeName(viewer);
    }

    void handleOpenSkinsAction(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (!pet.hasSkins()) {
            playDenySound(viewer);
            return;
        }
        playClickSound(viewer);
        openSkins(viewer, pet, 0);
    }

    void handleRevokeSingleAction(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        if (pet == null || !pet.isStillHere()) {
            playDenySound(viewer);
            return;
        }
        PetInteractionMenuListener.revoke(viewer, pet);
        playActionSound(viewer);
        navigateBackFromInteraction(viewer);
    }

    void handleTogglePrimary(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        final PlayerUiState st = stateFor(viewer);
        if (pet == null) {
            playDenySound(viewer);
            return;
        }
        if (pet.isStillHere()) {
            if (!st.commandMode && GlobalConfig.getInstance().isMountable() && pet.isMountable()) {
                handleMountAction(viewer, ctx);
                return;
            }
            if (!st.commandMode && GlobalConfig.getInstance().isCarryable() && pet.isCarryable()) {
                handleCarryAction(viewer, ctx);
                return;
            }
            handleRevokeSingleAction(viewer, ctx);
            return;
        }
        // 已收回时的兜底：重新召唤
        closeMenu(viewer, ctx);
        final Pet template = Pet.getFromId(pet.getId());
        if (template != null) {
            template.spawnWithMessage(viewer);
            playActionSound(viewer);
        } else {
            playDenySound(viewer);
        }
    }

    void handleApplySkin(@NotNull final Player viewer, @Nullable final MenuContext ctx, @NotNull final PetSkin skin) {
        final Pet pet = resolveSelectedPet(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        closeMenu(viewer, ctx);
        if (skin.apply(pet)) {
            Language.SKIN_APPLIED.sendMessage(viewer);
            playActionSound(viewer);
        } else {
            Language.SKIN_COULD_NOT_APPLY.sendMessage(viewer);
            playDenySound(viewer);
        }
    }

    void handleResetSkin(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        final Pet pet = resolveSelectedPet(viewer);
        if (pet == null || !pet.isStillHere()) {
            closeMenu(viewer, ctx);
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (pet.getActiveSkin() == null) {
            playClickSound(viewer);
            openInteraction(viewer, pet, pet.isMount(), stateFor(viewer).commandMode);
            return;
        }
        closeMenu(viewer, ctx);
        if (pet.resetSkin()) {
            playActionSound(viewer);
            sendConfiguredMessage(viewer, "skin-reset", "");
        } else {
            playDenySound(viewer);
        }
    }

    void navigateBackFromInteraction(@NotNull final Player viewer) {
        final PlayerUiState st = stateFor(viewer);
        final ReturnPage back = st.returnPage;
        if (back == ReturnPage.MOUNTS || (back == null && st.selectedIsMount)) {
            openMounts(viewer, resolveTargetOwner(viewer), 0);
        } else {
            openPets(viewer, resolveTargetOwner(viewer), resolveFilterCategory(viewer), 0);
        }
    }

    void handlePrevPage(@NotNull final MenuContext ctx) {
        if (ctx.page() <= 0) {
            playDenySound(ctx.viewer());
            return;
        }
        playClickSound(ctx.viewer());
        ctx.page(ctx.page() - 1);
        ctx.menu().refresh();
    }

    void handleNextPage(@NotNull final MenuContext ctx) {
        final int totalPages = ctx.pageCount();
        if (totalPages <= 1 || ctx.page() + 1 >= totalPages) {
            playDenySound(ctx.viewer());
            return;
        }
        playClickSound(ctx.viewer());
        ctx.page(ctx.page() + 1);
        ctx.menu().refresh();
    }

    private static void closeMenu(@NotNull final Player viewer, @Nullable final MenuContext ctx) {
        if (ctx != null && ctx.menu() != null) {
            ctx.menu().close();
        } else {
            viewer.closeInventory();
        }
    }

    void refreshCurrentView(@NotNull final Player viewer, @Nullable final String expectedMenuId) {
        final InventoryHolder holder = viewer.getOpenInventory().getTopInventory().getHolder();
        if (holder instanceof final MenuView view && !view.isClosed()) {
            view.refresh();
            final String key = expectedMenuId != null
                    ? expectedMenuId
                    : (view.definition() == null ? null : view.definition().key());
            if (this.titleDecorator == null || !this.titleDecorator.isOverlayActive(viewer, key)) {
                view.refreshTitle();
            }
        }
    }

    // ==================== Conditions, Placeholders & Sounds ====================

    private boolean evaluateCondition(@Nullable final MenuContext ctx, final String check) {
        final Player viewer = ctx == null ? null : ctx.viewer();
        if (viewer == null) {
            return false;
        }
        final PlayerUiState st = stateFor(viewer);
        final Pet pet = resolveSelectedPet(viewer);
        return switch (check) {
            case "has_active_pet" -> !activePetsOf(viewer).isEmpty();
            case "has_active_mount" -> activePetsOf(viewer).stream().anyMatch(p -> p.isMount() || p.isMountable());
            case "has_any_pet" -> !queryPets(viewer).isEmpty();
            case "has_any_mount" -> !queryMounts(viewer).isEmpty();
            case "is_filtered" -> resolveFilterCategory(viewer) != null;
            case "pet_active" -> pet != null && pet.isStillHere();
            case "is_mount" -> pet != null && (pet.isMount() || pet.isMountable());
            case "can_mount" -> !st.commandMode && pet != null && pet.isStillHere()
                    && GlobalConfig.getInstance().isMountable() && pet.isMountable();
            case "is_riding" -> !st.commandMode && pet != null && pet.isStillHere() && pet.hasMount(viewer);
            case "can_carry" -> !st.commandMode && pet != null && pet.isStillHere()
                    && GlobalConfig.getInstance().isCarryable() && pet.isCarryable();
            case "is_carried" -> !st.commandMode && pet != null && pet.isStillHere()
                    && (pet.isCurrentlyCarriedBy(viewer) || pet.isCarriedOnHead());
            case "has_inventory" -> !st.commandMode && pet != null && pet.isStillHere() && pet.getInventorySize() > 0;
            case "has_signal_stick" -> !st.commandMode && pet != null && pet.isStillHere() && hasSignalStick(pet);
            case "can_rename" -> pet != null && pet.isStillHere() && GlobalConfig.getInstance().isNameable();
            case "has_skins" -> pet != null && pet.isStillHere() && pet.hasSkins();
            case "has_active_skin" -> pet != null && pet.isStillHere() && pet.getActiveSkin() != null;
            case "can_prev_page" -> ctx.page() > 0;
            case "can_next_page" -> {
                final int count = ctx.pageCount();
                yield count > 1 && ctx.page() + 1 < count;
            }
            default -> false;
        };
    }

    Map<String, String> buildVariables(@NotNull final Player viewer) {
        final PetChestCardSpec spec = this.cardSpec;
        final Player owner = resolveTargetOwner(viewer);
        final Category filter = resolveFilterCategory(viewer);
        final List<Pet> pets = queryPets(viewer);
        final List<Pet> mounts = queryMounts(viewer);
        final List<CategoryEntry> cats = queryCategories(viewer);
        final List<Pet> active = activePetsOf(viewer);
        final Pet firstActive = active.isEmpty() ? null : active.getFirst();
        Pet firstActiveMount = null;
        for (final Pet p : active) {
            if (p.isMount() || p.isMountable()) {
                firstActiveMount = p;
                break;
            }
        }
        final Pet selected = resolveSelectedPet(viewer);

        final String allLabel = spec == null ? "全部" : spec.label("all-pets", "全部");
        final String noneLabel = spec == null ? "无" : spec.label("none-active", "无");

        final Map<String, String> vars = new LinkedHashMap<>();
        vars.put("player", viewer.getName());
        vars.put("target_owner", owner.getName());
        vars.put("filter_label", filter == null ? allLabel : plainCategoryName(filter));
        vars.put("pets_count", String.valueOf(pets.size()));
        vars.put("mounts_count", String.valueOf(mounts.size()));
        vars.put("categories_count", String.valueOf(cats.size()));
        vars.put("active_count", String.valueOf(active.size()));
        vars.put("active_pet_name", firstActive == null ? noneLabel : plainPetName(firstActive));
        vars.put("active_mount_name", firstActiveMount == null ? noneLabel : plainPetName(firstActiveMount));

        if (selected != null) {
            vars.put("pet_name", plainPetName(selected));
            vars.put("pet_type", (selected.isMount() || selected.isMountable())
                    ? (spec == null ? "坐骑" : spec.label("mount-type", "坐骑"))
                    : (spec == null ? "宠物" : spec.label("pet-type", "宠物")));
            vars.put("pet_nickname", resolveNickname(selected, spec));
            vars.put("pet_status", resolvePetStatus(viewer, selected, spec));
            vars.put("pet_skin", resolveSkinName(selected, spec));
            vars.put("pet_inv_size", String.valueOf(Math.max(0, selected.getInventorySize())));
            vars.put("pet_stick_name", resolveStickName(selected, spec));
            vars.put("skins_count", String.valueOf(queryAllowedSkins(viewer, selected).size()));
        } else {
            vars.put("pet_name", noneLabel);
            vars.put("pet_type", spec == null ? "宠物" : spec.label("pet-type", "宠物"));
            vars.put("pet_nickname", spec == null ? "未设置" : spec.label("default-nickname", "未设置"));
            vars.put("pet_status", spec == null ? "未出战" : spec.label("status-idle", "未出战"));
            vars.put("pet_skin", spec == null ? "默认外观" : spec.label("default-skin", "默认外观"));
            vars.put("pet_inv_size", "0");
            vars.put("pet_stick_name", spec == null ? "互动道具" : spec.label("default-stick", "互动道具"));
            vars.put("skins_count", "0");
        }
        return vars;
    }

    private void dispatchBackMenuCommand(@NotNull final Player viewer, final String explicitCmd) {
        final String template = !explicitCmd.isBlank()
                ? explicitCmd
                : GlobalConfig.getInstance().getChestMenuBackCommand();
        if (template == null || template.isBlank()) {
            return;
        }
        String resolved = template.replace("{player}", viewer.getName()).trim();
        if (resolved.startsWith("/")) {
            resolved = resolved.substring(1).trim();
        }
        if (resolved.isEmpty()) {
            return;
        }
        final String command = resolved;
        // 必须在 Folia GlobalRegionScheduler 上调度控制台指令，严禁在 EntityScheduler 线程执行
        FoliaScheduler.runGlobal(() -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command));
    }

    void playClickSound(@Nullable final Player viewer) {
        final GlobalConfig cfg = GlobalConfig.getInstance();
        playSound(viewer, cfg.getChestMenuClickSound(), cfg.getChestMenuClickSoundVolume(), cfg.getChestMenuClickSoundPitch());
    }

    void playActionSound(@Nullable final Player viewer) {
        final GlobalConfig cfg = GlobalConfig.getInstance();
        playSound(viewer, cfg.getChestMenuActionSound(), cfg.getChestMenuActionSoundVolume(), cfg.getChestMenuActionSoundPitch());
    }

    void playDenySound(@Nullable final Player viewer) {
        final GlobalConfig cfg = GlobalConfig.getInstance();
        playSound(viewer, cfg.getChestMenuDenySound(), cfg.getChestMenuDenySoundVolume(), cfg.getChestMenuDenySoundPitch());
    }

    private static void playSound(@Nullable final Player viewer, @Nullable final String sound,
                                  final float volume, final float pitch) {
        if (viewer == null || !viewer.isOnline() || sound == null || sound.isBlank()) {
            return;
        }
        try {
            viewer.playSound(viewer.getLocation(), sound.trim(), volume, pitch);
        } catch (final Throwable ignored) {
        }
    }

    private void sendConfiguredMessage(@NotNull final Player viewer,
                                       @NotNull final String key,
                                       @NotNull final String fallback) {
        sendConfiguredMessage(viewer, key, fallback, Collections.emptyMap());
    }

    private void sendConfiguredMessage(@NotNull final Player viewer,
                                       @NotNull final String key,
                                       @NotNull final String fallback,
                                       @NotNull final Map<String, String> extraVars) {
        final PetChestCardSpec spec = this.cardSpec;
        final String raw = spec == null ? fallback : spec.message(key, fallback);
        if (raw == null || raw.isBlank()) {
            return;
        }
        final Map<String, String> vars = new LinkedHashMap<>(buildVariables(viewer));
        vars.putAll(extraVars);
        final String expanded = PetChestCardSpec.replaceVars(raw, vars);
        viewer.sendMessage(PetChestCardSpec.parseRich(expanded));
    }

    private void ensureBundledConfigs() {
        for (final String path : ALL_CONFIG_PATHS) {
            final File disk = new File(plugin.getDataFolder(), path);
            if (!disk.isFile() && plugin.getResource(path) != null) {
                plugin.saveResource(path, false);
            }
        }
    }

    private static boolean hasSignalStick(@NotNull final Pet pet) {
        return pet.getSignals() != null
                && !pet.getSignals().isEmpty()
                && pet.isEnableSignalStickFromMenu()
                && pet.getSignalStick() != null;
    }

    private static String plainPetName(@NotNull final Pet pet) {
        final ItemStack icon = pet.getIcon();
        if (icon != null && icon.hasItemMeta()) {
            final Component display = icon.getItemMeta().displayName();
            if (display != null) {
                final String plain = PlainTextComponentSerializer.plainText().serialize(display).trim();
                if (!plain.isEmpty()) {
                    return plain;
                }
            }
        }
        return pet.getId();
    }

    private static String plainCategoryName(@NotNull final Category category) {
        if (category.getIcon() != null && category.getIcon().hasItemMeta()) {
            final Component display = category.getIcon().getItemMeta().displayName();
            if (display != null) {
                final String plain = PlainTextComponentSerializer.plainText().serialize(display).trim();
                if (!plain.isEmpty()) {
                    return plain;
                }
            }
        }
        final String raw = category.getDisplayName() != null ? category.getDisplayName() : category.getId();
        return raw.replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
    }

    private static String resolveNickname(@NotNull final Pet pet, @Nullable final PetChestCardSpec spec) {
        final String cur = pet.getCurrentName();
        final String removeTag = Language.TAG_TO_REMOVE_NAME.getMessage();
        if (cur != null && !cur.isBlank() && (removeTag == null || !cur.equalsIgnoreCase(removeTag))) {
            return cur.replaceAll("§[0-9a-fk-orA-FK-OR]", "").trim();
        }
        return spec == null ? "未设置" : spec.label("default-nickname", "未设置");
    }

    private static String resolvePetStatus(@NotNull final Player viewer,
                                           @NotNull final Pet pet,
                                           @Nullable final PetChestCardSpec spec) {
        if (!pet.isStillHere()) {
            return spec == null ? "未出战" : spec.label("status-idle", "未出战");
        }
        if (pet.hasMount(viewer)) {
            return spec == null ? "骑乘中" : spec.label("status-riding", "骑乘中");
        }
        if (pet.isCurrentlyCarriedBy(viewer) || pet.isCarriedOnHead()) {
            return spec == null ? "顶在头上" : spec.label("status-carried", "顶在头上");
        }
        return spec == null ? "出战中" : spec.label("status-active", "出战中");
    }

    private static String resolveSkinName(@NotNull final Pet pet, @Nullable final PetChestCardSpec spec) {
        final PetSkin active = pet.getActiveSkin();
        if (active == null) {
            return spec == null ? "默认外观" : spec.label("default-skin", "默认外观");
        }
        final ItemStack icon = active.getIcon();
        if (icon != null && icon.hasItemMeta()) {
            final Component display = icon.getItemMeta().displayName();
            if (display != null) {
                final String plain = PlainTextComponentSerializer.plainText().serialize(display).trim();
                if (!plain.isEmpty()) {
                    return plain;
                }
            }
        }
        return active.getMythicMobId();
    }

    private static String resolveStickName(@NotNull final Pet pet, @Nullable final PetChestCardSpec spec) {
        final ItemStack stick = pet.getSignalStick();
        if (stick != null && stick.hasItemMeta()) {
            final Component display = stick.getItemMeta().displayName();
            if (display != null) {
                final String plain = PlainTextComponentSerializer.plainText().serialize(display).trim();
                if (!plain.isEmpty()) {
                    return plain;
                }
            }
        }
        return spec == null ? "互动道具" : spec.label("default-stick", "互动道具");
    }

    enum ReturnPage {
        PETS,
        MOUNTS,
        CATEGORIES
    }

    record CategoryEntry(Category category, int ownedCount, int totalCount) {
    }

    static final class PlayerUiState {
        volatile UUID targetOwnerUuid;
        volatile String targetOwnerName;
        volatile String filterCategoryId;
        volatile CategoryType categoryFilterType;
        volatile Pet selectedPet;
        volatile String selectedPetId;
        volatile boolean selectedIsMount;
        volatile boolean commandMode;
        volatile ReturnPage returnPage;
    }
}
