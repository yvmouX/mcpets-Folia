package fr.nocsy.mcpets.data.editor;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.data.Category;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.ItemsListConfig;
import fr.nocsy.mcpets.data.livingpets.PetFoodType;
import fr.nocsy.mcpets.utils.PetAnnouncement;
import fr.nocsy.mcpets.utils.PetMath;
import fr.nocsy.mcpets.utils.Utils;
import io.lumine.mythic.api.mobs.MythicMob;
import io.lumine.mythic.api.skills.Skill;
import lombok.Getter;
import org.bukkit.Material;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public enum EditorExpectationType {

    // General expectations
    BOOLEAN("布尔值（true/false）"),
    INT("整数"),
    POSITIVE_INT("正整数"),
    INVENTORY_SIZE("背包容量（0-54）"),
    FLOAT("小数"),
    POSITIVE_FLOAT("正小数"),
    STRING("文本"),
    STRING_LIST("文本列表（逗号分隔）"),
    ITEM_SECTION_ID("物品配置键"),

    // Restricted expectations
    PET_CREATE("新宠物 ID"),
    PET_ID("宠物 ID"),
    ANNOUNCEMENT_TYPE("公告类型"),
    MYTHICMOB("MythicMob ID"),
    SKILL("MythicMobs 技能 ID"),
    MOUNT_TYPE("骑乘类型"),
    CATEGORY_ID("分类 ID"),
    CATEGORY_PET_LIST_ADD("宠物 ID"),
    CATEGORY_PET_LIST_REMOVE("宠物 ID"),
    PETFOOD_TYPE("宠物食物类型"),
    OPERATOR_TYPE("运算类型"),
    ITEM_ID_OR_MATERIAL("物品 ID 或材质名"),
    PETFOOD_ID("宠物食物 ID"),
    PETFOOD_PET_LIST_ADD("宠物 ID"),
    PETFOOD_PET_LIST_REMOVE("宠物 ID"),

    // Action expectations
    ITEM("物品"),
    PAGE_SELECTOR("翻页按钮"),

    PET("宠物"),
    PET_DELETE("删除宠物"),
    PET_LEVEL_EDIT("编辑等级"),
    PET_LEVEL_DELETE("删除等级"),
    PET_SKIN_DELETE("删除皮肤"),
    PET_SKIN_EDIT("编辑皮肤"),
    PET_LEVEL_CREATE("新建等级"),
    PET_SKIN_CREATE("新建皮肤"),

    CATEGORY_CREATE("新建分类"),
    CATEGORY_DELETE("删除分类"),
    CATEGORY_EDIT("编辑分类"),

    ITEM_CREATE("新建物品"),
    ITEM_EDIT("编辑物品"),
    ITEM_DELETE("删除物品"),

    PETFOOD_EDIT("编辑宠物食物"),
    PETFOOD_CREATE("新建宠物食物"),
    PETFOOD_DELETE("删除宠物食物");

    public static final int ERROR_PARSE = -808757986;

    @Getter
    private final String name;

    EditorExpectationType(String name) {
        this.name = name;
    }

    private static final Set<EditorExpectationType> STRING_TYPES = Set.of(
            STRING, OPERATOR_TYPE,
            PET_ID, PET_CREATE, MOUNT_TYPE, MYTHICMOB, SKILL,
            CATEGORY_ID, CATEGORY_PET_LIST_ADD, CATEGORY_PET_LIST_REMOVE,
            PETFOOD_ID, PETFOOD_TYPE, PETFOOD_PET_LIST_ADD, PETFOOD_PET_LIST_REMOVE,
            ITEM_SECTION_ID, ITEM_ID_OR_MATERIAL);

    public Object parse(Object any) {
        if (STRING_TYPES.contains(this))
            return any + "";
        else if ((this.equals(EditorExpectationType.FLOAT)) || this.equals(EditorExpectationType.POSITIVE_FLOAT)) {
            float value = parseFloat(any + "");
            if (value == (float)ERROR_PARSE)
                return null;
            if (value < 0 && this.equals(EditorExpectationType.POSITIVE_FLOAT))
                return null;
            return value;
        }
        else if (this.equals(EditorExpectationType.INT)
                || this.equals(EditorExpectationType.POSITIVE_INT)
                || this.equals(EditorExpectationType.INVENTORY_SIZE)) {
            int value = parseInt(any + "");
            if (value == ERROR_PARSE)
                return null;
            if (value < 0 && this.equals(EditorExpectationType.POSITIVE_INT))
                return null;
            if ((value < 0 || value > 54) && this.equals(EditorExpectationType.INVENTORY_SIZE))
                return null;
            return value;
        }
        else if (this.equals(EditorExpectationType.STRING_LIST)) {
            String value = any + "";
            return List.of(value.split(","));
        }
        else if (this.equals(EditorExpectationType.ANNOUNCEMENT_TYPE)) {
            PetAnnouncement announcement = Arrays.stream(PetAnnouncement.values())
                    .filter(petAnnouncement -> petAnnouncement.name().replace("_", " ").equalsIgnoreCase((any + "")))
                    .findFirst()
                    .orElse(null);
            if (announcement == null)
                return null;
            else
                return announcement.name().toUpperCase();
        }
        return null;
    }

    public boolean matches(Object any) {
        if (this.equals(EditorExpectationType.STRING)) {
            return true;
        }
        else if (this.equals(EditorExpectationType.INT)) {
            try {
                Integer.parseInt(any + "");
                return true;
            }
            catch (NumberFormatException ex) {
                return false;
            }
        }
        else if (this.equals(EditorExpectationType.FLOAT)) {
            try {
                Float.parseFloat(any + "");
                return true;
            }
            catch (NumberFormatException ex){
                return false;
            }
        }
        else if (this.equals(EditorExpectationType.STRING_LIST)){
            return true;
        }
        else if (this.equals(EditorExpectationType.PET_ID) ||
                this.equals(EditorExpectationType.PETFOOD_PET_LIST_ADD) ||
                this.equals(EditorExpectationType.PETFOOD_PET_LIST_REMOVE) ||
                this.equals(EditorExpectationType.CATEGORY_PET_LIST_ADD)||
                this.equals(EditorExpectationType.CATEGORY_PET_LIST_REMOVE)) {
            Pet pet = Pet.getFromId(any + "");
            return pet != null;
        }
        else if (this.equals(EditorExpectationType.PET_CREATE)){
            Pet pet = Pet.getFromId(any + "");
            // We don't want any pet to exist with that id
            return pet == null;
        }
        else if (this.equals(EditorExpectationType.SKILL)) {
            Optional<Skill> optional = MCPets.getMythicMobs().getSkillManager().getSkill(any + "");
            // Check if the skill exists
            return optional.isPresent();
        }
        else if (this.equals(EditorExpectationType.MYTHICMOB)) {
            Optional<MythicMob> optional = MCPets.getMythicMobs().getMobManager().getMythicMob(any + "");
            // Check if the mythicmob exists
            return optional.isPresent();
        }
        else if (this.equals(EditorExpectationType.MOUNT_TYPE)){
            return MCPets.getModeler().supportsMount(String.valueOf(any));
        }
        else if (this.equals(EditorExpectationType.CATEGORY_ID)) {
            Category cat = Category.getFromId(any + "");
            return cat != null;
        }
        else if (this.equals(EditorExpectationType.PETFOOD_TYPE)) {
            PetFoodType type = Arrays.stream(PetFoodType.values()).filter(petFoodType -> petFoodType.getType().equalsIgnoreCase(any + "")).findFirst().orElse(null);
            return type != null;
        }
        else if (this.equals(EditorExpectationType.OPERATOR_TYPE)) {
            return PetMath.get(any + "") != null;
        }
        else if (this.equals(EditorExpectationType.ITEM_ID_OR_MATERIAL)) {
            boolean value = ItemsListConfig.getInstance().getItems().containsKey(any + "");
            if (!value)
                value = Arrays.stream(Material.values()).anyMatch(mat -> mat.name().equalsIgnoreCase(any + ""));
            return value;
        }
        try {
            return this.parse(any) != null;
        }
        catch (Exception ex) {
            return false;
        }
    }

    public int parseInt(String entry) {
        if (Utils.isNumeric(entry)) {
            try {
                return Integer.parseInt(entry);
            }
            catch (NumberFormatException ex) {
                return ERROR_PARSE;
            }
        }
        return ERROR_PARSE;
    }

    public float parseFloat(String entry) {
        if (Utils.isNumeric(entry)) {
            try {
                return Float.parseFloat(entry);
            }
            catch (NumberFormatException ex) {
                return ERROR_PARSE;
            }
        }
        return ERROR_PARSE;
    }
}
