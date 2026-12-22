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
                "`pet_card`......`prev``next`",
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
                "`cur_skin``cur_skin``cur_skin``cur_skin`.`reset_skin``reset_skin``reset_skin``reset_skin`",
                "`cur_skin``cur_skin``cur_skin``cur_skin`.`reset_skin``reset_skin``reset_skin``reset_skin`",
                "`cur_skin``cur_skin``cur_skin``cur_skin`.`reset_skin``reset_skin``reset_skin``reset_skin`",
                "`back`.......`close`"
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

        // 纯状态预览卡（不触发跳页）
        b.symbol("cur_skin")
                .of(Items.of(Material.ARMOR_STAND).name("<bold><#F0ABFC>✦ 当前穿戴外观</#F0ABFC></bold>"));

        b.symbol("reset_skin")
                .clickCooldown(350L)
                .of(Items.of(Material.MILK_BUCKET).name("<bold><#FFD166>↺ 恢复默认外观</#FFD166></bold>"))
                .onClick((slot, ctx) -> manager.handleResetSkin(ctx.viewer(), ctx));

        b.symbol("back")
                .of(Items.of(Material.ARROW).name("<#F8FAFC>◀ 返回伙伴互动</#F8FAFC>"))
                .onClick((slot, ctx) -> manager.handleReturnFromSkins(ctx.viewer()));

        b.symbol("close")
                .of(Items.of(Material.BARRIER).name("<#F87171>关闭菜单</#F87171>"))
                .onClick((slot, ctx) -> {
                    manager.playClickSound(ctx.viewer());
                    ctx.menu().close();
                });
    }
}
