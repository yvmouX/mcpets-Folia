package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.menu.Interaction;
import cn.yvmou.ylib.menu.Items;
import cn.yvmou.ylib.menu.MenuBuilder;
import cn.yvmou.ylib.menu.MenuConfig;
import cn.yvmou.ylib.menu.MenuTemplate;
import cn.yvmou.ylib.menu.PageSource;
import fr.nocsy.mcpets.data.Pet;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 我的宠物列表箱子界面（配置驱动：{@code gui/chest_pets.yml}）。
 */
@MenuConfig(path = PetChestManager.PETS_CONFIG_PATH, version = 2)
public final class PetsChestMenu implements MenuTemplate {

    private final PetChestManager manager;

    public PetsChestMenu(final PetChestManager manager) {
        this.manager = manager;
    }

    @Override
    public String menuId() {
        return PetChestManager.MENU_ID_PETS;
    }

    @Override
    public String title() {
        return "<bold><#FFD166>✦ 我的宠物</#FFD166></bold> <#6B7280>· {filter_label} ({pets_count})</#6B7280>";
    }

    @Override
    public boolean hidePlayerInventory() {
        return true;
    }

    @Override
    public String[] layout() {
        return new String[]{
                "`info`.....`prev``next``revoke_active`",
                ".PPPPPPP.",
                ".PPPPPPP.",
                ".PPPPPPP.",
                ".PPPPPPP.",
                "........."
        };
    }

    @Override
    public String[] playerLayout() {
        return new String[]{
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_cats``tab_cats``tab_cats`",
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_cats``tab_cats``tab_cats`",
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_cats``tab_cats``tab_cats`",
                "`back_menu`.`manage_active``manage_active``manage_active``manage_active``manage_active`.`close`"
        };
    }

    @Override
    public void declare(final MenuBuilder b) {
        b.interaction(Interaction.READ_ONLY);
        b.clickCooldown(250L);
        b.allowUndefinedDotAsEmpty(true);

        b.symbol("info")
                .of(Items.ofCustom("head:{target_owner}").name("<bold><#FFD166>✦ {target_owner}</#FFD166></bold>"));

        b.symbol("prev")
                .of(Items.of(Material.SPECTRAL_ARROW).name("<#F8FAFC>◀ 上一页</#F8FAFC>"))
                .onClick((slot, ctx) -> manager.handlePrevPage(ctx));

        b.symbol("next")
                .of(Items.of(Material.SPECTRAL_ARROW).name("<#F8FAFC>下一页 ▶</#F8FAFC>"))
                .onClick((slot, ctx) -> manager.handleNextPage(ctx));

        b.symbol("revoke_active")
                .clickCooldown(350L)
                .of(Items.of(Material.RED_DYE).name("<#F87171>✕ 收回出战宠物</#F87171>"))
                .onClick((slot, ctx) -> manager.handleRevokeAllActive(ctx.viewer(), ctx));

        b.symbol('P', "pet_entry")
                .pageItems(new PageSource() {
                    @Override
                    public List<ItemStack> fetch(final Player viewer, final int page, final int perPage) {
                        final List<Pet> list = manager.queryPets(viewer);
                        if (list.isEmpty()) {
                            return manager.buildEmptyCenteredPage(viewer, menuId(), page, perPage);
                        }
                        final int start = page * perPage;
                        if (start >= list.size()) {
                            return Collections.emptyList();
                        }
                        final int end = Math.min(list.size(), start + perPage);
                        final boolean viewingSelf = manager.isViewingSelf(viewer);
                        final Map<String, Pet> activeById = viewingSelf
                                ? manager.indexActivePets(viewer)
                                : Collections.emptyMap();
                        final List<ItemStack> out = new ArrayList<>(end - start);
                        for (int i = start; i < end; i++) {
                            final Pet pet = list.get(i);
                            out.add(manager.renderPetListEntry(
                                    viewer, pet, activeById.get(pet.getId()), viewingSelf, menuId(), "pet-card"));
                        }
                        return out;
                    }

                    @Override
                    public int total(final Player viewer) {
                        return manager.queryPets(viewer).size();
                    }
                })
                .onClick((slot, ctx) -> {
                    final List<Pet> list = manager.queryPets(ctx.viewer());
                    final int idx = ctx.page() * ctx.perPage() + ctx.indexInSymbol(slot);
                    if (idx < 0 || idx >= list.size()) {
                        return;
                    }
                    manager.handlePetSlotClick(ctx, list.get(idx), false);
                });

        b.symbol("tab_pets")
                .of(Items.of(Material.PAPER).name("<bold><#FFD166>✦ 我的宠物</#FFD166></bold>"))
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    if (manager.resolveFilterCategory(viewer) != null) {
                        manager.playClickSound(viewer);
                        manager.openPets(viewer, manager.resolveTargetOwner(viewer), null, 0);
                    }
                });

        b.symbol("tab_mounts")
                .of(Items.of(Material.SADDLE).name("<#7DD3FC>✦ 我的坐骑</#7DD3FC>"))
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    manager.playClickSound(viewer);
                    manager.openMounts(viewer, manager.resolveTargetOwner(viewer), 0);
                });

        b.symbol("tab_cats")
                .of(Items.of(Material.BOOK).name("<#F0ABFC>✦ 宠物分类</#F0ABFC>"))
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    manager.playClickSound(viewer);
                    manager.openCategories(viewer, null, 0);
                });

        // 行为由 YAML icons.back_menu.actions 驱动（mcpets_back_menu）
        b.symbol("back_menu")
                .of(Items.of(Material.ARROW).name("<#F8FAFC>◀ 返回上级菜单</#F8FAFC>"));

        b.symbol("manage_active")
                .clickCooldown(350L)
                .of(Items.of(Material.NETHER_STAR).name("<bold><#52E585>✦ 管理出战宠物</#52E585></bold>"))
                .onClick((slot, ctx) -> manager.handleManageActive(ctx.viewer(), false));

        b.symbol("close")
                .of(Items.of(Material.BARRIER).name("<#F87171>关闭菜单</#F87171>"))
                .onClick((slot, ctx) -> {
                    manager.playClickSound(ctx.viewer());
                    ctx.menu().close();
                });
    }
}
