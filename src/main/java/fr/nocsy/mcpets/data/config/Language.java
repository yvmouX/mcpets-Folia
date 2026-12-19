package fr.nocsy.mcpets.data.config;

import org.bukkit.entity.Player;
import org.bukkit.command.CommandSender;

import fr.nocsy.mcpets.utils.Utils;

import net.kyori.adventure.text.Component;

public enum Language {

    INVENTORY_PETS_MENU("§0☀ §4宠物 §0☀"),
    INVENTORY_PETS_MENU_INTERACTIONS("§0☀ §4宠物 §0☀"),

    INVENTORY_MOUNTS_MENU("§0☀ §4坐骑 §0☀"),
    INVENTORY_MOUNTS_MENU_INTERACTIONS("§0☀ §4坐骑 §0☀"),

    MOUNT_ITEM_NAME("§6骑乘"),
    MOUNT_ITEM_DESCRIPTION("§7点击骑乘你的宠物"),

    CARRY_ITEM_NAME("§d顶在头上"),
    CARRY_ITEM_DESCRIPTION("§7让宠物乖乖趴在你的头顶"),

    UNCARRY_ITEM_NAME("§e放回地面"),
    UNCARRY_ITEM_DESCRIPTION("§7将头顶的宠物放回地面跟随"),

    RENAME_ITEM_NAME("§6重命名"),
    RENAME_ITEM_DESCRIPTION("§7点击重命名你的宠物"),

    BACK_TO_PETMENU_ITEM_NAME("§c返回菜单"),
    BACK_TO_PETMENU_ITEM_DESCRIPTION("§7点击返回菜单"),

    INVENTORY_ITEM_NAME("§6背包"),
    INVENTORY_ITEM_DESCRIPTION("§7点击打开宠物背包"),

    SKINS_ITEM_NAME("§6皮肤"),
    SKINS_ITEM_DESCRIPTION("§7点击更换宠物皮肤"),

    EQUIPMENT_ITEM_NAME("§6装备"),
    EQUIPMENT_DESCRIPTION("§7点击打开宠物装备"),

    NEXT_PAGE_ITEM_NAME("§6下一页 §7(§e%currentPage%§8/§7%maxPage%)"),
    NEXT_PAGE_ITEM_DESCRIPTION("§e点击§7前往下一页"),

    PREVIOUS_PAGE_ITEM_NAME("§6上一页 §7(§e%currentPage%§8/§7%maxPage%)"),
    PREVIOUS_PAGE_ITEM_DESCRIPTION("§e点击§7返回上一页"),

    NICKNAME("§9昵称：§7%nickname%"),
    NICKNAME_ITEM_LORE("§c点击此处收回宠物"),

    SUMMONED("§7已召唤一只宠物！"),
    REVOKED("§7你的宠物已被收回。"),
    REVOKED_FOR_NEW_ONE("§7你之前的宠物已被收回以召唤新的宠物。"),
    REVOKED_UNKNOWN("§c由于以下原因之一，宠物无法被召唤：" +
            "\n§7- 宠物配置中提供的 §cMythicMob 不存在§7（可尝试用 /mm m spawn 生成排查）。" +
            "\n§7- 当前世界处于 §c和平或简单难度§7。" +
            "\n§7- 某个区域 §c阻止了生物生成§7（锚点可能为敌对生物）。" +
            "\n§7- 存在 §c出生点保护插件§7，请尝试在其他世界或远离出生点处召唤。" +
            "\n§7- 存在其他具有 §c相同 ID§7 的宠物，请确保 ID 唯一。"),
    MYTHICMOB_NULL("§c该宠物无法被召唤。关联的 MythicMob 实体或文件为空或已被移除。"),
    NO_MOB_MATCH("§c该宠物无法被召唤。关联的 MythicMob 未在 MythicMobs 中注册。"),
    NOT_ALLOWED("§c你没有权限召唤此宠物。"),
    OWNER_NOT_FOUND("§c该宠物无法被召唤。找不到召唤者。"),
    REVOKED_BEFORE_CHANGES("§c你的宠物在修改生效前已被收回。"),
    NOT_MOUNTABLE("§c此宠物没有骑乘点。"),
    ALREADY_MOUNTING("§c你已经在骑乘某物，请先下骑后再试。"),
    NOT_MOUNTABLE_HERE("§c你不能在此区域骑乘宠物。"),
    CANT_MOUNT_PET_YET("§c你没有骑乘该宠物的权限。"),
    CANT_FOLLOW_HERE("§c你的宠物无法在此区域跟随你。"),
    TYPE_NAME_IN_CHAT("§a请在聊天框中输入你宠物的名字。"),
    IF_WISH_TO_REMOVE_NAME("§a如果你想移除名字，请在聊天框中输入 §c%tag%§a。"),
    NICKNAME_CHANGED_SUCCESSFULY("§a昵称修改成功！"),
    NICKNAME_NOT_CHANGED("§c昵称无法修改，因为输入为空，请重试。"),
    TAG_TO_REMOVE_NAME("清除"),
    ALREADY_INSIDE_VEHICULE("§7你已经在骑乘某物，请先离开当前坐骑后再使用此功能。"),
    PET_DOESNT_EXIST("§c此宠物不存在，请检查 ID。"),
    PLAYER_NOT_CONNECTED("§c玩家 §6%player%§c 不在线。"),
    BLACKLISTED_WORD("§c重命名操作已取消，词语 %word% 不允许用于宠物名字。"),
    NO_ACTIVE_PET("§c你当前没有激活的宠物。"),
    SPECIFY_PET("§c你有多个激活的宠物，请指定其中一个：§e%pets%"),
    SIGNAL_STICK_GIVEN("§a你获得了一根指令棒。右键施放指令，左键切换指令。"),
    SIGNAL_STICK_SIGNAL("§6当前指令：§e%signal%"),
    LOOP_SPAWN("§c你的宠物已被收回，因为它似乎在频繁传送中出现异常。"),
    REQUIRES_ITEM_IN_HAND("§c你必须手持物品才能更新到配置中。"),
    ITEM_UPDATED("§a物品已成功更新，键为：§e%key%"),
    ITEM_DOESNT_EXIST("§a键为 §e%key%§c 的物品不存在。如需新增，请使用 §eadd§c 参数。"),
    KEY_DOESNT_EXIST("§c指定的键未注册。"),
    KEY_REMOVED("§a该键对应的物品已成功移除。"),
    KEY_ALREADY_EXISTS("§c此键已注册，直接使用该键即可替换当前物品。"),
    KEY_ADDED("§a键已成功添加并关联对应物品。"),
    KEY_LIST("§a可用键："),

    RELOAD_SUCCESS("§a重载成功。"),
    HOW_MANY_PETS_LOADED("§a已成功注册 %numberofpets% 只宠物"),

    REQUIRES_MODELENGINE("§c此插件需要 BetterModel 3.7+ 或 ModelEngine R4.0.6+，当前未满足要求。"),

    USAGE("§c此命令不存在。\n§7查看 wiki：§nhttps://mcpets.gitbook.io/mcpets/tutorials/plugin-features/commands"),
    NO_PERM("§c你没有权限使用此命令。"),
    BLACKLISTED_WORLD("§cMCPets 在此世界已被禁用。"),

    CATEGORY_MENU_TITLE("§0☀ §4宠物 §8- 选择一个分类 §0☀"),
    CATEGORY_DOESNT_EXIST("§c此分类不存在。"),

    PET_INVENTORY_TITLE("§0☀ §4%pet% §8- §0背包 §0☀"),

    PET_INVENTORY_COULDNOT_OPEN("§c此背包无法打开，可能不存在。"),

    PET_SKINS_TITLE("§0☀ §4%pet% §8- §0皮肤 §0☀"),

    SKIN_COULD_NOT_APPLY("§c皮肤无法应用到宠物身上。"),
    SKIN_APPLIED("§a皮肤更换成功！"),

    GLOBAL_RESPAWN_TIMER_RUNNING("§c此宠物无法被召唤，你需要等待 %timeLeft%秒/%cooldown%秒。"),
    RESPAWN_TIMER_RUNNING("§c此宠物无法被召唤，它仍在恢复伤势，需等待 %timeLeft%秒/%cooldown%秒。"),
    REVOKE_TIMER_RUNNING("§c此宠物无法被召唤，它仍在恢复伤势，需等待 %timeLeft%秒/%cooldown%秒。"),

    PLAYER_OR_PET_DOESNT_EXIST("§c此宠物不存在，或该玩家从未在服务器游玩过。"),
    STATS_CLEARED("§a所有统计数据已成功清除！"),
    STATS_CLEARED_FOR_PET_FOR_PLAYER("§a已成功清除玩家 %player% 的宠物 %petId% 的所有统计数据。"),
    STATS_CLEARED_FOR_PET("§a已成功清除宠物 %petId% 的所有统计数据。"),

    PET_TAMING_PROGRESS("§7驯服进度 §a%progress%% §7- %progressbar%"),
    PET_COULD_NOT_EVOLVE("§7你的宠物无法进化，因为 §c你已经拥有该进化形态§7。"),
    PETFOOD_DOESNT_EXIST("§c此宠物食物不存在。"),
    PETUNLOCK_NOPERM("§c你没有权限使用此物品解锁宠物。"),
    PETUNLOCKED("§a恭喜！你已解锁宠物 %petName%！"),
    PETUNLOCKED_ALREADY("§c你已经拥有宠物 §6%petName%§c。"),

    PET_ALREADY_TAMED("§c此宠物已被驯服。"),
    PET_DOESNT_EAT("§c此宠物不能食用该食物。"),
    PET_FOOD_ON_COOLDOWN("§c宠物在 %timeleft% 秒内不会再食用此食物。"),

    PET_STATUS_ALIVE("§a可用"),
    PET_STATUS_REVOKED("§c不可用 §7(剩余 %timeleft%秒)"),
    PET_STATUS_DEAD("§c已死亡 §7(剩余 %timeleft%秒)"),

    PET_STATS("§6✦ 宠物信息 ✦" +
            "\n§7状态：%status%" +
            "\n§6等级 §7- §6%levelname%" +
            "\n " +
            "\n§f%health%§7/§f%maxhealth% §c❤" +
            "\n§7生命恢复：%regeneration% ❤/秒" +
            "\n§7伤害修正：§f%damagemodifier%%" +
            "\n§7抗性修正：§f%resistancemodifier%%" +
            "\n§7力量：§f%power%%" +
            "\n " +
            "\n§7经验：§a%experience%/%threshold% 经验值" +
            "\n%progressbar%"),

    PET_STATS_EVOLUTION_ALREADY_OWNED("§c已拥有该进化形态。"),
    PET_STATS_MAX_LEVEL("§7已达到最高等级。"),
    MAX_ACTIVE_PETS_REACHED("§c你已达到激活宠物的数量上限！"),
    PET_REPLACED_BY_NEW("§e%oldpet% 已被 %newpet% 替换！"),
    DEBUGGER_JOINING("§a调试器已启用，你正在监听调试信息。"),
    DEBUGGER_LEAVE("§a调试器已§7禁用§a，将不再监听调试信息。"),

    DIALOG_PETS_TITLE("§6§l宠物列表"),
    DIALOG_MOUNTS_TITLE("§6§l坐骑列表"),
    DIALOG_CATEGORIES_TITLE("§6§l宠物分类"),
    DIALOG_MOUNT_CATEGORIES_TITLE("§6§l坐骑分类"),
    DIALOG_PET_INTERACTION_TITLE("§6§l%pet%"),
    DIALOG_SKINS_TITLE("§6§l%pet% §8- §e皮肤"),
    DIALOG_RENAME_TITLE("§6§l宠物重命名"),
    DIALOG_RENAME_INPUT("§f新昵称"),
    DIALOG_RENAME_CONFIRM("§a✔ 保存"),
    DIALOG_RENAME_CLEAR("§c清除昵称"),
    DIALOG_DISMOUNT_BUTTON("§e下骑"),
    DIALOG_CARRY_BUTTON("§d▲ 顶在头上"),
    DIALOG_UNCARRY_BUTTON("§e⬇ 放回地面"),
    PET_CARRIED("§a已将 §6%pet% §a顶在头上！"),
    PET_UNCARRIED("§7已将 §6%pet% §7放回地面。"),
    CANT_CARRY_WHILE_MOUNTED("§c骑乘状态下无法将宠物顶在头上。"),
    DIALOG_REVOKE_BUTTON("§c✕ 收回"),
    DIALOG_SIGNAL_STICK_BUTTON("§b✦ 指令棒"),
    DIALOG_ACTIVE_PET_BUTTON("§a★ %pet%"),
    DIALOG_CLOSE_BUTTON("§7关闭"),
    DIALOG_BACK_BUTTON("§7← 返回"),
    DIALOG_CANCEL_BUTTON("§7取消"),
    DIALOG_PREV_PAGE("§f◀ 上一页"),
    DIALOG_NEXT_PAGE("§f下一页 ▶"),
    DIALOG_EMPTY_PETS("§7暂无可用宠物。"),
    DIALOG_EMPTY_MOUNTS("§7暂无可用坐骑。"),
    DIALOG_EMPTY_CATEGORIES("§7暂无可用分类。"),
    DIALOG_EMPTY_SKINS("§7暂无可用皮肤。"),
    DIALOG_STATS_FORMAT("§6%levelname% §8· §c%health%/%maxhealth% ❤"),
    DIALOG_STATS_XP_SUFFIX(" §8· §a%experience%/%threshold% 经验");

    private String message;

    Language(String message) {
        this.message = message;
    }

    public void reload() {
        if (LanguageConfig.getInstance().getMap().containsKey(name().toLowerCase())) {
            message = LanguageConfig.getInstance().getMap().get(name().toLowerCase());
        }
    }

    public String getMessage() {
        String m = message;

        m = Utils.applyPlaceholders(null, m);
        return m;
    }

    public String getMessagePAPI() {
        String m = message;

        m = Utils.applyPlaceholders(null, m);
        return m;
    }

    public Component getComponent() {
        return Utils.toComponent(getMessage());
    }

    public Component getComponentWithPrefix() {
        return Utils.toComponentWithPrefix(getMessage());
    }

    public void sendMessage(Player p) {
        if (message.isEmpty()) return;
        p.sendMessage(getComponentWithPrefix());
    }

    public void sendMessage(CommandSender sender) {
        if (message.isEmpty()) return;
        sender.sendMessage(getComponentWithPrefix());
    }

    public void sendMessageFormatted(CommandSender sender, FormatArg... args) {
        if (message.isEmpty()) return;

        sender.sendMessage(Utils.toComponentWithPrefix(getMessageFormatted(args)));
    }

    public String getMessageFormatted(FormatArg... args) {
        String toSend = getMessage();
        for (FormatArg arg : args) {
            toSend = arg.applyToString(toSend);
        }

        return toSend;
    }

    public Component getComponentFormatted(FormatArg... args) {
        return Utils.toComponent(getMessageFormatted(args));
    }

}
