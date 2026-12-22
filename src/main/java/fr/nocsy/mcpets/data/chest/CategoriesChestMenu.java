package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.menu.Interaction;
import cn.yvmou.ylib.menu.Items;
import cn.yvmou.ylib.menu.MenuBuilder;
import cn.yvmou.ylib.menu.MenuConfig;
import cn.yvmou.ylib.menu.MenuTemplate;
import cn.yvmou.ylib.menu.PageSource;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 宠物分类列表箱子界面（配置驱动：{@code gui/chest_categories.yml}）。
 */
@MenuConfig(path = PetChestManager.CATEGORIES_CONFIG_PATH, version = 2)
public final class CategoriesChestMenu implements MenuTemplate {

    private final PetChestManager manager;

    public CategoriesChestMenu(final PetChestManager manager) {
        this.manager = manager;
    }

    @Override
    public String menuId() {
        return PetChestManager.MENU_ID_CATEGORIES;
    }

    @Override
    public String title() {
        return "<bold><#F0ABFC>✦ 宠物分类</#F0ABFC></bold> <#6B7280>· ({categories_count})</#6B7280>";
    }

    @Override
    public boolean hidePlayerInventory() {
        return true;
    }

    @Override
    public String[] layout() {
        return new String[]{
                "`info`......`prev``next`",
                ".CCCCCCC.",
                ".CCCCCCC.",
                ".CCCCCCC.",
                ".CCCCCCC.",
                "........."
        };
    }

    @Override
    public String[] playerLayout() {
        return new String[]{
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_cats``tab_cats``tab_cats`",
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_cats``tab_cats``tab_cats`",
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_cats``tab_cats``tab_cats`",
                "`back_menu`..`active_bar``active_icon``active_bar`..`close`"
        };
    }

    @Override
    public void declare(final MenuBuilder b) {
        b.interaction(Interaction.READ_ONLY);
        b.clickCooldown(250L);
        b.allowUndefinedDotAsEmpty(true);

        b.symbol("info")
                .of(Items.ofCustom("head:{target_owner}").name("<bold><#F0ABFC>✦ 宠物分类总览</#F0ABFC></bold>"));

        b.symbol("prev")
                .of(Items.of(Material.SPECTRAL_ARROW).name("<#F8FAFC>◀ 上一页</#F8FAFC>"))
                .onClick((slot, ctx) -> manager.handlePrevPage(ctx));

        b.symbol("next")
                .of(Items.of(Material.SPECTRAL_ARROW).name("<#F8FAFC>下一页 ▶</#F8FAFC>"))
                .onClick((slot, ctx) -> manager.handleNextPage(ctx));

        b.symbol('C', "category_entry")
                .pageItems(new PageSource() {
                    @Override
                    public List<ItemStack> fetch(final Player viewer, final int page, final int perPage) {
                        final List<PetChestManager.CategoryEntry> list = manager.queryCategories(viewer);
                        if (list.isEmpty()) {
                            return manager.buildEmptyCenteredPage(viewer, menuId(), page, perPage);
                        }
                        final int start = page * perPage;
                        if (start >= list.size()) {
                            return Collections.emptyList();
                        }
                        final int end = Math.min(list.size(), start + perPage);
                        final List<ItemStack> out = new ArrayList<>(end - start);
                        for (int i = start; i < end; i++) {
                            out.add(manager.renderCategoryEntry(viewer, list.get(i)));
                        }
                        return out;
                    }

                    @Override
                    public int total(final Player viewer) {
                        return manager.queryCategories(viewer).size();
                    }
                })
                .onClick((slot, ctx) -> {
                    final List<PetChestManager.CategoryEntry> list = manager.queryCategories(ctx.viewer());
                    final int idx = ctx.page() * ctx.perPage() + ctx.indexInSymbol(slot);
                    if (idx < 0 || idx >= list.size()) {
                        return;
                    }
                    final Player viewer = ctx.viewer();
                    manager.playClickSound(viewer);
                    manager.openPets(viewer, manager.resolveTargetOwner(viewer), list.get(idx).category(), 0);
                });

        b.symbol("tab_pets")
                .of(Items.of(Material.PAPER).name("<#FFD166>✦ 我的宠物</#FFD166>"))
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    manager.playClickSound(viewer);
                    manager.openPets(viewer, manager.resolveTargetOwner(viewer), null, 0);
                });

        b.symbol("tab_mounts")
                .of(Items.of(Material.SADDLE).name("<#7DD3FC>✦ 我的坐骑</#7DD3FC>"))
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    manager.playClickSound(viewer);
                    manager.openMounts(viewer, manager.resolveTargetOwner(viewer), 0);
                });

        b.symbol("tab_cats")
                .of(Items.of(Material.BOOK).name("<bold><#F0ABFC>✦ 宠物分类</#F0ABFC></bold>"));

        b.symbol("back_menu")
                .of(Items.of(Material.ARROW).name("<#F8FAFC>◀ 返回图鉴与装扮</#F8FAFC>"));

        b.symbol("active_bar")
                .clickCooldown(300L)
                .of(Items.of(Material.PAPER).name("<#9CA3AF>当前无出战伙伴</#9CA3AF>"))
                .onClick((slot, ctx) -> manager.handleActiveBarClick(ctx, false, menuId()));

        b.symbol("active_icon")
                .clickCooldown(300L)
                .of(Items.ofStack(ctx -> manager.buildActiveSummaryIcon(ctx.viewer(), false)))
                .onClick((slot, ctx) -> manager.handleActiveBarClick(ctx, false, menuId()));

        b.symbol("close")
                .of(Items.of(Material.BARRIER).name("<#F87171>关闭菜单</#F87171>"))
                .onClick((slot, ctx) -> {
                    manager.playClickSound(ctx.viewer());
                    ctx.menu().close();
                });
    }
}
