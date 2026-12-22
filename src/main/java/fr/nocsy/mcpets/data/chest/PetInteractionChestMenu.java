package fr.nocsy.mcpets.data.chest;

import cn.yvmou.ylib.menu.Interaction;
import cn.yvmou.ylib.menu.Items;
import cn.yvmou.ylib.menu.MenuBuilder;
import cn.yvmou.ylib.menu.MenuConfig;
import cn.yvmou.ylib.menu.MenuTemplate;
import org.bukkit.Material;

/**
 * 宠物 / 坐骑互动箱子界面（配置驱动：{@code gui/chest_interaction.yml}）。
 */
@MenuConfig(path = PetChestManager.INTERACTION_CONFIG_PATH, version = 2)
public final class PetInteractionChestMenu implements MenuTemplate {

    private final PetChestManager manager;

    public PetInteractionChestMenu(final PetChestManager manager) {
        this.manager = manager;
    }

    @Override
    public String menuId() {
        return PetChestManager.MENU_ID_INTERACTION;
    }

    @Override
    public String title() {
        return "<bold><#FFD166>✦ {pet_name}</#FFD166></bold> <#6B7280>· {pet_type}互动</#6B7280>";
    }

    @Override
    public boolean hidePlayerInventory() {
        return true;
    }

    @Override
    public String[] layout() {
        return new String[]{
                "`info`.......`status_badge`",
                ".........",
                "....`pet_card`....",
                ".........",
                ".`act_carry`.`act_mount`.`act_inv`.`act_stick`.",
                "........."
        };
    }

    @Override
    public String[] playerLayout() {
        return new String[]{
                "`act_rename``act_rename``act_rename``act_skins``act_skins``act_skins``act_revoke``act_revoke``act_revoke`",
                "`act_rename``act_rename``act_rename``act_skins``act_skins``act_skins``act_revoke``act_revoke``act_revoke`",
                "`act_rename``act_rename``act_rename``act_skins``act_skins``act_skins``act_revoke``act_revoke``act_revoke`",
                "`back`.`toggle_primary``toggle_primary``toggle_primary``toggle_primary``toggle_primary`.`close`"
        };
    }

    @Override
    public void declare(final MenuBuilder b) {
        b.interaction(Interaction.READ_ONLY);
        b.clickCooldown(250L);
        b.allowUndefinedDotAsEmpty(true);

        b.symbol("info")
                .of(Items.ofCustom("head:{player}").name("<bold><#FFD166>✦ {pet_name}</#FFD166></bold>"));

        b.symbol("status_badge")
                .of(Items.of(Material.LIME_DYE).name("<#52E585>● {pet_status}</#52E585>"));

        // 动态成品宠物卡（Lore 模板由 extra.pet-card 配置）
        b.symbol("pet_card")
                .of(Items.ofStack(ctx -> manager.buildPetCard(ctx.viewer(), menuId())));

        b.symbol("act_carry")
                .clickCooldown(300L)
                .of(Items.of(Material.LEAD).name("<#F0ABFC>▲ 顶在头上</#F0ABFC>"))
                .onClick((slot, ctx) -> manager.handleCarryAction(ctx.viewer(), ctx));

        b.symbol("act_mount")
                .clickCooldown(300L)
                .of(Items.of(Material.SADDLE).name("<#7DD3FC>✦ 骑乘出行</#7DD3FC>"))
                .onClick((slot, ctx) -> manager.handleMountAction(ctx.viewer(), ctx));

        b.symbol("act_inv")
                .clickCooldown(300L)
                .of(Items.of(Material.CHEST).name("<#FFD166>✦ 宠物背包</#FFD166>"))
                .onClick((slot, ctx) -> manager.handleInventoryAction(ctx.viewer(), ctx));

        b.symbol("act_stick")
                .clickCooldown(300L)
                .of(Items.of(Material.BLAZE_ROD).name("<#7DD3FC>✦ 互动道具</#7DD3FC>"))
                .onClick((slot, ctx) -> manager.handleSignalStickAction(ctx.viewer(), ctx));

        b.symbol("act_rename")
                .clickCooldown(300L)
                .of(Items.of(Material.NAME_TAG).name("<bold><#FFD166>✎ 宠物重命名</#FFD166></bold>"))
                .onClick((slot, ctx) -> manager.handleRenameAction(ctx.viewer(), ctx));

        b.symbol("act_skins")
                .clickCooldown(300L)
                .of(Items.of(Material.ARMOR_STAND).name("<bold><#F0ABFC>✦ 切换外观皮肤</#F0ABFC></bold>"))
                .onClick((slot, ctx) -> manager.handleOpenSkinsAction(ctx.viewer(), ctx));

        b.symbol("act_revoke")
                .clickCooldown(350L)
                .of(Items.of(Material.RED_DYE).name("<bold><#F87171>✕ 收回宠物</#F87171></bold>"))
                .onClick((slot, ctx) -> manager.handleRevokeSingleAction(ctx.viewer(), ctx));

        b.symbol("back")
                .of(Items.of(Material.ARROW).name("<#F8FAFC>◀ 返回列表</#F8FAFC>"))
                .onClick((slot, ctx) -> {
                    manager.playClickSound(ctx.viewer());
                    manager.navigateBackFromInteraction(ctx.viewer());
                });

        b.symbol("toggle_primary")
                .clickCooldown(350L)
                .of(Items.of(Material.NETHER_STAR).name("<bold><#FFD166>✦ 快捷互动</#FFD166></bold>"))
                .onClick((slot, ctx) -> manager.handleTogglePrimary(ctx.viewer(), ctx));

        b.symbol("close")
                .of(Items.of(Material.BARRIER).name("<#F87171>关闭菜单</#F87171>"))
                .onClick((slot, ctx) -> {
                    manager.playClickSound(ctx.viewer());
                    ctx.menu().close();
                });
    }
}
