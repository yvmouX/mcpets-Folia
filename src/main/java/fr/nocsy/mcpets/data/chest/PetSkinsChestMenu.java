package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.menu.Interaction;
import cn.yvmou.ylib.menu.Items;
import cn.yvmou.ylib.menu.MenuBuilder;
import cn.yvmou.ylib.menu.MenuConfig;
import cn.yvmou.ylib.menu.MenuTemplate;
import cn.yvmou.ylib.menu.PageSource;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.PetSkin;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 宠物外观皮肤选择箱子界面（配置驱动：{@code gui/chest_skins.yml}）。
 */
@MenuConfig(path = PetChestManager.SKINS_CONFIG_PATH, version = 2)
public final class PetSkinsChestMenu implements MenuTemplate {

    private final PetChestManager manager;

    public PetSkinsChestMenu(final PetChestManager manager) {
        this.manager = manager;
    }

    @Override
    public String menuId() {
        return PetChestManager.MENU_ID_SKINS;
    }

    @Override
    public String title() {
        return "<bold><#F0ABFC>✦ {pet_name} · 外观皮肤</#F0ABFC></bold> <#6B7280>({skins_count})</#6B7280>";
    }

    @Override
    public boolean hidePlayerInventory() {
        return true;
    }

    @Override
    public String[] layout() {
        return new String[]{
                "`pet_card`.....`prev``next``back_interact`",
                ".SSSSSSS.",
                ".SSSSSSS.",
                ".SSSSSSS.",
                ".SSSSSSS.",
                "........."
        };
    }

    @Override
    public String[] playerLayout() {
        return new String[]{
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_interact``tab_interact``tab_interact`",
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_interact``tab_interact``tab_interact`",
                "`tab_pets``tab_pets``tab_pets``tab_mounts``tab_mounts``tab_mounts``tab_interact``tab_interact``tab_interact`",
                "`back`.`reset_skin``reset_skin``reset_skin``reset_skin``reset_skin`.`close`"
        };
    }

    @Override
    public void declare(final MenuBuilder b) {
        b.interaction(Interaction.READ_ONLY);
        b.clickCooldown(250L);
        b.allowUndefinedDotAsEmpty(true);

        b.symbol("pet_card")
                .of(Items.ofStack(ctx -> manager.buildPetCard(ctx.viewer(), menuId())));

        b.symbol("prev")
                .of(Items.of(Material.SPECTRAL_ARROW).name("<#F8FAFC>◀ 上一页</#F8FAFC>"))
                .onClick((slot, ctx) -> manager.handlePrevPage(ctx));

        b.symbol("next")
                .of(Items.of(Material.SPECTRAL_ARROW).name("<#F8FAFC>下一页 ▶</#F8FAFC>"))
                .onClick((slot, ctx) -> manager.handleNextPage(ctx));

        b.symbol("back_interact")
                .of(Items.of(Material.ARROW).name("<#F8FAFC>◀ 返回宠物互动</#F8FAFC>"))
                .onClick((slot, ctx) -> returnToInteraction(ctx.viewer()));

        b.symbol('S', "skin_entry")
                .pageItems(new PageSource() {
                    @Override
                    public List<ItemStack> fetch(final Player viewer, final int page, final int perPage) {
                        final Pet pet = manager.resolveSelectedPet(viewer);
                        final List<PetSkin> skins = manager.queryAllowedSkins(viewer, pet);
                        if (skins.isEmpty()) {
                            return manager.buildEmptyCenteredPage(viewer, menuId(), page, perPage);
                        }
                        final int start = page * perPage;
                        if (start >= skins.size()) {
                            return Collections.emptyList();
                        }
                        final int end = Math.min(skins.size(), start + perPage);
                        final PetSkin activeSkin = pet == null ? null : pet.getActiveSkin();
                        final List<ItemStack> out = new ArrayList<>(end - start);
                        for (int i = start; i < end; i++) {
                            final PetSkin skin = skins.get(i);
                            final boolean isActive = activeSkin != null && activeSkin.getUuid().equals(skin.getUuid());
                            out.add(manager.renderSkinEntry(viewer, skin, isActive));
                        }
                        return out;
                    }

                    @Override
                    public int total(final Player viewer) {
                        return manager.queryAllowedSkins(viewer, manager.resolveSelectedPet(viewer)).size();
                    }
                })
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    final Pet pet = manager.resolveSelectedPet(viewer);
                    final List<PetSkin> skins = manager.queryAllowedSkins(viewer, pet);
                    final int idx = ctx.page() * ctx.perPage() + ctx.indexInSymbol(slot);
                    if (idx < 0 || idx >= skins.size()) {
                        return;
                    }
                    manager.handleApplySkin(viewer, ctx, skins.get(idx));
                });

        b.symbol("tab_pets")
                .of(Items.of(Material.PAPER).name("<#FFD166>✦ 我的宠物</#FFD166>"))
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    manager.playClickSound(viewer);
                    manager.openPets(viewer, viewer, null, 0);
                });

        b.symbol("tab_mounts")
                .of(Items.of(Material.SADDLE).name("<#7DD3FC>✦ 我的坐骑</#7DD3FC>"))
                .onClick((slot, ctx) -> {
                    final Player viewer = ctx.viewer();
                    manager.playClickSound(viewer);
                    manager.openMounts(viewer, viewer, 0);
                });

        b.symbol("tab_interact")
                .of(Items.of(Material.ARMOR_STAND).name("<bold><#F0ABFC>✦ 返回互动</#F0ABFC></bold>"))
                .onClick((slot, ctx) -> returnToInteraction(ctx.viewer()));

        b.symbol("back")
                .of(Items.of(Material.ARROW).name("<#F8FAFC>◀ 返回宠物互动</#F8FAFC>"))
                .onClick((slot, ctx) -> returnToInteraction(ctx.viewer()));

        b.symbol("reset_skin")
                .clickCooldown(350L)
                .of(Items.of(Material.MILK_BUCKET).name("<bold><#FFD166>↺ 恢复默认外观</#FFD166></bold>"))
                .onClick((slot, ctx) -> manager.handleResetSkin(ctx.viewer(), ctx));

        b.symbol("close")
                .of(Items.of(Material.BARRIER).name("<#F87171>关闭菜单</#F87171>"))
                .onClick((slot, ctx) -> {
                    manager.playClickSound(ctx.viewer());
                    ctx.menu().close();
                });
    }

    private void returnToInteraction(final Player viewer) {
        manager.playClickSound(viewer);
        final Pet pet = manager.resolveSelectedPet(viewer);
        if (pet != null && pet.isStillHere()) {
            manager.openInteraction(viewer, pet, pet.isMount(), manager.stateFor(viewer).commandMode);
        } else {
            manager.navigateBackFromInteraction(viewer);
        }
    }
}
