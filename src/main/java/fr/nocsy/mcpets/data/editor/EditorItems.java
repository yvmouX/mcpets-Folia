package fr.nocsy.mcpets.data.editor;

import fr.nocsy.mcpets.data.Category;
import fr.nocsy.mcpets.utils.PDCTag;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.PetSkin;
import fr.nocsy.mcpets.data.config.CategoryConfig;
import fr.nocsy.mcpets.data.config.ItemsListConfig;
import fr.nocsy.mcpets.data.config.PetConfig;
import fr.nocsy.mcpets.data.config.PetFoodConfig;
import fr.nocsy.mcpets.data.livingpets.PetFood;
import fr.nocsy.mcpets.data.livingpets.PetLevel;
import fr.nocsy.mcpets.utils.Utils;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public enum EditorItems {

    UNKNOWN(UNKNOWN(), null, null, null, null, false),
    FILLER(FILLER(), null, null, null, null, false),

    BACK_TO_GLOBAL_SELECTION(BACK_TO_ITEM("主菜单"), null, null, null, EditorState.GLOBAL_EDITOR, false),
    BACK_TO_PET_SELECTION(BACK_TO_ITEM("宠物选择菜单"), null, null, null, EditorState.PET_EDITOR, false),
    BACK_TO_PET_EDIT(BACK_TO_ITEM("宠物编辑"), null, null, null, EditorState.PET_EDITOR_EDIT, false),
    BACK_TO_PET_LEVELS_EDIT(BACK_TO_ITEM("宠物等级"), null, null, null, EditorState.PET_EDITOR_LEVELS, false),
    BACK_TO_PET_SKINS_EDIT(BACK_TO_ITEM("宠物皮肤"), null, null, null, EditorState.PET_EDITOR_SKINS, false),
    BACK_TO_CATEGORIES_EDIT(BACK_TO_ITEM("分类列表"), null, null, null, EditorState.CATEGORY_EDITOR, false),
    BACK_TO_ITEM_EDITOR(BACK_TO_ITEM("物品列表"), null, null, null, EditorState.ITEM_EDITOR, false),
    BACK_TO_PETFOOD_EDITOR(BACK_TO_ITEM("宠物食物"), null, null, null, EditorState.PETFOOD_EDITOR, false),

    // Default selection menu
    CONFIG_EDITOR(CONFIG_EDITOR(), null, null, null, EditorState.CONFIG_EDITOR, false),
    PET_EDITOR(PET_EDITOR(), null, null, null, EditorState.PET_EDITOR, false),
    CATEGORY_EDITOR(CATEGORY_EDITOR(), null, null, null, EditorState.CATEGORY_EDITOR, false),
    ITEM_EDITOR(ITEM_EDITOR(), null, null, null, EditorState.ITEM_EDITOR, false),
    PETFOOD_EDITOR(PETFOOD_EDITOR(), null, null, null, EditorState.PETFOOD_EDITOR, false),

    // Config editor
    CONFIG_EDITOR_PREFIX(CONFIG_EDITOR_PREFIX(), "Prefix", "config", EditorExpectationType.STRING, null, true),
    CONFIG_EDITOR_DEFAULT_NAME(CONFIG_EDITOR_DEFAULT_NAME(), "DefaultName", "config", EditorExpectationType.STRING, null, true),
    CONFIG_EDITOR_USE_DEFAULT_MYTHICMOBS_NAMES(CONFIG_EDITOR_USE_DEFAULT_MYTHICMOBS_NAMES(), "UseDefaultMythicMobsNames", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_OVERRIDE_DEFAULT_NAME(CONFIG_EDITOR_OVERRIDE_DEFAULT_NAME(), "OverrideDefaultName", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_RIGHT_CLICK_TO_OPEN_MENU(CONFIG_EDITOR_RIGHT_CLICK_TO_OPEN_MENU(), "RightClickToOpenMenu", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_LEFT_CLICK_TO_OPEN_MENU(CONFIG_EDITOR_LEFT_CLICK_TO_OPEN_MENU(), "LeftClickToOpenMenu", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_SNEAKMODE(CONFIG_EDITOR_SNEAKMODE(), "SneakMode", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_NAMEABLE(CONFIG_EDITOR_NAMEABLE(), "Nameable", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_MOUNTABLE(CONFIG_EDITOR_MOUNTABLE(), "Mountable", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_DISTANCE_TELEPORT(CONFIG_EDITOR_DISTANCE_TELEPORT(), "DistanceTeleport", "config", EditorExpectationType.FLOAT, null, true),
    CONFIG_EDITOR_MAX_NAME_LENGTH(CONFIG_EDITOR_MAX_NAME_LENGTH(), "MaxNameLenght", "config", EditorExpectationType.INT, null, true),
    CONFIG_EDITOR_INVENTORY_SIZE(CONFIG_EDITOR_INVENTORY_SIZE(), "InventorySize", "config", EditorExpectationType.INT, null, true),
    CONFIG_EDITOR_ENABLE_CLICK_BACK_TO_MENU(CONFIG_EDITOR_ENABLE_CLICK_BACK_TO_MENU(), "EnableClickBackToMenu", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_ACTIVATE_BACK_MENU_ICON(CONFIG_EDITOR_ACTIVATE_BACK_MENU_ICON(), "ActivateBackMenuIcon", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_DISMOUNT_ON_DAMAGED(CONFIG_EDITOR_DISMOUNT_ON_DAMAGED(), "DismountOnDamaged", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_DISABLE_INVENTORY_WHILE_SIGNAL_STICK(CONFIG_EDITOR_DISABLE_INVENTORY_WHILE_SIGNAL_STICK(), "DisableInventoryWhileHoldingSignalStick", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_PERCENT_HEALTH_ON_RESPAWN(CONFIG_EDITOR_PERCENT_HEALTH_ON_RESPAWN(), "PercentHealthOnRespawn", "config", EditorExpectationType.FLOAT, null, true),
    CONFIG_EDITOR_AUTO_SAVE_DELAY(CONFIG_EDITOR_AUTO_SAVE_DELAY(), "AutoSaveDelay", "config", EditorExpectationType.INT, null, true),
    CONFIG_EDITOR_DEFAULT_RESPAWN_COOLDOWN(CONFIG_EDITOR_DEFAULT_RESPAWN_COOLDOWN(), "DefaultRespawnCooldown", "config", EditorExpectationType.INT, null, true),
    CONFIG_EDITOR_GLOBAL_RESPAWN_COOLDOWN(CONFIG_EDITOR_GLOBAL_RESPAWN_COOLDOWN(), "GlobalRespawnCooldown", "config", EditorExpectationType.BOOLEAN, null, true),
    CONFIG_EDITOR_GLOBAL_AUTORESPAWN(CONFIG_EDITOR_GLOBAL_AUTORESPAWN(), "AutoRespawn", "config", EditorExpectationType.BOOLEAN, null, true),

    // Pet editor
    PET_EDITOR_EDIT_PET(UNKNOWN(), null, null, EditorExpectationType.PET, null, false),
    PET_EDITOR_CREATE_NEW(CREATE_NEW_ITEM("宠物", Material.MAGMA_CUBE_SPAWN_EGG), null, null, EditorExpectationType.PET_CREATE, null, false),
    PAGE_SELECTOR(PAGE_SELECTOR(), null, null, EditorExpectationType.PAGE_SELECTOR, null, false),

    PET_EDITOR_DELETE(DELETE("宠物"), null, null, EditorExpectationType.PET_DELETE, null, false),
    PET_EDITOR_LEVELS(PET_EDITOR_LEVELS(), null, null, null, EditorState.PET_EDITOR_LEVELS, false),
    PET_EDITOR_SKINS(PET_EDITOR_SKINS(), null, null, null, EditorState.PET_EDITOR_SKINS, false),

    PET_EDITOR_ICON(PET_EDITOR_ICON(), "Icon.Raw", null, EditorExpectationType.ITEM, null, false),
    PET_EDITOR_MYTHICMOB(PET_EDITOR_MYTHICMOB(), "MythicMob", null, EditorExpectationType.MYTHICMOB, null, false),
    PET_EDITOR_PERMISSION(PET_EDITOR_PERMISSION(), "Permission", null, EditorExpectationType.STRING, null, true),
    PET_EDITOR_MOUNTABLE(PET_EDITOR_MOUNTABLE(), "Mountable", null, EditorExpectationType.BOOLEAN, null, true),
    PET_EDITOR_MOUNT_TYPE(PET_EDITOR_MOUNT_TYPE(), "MountType", null, EditorExpectationType.MOUNT_TYPE, null, true),
    PET_EDITOR_DESPAWN_ON_DISMOUNT(PET_EDITOR_DESPAWN_ON_DISMOUNT(), "DespawnOnDismount", null, EditorExpectationType.BOOLEAN, null, true),
    PET_EDITOR_AUTORIDE(PET_EDITOR_AUTORIDE(), "AutoRide", null, EditorExpectationType.BOOLEAN, null, true),
    PET_EDITOR_MOUNT_PERMISSION(PET_EDITOR_MOUNT_PERMISSION(), "MountPermission", null, EditorExpectationType.STRING, null, true),
    PET_EDITOR_DESPAWN_SKILL(PET_EDITOR_DESPAWN_SKILL(), "DespawnSkill", null, EditorExpectationType.SKILL, null, true),
    PET_EDITOR_DISTANCE(PET_EDITOR_DISTANCE(), "Distance", null, EditorExpectationType.FLOAT, null, true),
    PET_EDITOR_SPAWN_RANGE(PET_EDITOR_SPAWN_RANGE(), "SpawnRange", null, EditorExpectationType.FLOAT, null, true),
    PET_EDITOR_COMING_BACK_RANGE(PET_EDITOR_COMING_BACK_RANGE(), "ComingBackRange", null, EditorExpectationType.FLOAT, null, true),
    PET_EDITOR_INVENTORY_SIZE(PET_EDITOR_INVENTORY_SIZE(), "InventorySize", null, EditorExpectationType.INT, null, true),
    PET_EDITOR_TAMING_PROGRESS_SKILL(PET_EDITOR_TAMING_PROGRESS_SKILL(), "Taming.TamingProgressSkill", null, EditorExpectationType.STRING, null, true),
    PET_EDITOR_TAMING_FINISHED_SKILL(PET_EDITOR_TAMING_FINISHED_SKILL(), "Taming.TamingFinishedSkill", null, EditorExpectationType.STRING, null, true),
    PET_EDITOR_SIGNALS(PET_EDITOR_SIGNALS(), "Signals.Values", null, EditorExpectationType.STRING_LIST, null, true),
    PET_EDITOR_SIGNAL_STICK(PET_EDITOR_SIGNAL_STICK(), "Signals.Item.Raw", null, EditorExpectationType.ITEM, null, true),
    PET_EDITOR_GET_SIGNAL_STICK_FROM_MENU(PET_EDITOR_GET_SIGNAL_STICK_FROM_MENU(), "Signals.Item.GetFromMenu", null, EditorExpectationType.BOOLEAN, null, true),
    // Pet editor - Levels
    PET_EDITOR_EDIT_LEVEL(UNKNOWN(), null, null, EditorExpectationType.PET_LEVEL_EDIT, null, false),
    PET_EDITOR_EDIT_LEVEL_DELETE(DELETE("等级"), null, null, EditorExpectationType.PET_LEVEL_DELETE, null, false),
    PET_EDITOR_LEVEL_CREATE_NEW(CREATE_NEW_ITEM("等级", Material.EXPERIENCE_BOTTLE), null, null, EditorExpectationType.PET_LEVEL_CREATE, null, false),
    PET_EDITOR_EDIT_LEVEL_NAME(PET_EDITOR_LEVEL_NAME(), "Levels.%path%.Name", null, EditorExpectationType.STRING, null, false),
    PET_EDITOR_EDIT_LEVEL_EXP_THRESHOLD(PET_EDITOR_LEVEL_EXP_THRESHOLD(), "Levels.%path%.ExperienceThreshold", null, EditorExpectationType.POSITIVE_INT, null, false),
    PET_EDITOR_EDIT_LEVEL_MAX_HEALTH(PET_EDITOR_LEVEL_MAX_HEALTH(), "Levels.%path%.MaxHealth", null, EditorExpectationType.POSITIVE_INT, null, false),
    PET_EDITOR_EDIT_LEVEL_REGENERATION(PET_EDITOR_LEVEL_REGENERATION(), "Levels.%path%.Regeneration", null, EditorExpectationType.POSITIVE_FLOAT, null, false),
    PET_EDITOR_EDIT_LEVEL_RESISTANCE_MODIFIER(PET_EDITOR_LEVEL_RESISTANCE_MODIFIER(), "Levels.%path%.ResistanceModifier", null, EditorExpectationType.FLOAT, null, false),
    PET_EDITOR_EDIT_LEVEL_DAMAGE_MODIFIER(PET_EDITOR_LEVEL_DAMAGE_MODIFIER(), "Levels.%path%.DamageModifier", null, EditorExpectationType.FLOAT, null, false),
    PET_EDITOR_EDIT_LEVEL_POWER(PET_EDITOR_LEVEL_POWER(), "Levels.%path%.Power", null, EditorExpectationType.FLOAT, null, false),
    PET_EDITOR_EDIT_LEVEL_COOLDOWN_RESPAWN(PET_EDITOR_LEVEL_COOLDOWN_RESPAWN(), "Levels.%path%.Cooldowns.Respawn", null, EditorExpectationType.POSITIVE_INT, null, true),
    PET_EDITOR_EDIT_LEVEL_COOLDOWN_REVOKE(PET_EDITOR_LEVEL_COOLDOWN_REVOKE(), "Levels.%path%.Cooldowns.Revoke", null, EditorExpectationType.POSITIVE_INT, null, true),
    PET_EDITOR_EDIT_LEVEL_INVENTORY_EXTENSION(PET_EDITOR_LEVEL_INVENTORY_EXTENSION(), "Levels.%path%.InventoryExtension", null, EditorExpectationType.INVENTORY_SIZE, null, true),
    PET_EDITOR_EDIT_LEVEL_ANNOUNCEMENT_TEXT(PET_EDITOR_LEVEL_ANNOUNCEMENT_TEXT(), "Levels.%path%.Announcement.Text", null, EditorExpectationType.STRING, null, true),
    PET_EDITOR_EDIT_LEVEL_ANNOUNCEMENT_TYPE(PET_EDITOR_LEVEL_ANNOUNCEMENT_TYPE(), "Levels.%path%.Announcement.Type", null, EditorExpectationType.ANNOUNCEMENT_TYPE, null, true),
    PET_EDITOR_EDIT_LEVEL_ANNOUNCEMENT_SKILL(PET_EDITOR_LEVEL_ANNOUNCEMENT_SKILL(), "Levels.%path%.Announcement.Skill", null, EditorExpectationType.STRING, null, true),
    PET_EDITOR_EDIT_LEVEL_EVOLUTION_PET_ID(PET_EDITOR_LEVEL_EVOLUTION_PET_ID(), "Levels.%path%.Evolution.PetId", null, EditorExpectationType.PET_ID, null, true),
    PET_EDITOR_EDIT_LEVEL_EVOLUTION_DELAY(PET_EDITOR_LEVEL_EVOLUTION_DELAY(), "Levels.%path%.Evolution.DelayBeforeEvolution", null, EditorExpectationType.POSITIVE_INT, null, true),
    PET_EDITOR_EDIT_LEVEL_EVOLUTION_REMOVE_ACCESS(PET_EDITOR_LEVEL_EVOLUTION_REMOVE_ACCESS(), "Levels.%path%.Evolution.RemoveAccess", null, EditorExpectationType.BOOLEAN, null, true),
    // Pet editor - Skins
    PET_EDITOR_EDIT_SKIN(UNKNOWN(), null, null, EditorExpectationType.PET_SKIN_EDIT, null, false),
    PET_EDITOR_EDIT_SKIN_DELETE(DELETE("皮肤"), null, null, EditorExpectationType.PET_SKIN_DELETE, null, false),
    PET_EDITOR_SKIN_CREATE_NEW(CREATE_NEW_ITEM("皮肤", Material.LEATHER), null, null, EditorExpectationType.PET_SKIN_CREATE, null, false),
    PET_EDITOR_EDIT_SKIN_ICON(UNKNOWN(), "%path%.Icon.Raw", null, EditorExpectationType.ITEM, null, false),
    PET_EDITOR_EDIT_SKIN_MYTHICMOB(PET_EDITOR_SKIN_MYTHICMOB(), "%path%.MythicMob", null, EditorExpectationType.MYTHICMOB, null, false),
    PET_EDITOR_EDIT_SKIN_PERMISSION(PET_EDITOR_SKIN_PERMISSION(), "%path%.Permission", null, EditorExpectationType.STRING, null, true),

    // Category editor
    CATEGORY_EDITOR_EDIT_CATEGORY(UNKNOWN(), null, null, EditorExpectationType.CATEGORY_EDIT, null, false),

    CATEGORY_EDITOR_CATEGORY_CREATE(CREATE_NEW_ITEM("分类", Material.KNOWLEDGE_BOOK), null, null, EditorExpectationType.CATEGORY_CREATE, null, false),
    CATEGORY_EDITOR_CATEGORY_DELETE(DELETE("分类"), null, null, EditorExpectationType.CATEGORY_DELETE, null, false),

    CATEGORY_EDITOR_CATEGORY_EDIT_ID(CATEGORY_EDITOR_CATEGORY_EDIT_ID(), "Id", null, EditorExpectationType.STRING, null, false),
    CATEGORY_EDITOR_CATEGORY_EDIT_ICON(UNKNOWN(), "Icon", null, EditorExpectationType.ITEM, null, false),
    CATEGORY_EDITOR_CATEGORY_EDIT_ICON_NAME(CATEGORY_EDITOR_CATEGORY_EDIT_ICON_NAME(), "IconName", null, EditorExpectationType.STRING, null, false),
    CATEGORY_EDITOR_CATEGORY_EDIT_TITLE_NAME(CATEGORY_EDITOR_CATEGORY_EDIT_TITLE_NAME(), "DisplayName", null, EditorExpectationType.STRING, null, false),
    CATEGORY_EDITOR_CATEGORY_EDIT_DEFAULT_CATEGORY(CATEGORY_EDITOR_CATEGORY_EDIT_DEFAULT_CATEGORY(), "DefaultCategory", null, EditorExpectationType.BOOLEAN, null, true),
    CATEGORY_EDITOR_CATEGORY_EDIT_EXCLUDED_CATEGORIES(CATEGORY_EDITOR_CATEGORY_EDIT_EXCLUDED_CATEGORIES(), "ExcludedCategories", null, EditorExpectationType.STRING_LIST, null, true),
    CATEGORY_EDITOR_CATEGORY_EDIT_PET_ADD(CATEGORY_EDITOR_CATEGORY_EDIT_PET_ADD(), "Pets", null, EditorExpectationType.CATEGORY_PET_LIST_ADD, null, false),
    CATEGORY_EDITOR_CATEGORY_EDIT_PET_REMOVE(CATEGORY_EDITOR_CATEGORY_EDIT_PET_REMOVE(), "Pets", null, EditorExpectationType.CATEGORY_PET_LIST_REMOVE, null, false),

    // Items editor
    ITEMS_EDIT(UNKNOWN(), "%path%", ItemsListConfig.getInstance().getFullPath(), EditorExpectationType.ITEM_EDIT, null, false),
    ITEMS_DELETE(DELETE("物品"), null, null, EditorExpectationType.ITEM_DELETE, null, false),
    ITEMS_CREATE(CREATE_NEW_ITEM("物品", Material.EMERALD), "%path%", ItemsListConfig.getInstance().getFullPath(), EditorExpectationType.ITEM_CREATE, null, false),
    ITEMS_EDIT_ID(ITEMS_EDIT_ID(), "%path%", ItemsListConfig.getInstance().getFullPath(), EditorExpectationType.ITEM_SECTION_ID, null, false),
    ITEMS_EDIT_ITEM(UNKNOWN(), "%path%", ItemsListConfig.getInstance().getFullPath(), EditorExpectationType.ITEM, null, false),

    // Pet food
    PETFOOD_EDITOR_EDIT(UNKNOWN(), null, "petfoods", EditorExpectationType.PETFOOD_EDIT, null, false),
    PETFOOD_EDITOR_EDIT_CREATE(CREATE_NEW_ITEM("宠物食物", Material.COOKED_CHICKEN), null, "petfoods", EditorExpectationType.PETFOOD_CREATE, null, false),

    PETFOOD_EDITOR_EDIT_DELETE(DELETE("宠物食物"), null, "petfoods", EditorExpectationType.PETFOOD_DELETE, null, false),
    PETFOOD_EDITOR_EDIT_ID(PETFOOD_EDITOR_EDIT_ID(), "%path%", "petfoods", EditorExpectationType.PETFOOD_ID, null, false),
    PETFOOD_EDITOR_EDIT_ITEM_ID(UNKNOWN(), "%path%.ItemId", "petfoods", EditorExpectationType.ITEM_ID_OR_MATERIAL, null, false),
    PETFOOD_EDITOR_EDIT_TYPE(PETFOOD_EDITOR_EDIT_TYPE(), "%path%.Type", "petfoods", EditorExpectationType.PETFOOD_TYPE, null, false),
    PETFOOD_EDITOR_EDIT_POWER(PETFOOD_EDITOR_EDIT_POWER(), "%path%.Power", "petfoods", EditorExpectationType.FLOAT, null, false),
    PETFOOD_EDITOR_EDIT_DURATION(PETFOOD_EDITOR_EDIT_DURATION(), "%path%.Duration", "petfoods", EditorExpectationType.INT, null, false),
    PETFOOD_EDITOR_EDIT_OPERATOR(PETFOOD_EDITOR_EDIT_OPERATOR(), "%path%.Operator", "petfoods", EditorExpectationType.OPERATOR_TYPE, null, true),
    PETFOOD_EDITOR_EDIT_SIGNAL(PETFOOD_EDITOR_EDIT_SIGNAL(), "%path%.Signal", "petfoods", EditorExpectationType.STRING, null, true),
    PETFOOD_EDITOR_EDIT_PETS_ADD(PETFOOD_EDITOR_EDIT_PETS_ADD(), "%path%.Pets", "petfoods", EditorExpectationType.PETFOOD_PET_LIST_ADD, null, false),
    PETFOOD_EDITOR_EDIT_PETS_REMOVE(PETFOOD_EDITOR_EDIT_PETS_REMOVE(), "%path%.Pets", "petfoods", EditorExpectationType.PETFOOD_PET_LIST_REMOVE, null, false),

    PETFOOD_EDITOR_EDIT_EVOLUTION(PETFOOD_EDITOR_EDIT_EVOLUTION(), "%path%.Evolution", "petfoods", EditorExpectationType.PET_ID, null, true),
    PETFOOD_EDITOR_EDIT_EXP_THRESHOLD(PETFOOD_EDITOR_EDIT_EXP_THRESHOLD(), "%path%.ExperienceThreshold", "petfoods", EditorExpectationType.POSITIVE_INT, null, true),
    PETFOOD_EDITOR_EDIT_DELAY(PETFOOD_EDITOR_EDIT_DELAY(), "%path%.DelayBeforeEvolution", "petfoods", EditorExpectationType.POSITIVE_INT, null, true),

    PETFOOD_EDITOR_EDIT_PERMISSION(PETFOOD_EDITOR_EDIT_PERMISSION(), "%path%.Permission", "petfoods", EditorExpectationType.STRING, null, true),
    PETFOOD_EDITOR_EDIT_UNLOCKED_PET(PETFOOD_EDITOR_EDIT_UNLOCKED_PET(), "%path%.UnlockPet", "petfoods", EditorExpectationType.PET_ID, null, true);

    private final static String editorTag = "MCPets:Editor:";
    @Getter
    private static ArrayList<String> cachedDeleted = new ArrayList<>();

    public static String RESET_VALUE_TAG = "ResetValue°897698575";

    @Getter
    private String id;
    @Setter
    private ItemStack item;
    @Getter
    private String filePath;
    @Getter
    private String inputFilePath;
    @Getter
    private String variablePath;
    private String variablePathPlaceholder;
    @Getter
    private Object value;
    @Getter
    private EditorExpectationType type;
    @Getter
    private EditorState nextState;
    @Getter
    private boolean resetable;

    EditorItems(final ItemStack item, final String variablePath, final String filePath, final EditorExpectationType type, final EditorState nextState, final boolean resetable) {
        this.id = this.name().toUpperCase();
        this.item = item;
        this.inputFilePath = filePath;
        this.filePath = "./plugins/MCPets/" + filePath + ".yml";
        this.variablePath = variablePath;
        this.variablePathPlaceholder = "";
        this.type = type;
        this.nextState = nextState;
        this.resetable = resetable;

        refreshData();
    }

    public void refreshData() {
        if (filePath != null && variablePath != null) {
            final File file = new File(this.filePath);
            final FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            this.value = config.get(variablePath.replace("%path%", variablePathPlaceholder));
        }
    }

    public boolean is(final EditorItems other) {
        return other.getId().equals(this.getId());
    }

    public EditorItems setFilePath(final String path) {
        this.filePath = path;
        refreshData();
        return this;
    }

    public EditorItems replaceVariablePath(final String pathPlaceholder) {
        this.variablePathPlaceholder = pathPlaceholder;
        refreshData();
        return this;
    }

    public boolean save(final Player creator) {
        if (this.value == null)
            return false;

        if (this.getType().equals(EditorExpectationType.PET_CREATE)) {
            final String illegalCharacters = "#%<>&*{}?/\\$§+!`|'\"=:@.";
            for (final char character : illegalCharacters.toCharArray()) {
                this.value = this.value.toString().replace(""+character, "");
            }
            this.value = this.value.toString().replace(" ", "_");
            // Create the pet config and add it to the pet objects for editing
            final PetConfig petConfig = new PetConfig("Pets/", this.value.toString() + ".yml");
            Pet.getObjectPets().add(petConfig.getPet());
            return true;
        }
        else if (this.getType().equals(EditorExpectationType.CATEGORY_PET_LIST_ADD) ||
                this.getType().equals(EditorExpectationType.CATEGORY_PET_LIST_REMOVE)) {
            final Pet pet = Pet.getFromId(this.value + "");
            if (pet == null)
                return false;

            final EditorEditing editing = EditorEditing.get(creator);
            final CategoryConfig config = CategoryConfig.getMapping().get(editing.getMappedId());
            if (this.getType().equals(EditorExpectationType.CATEGORY_PET_LIST_ADD)) {
                config.addPet(pet);
            }
            else {
                config.removePet(pet);
            }
            return true;
        }
        else if (this.getType().equals(EditorExpectationType.PETFOOD_PET_LIST_ADD) ||
                this.getType().equals(EditorExpectationType.PETFOOD_PET_LIST_REMOVE)) {
            final Pet pet = Pet.getFromId(this.value + "");
            if (pet == null)
                return false;

            final EditorEditing editing = EditorEditing.get(creator);
            final String key = editing.getMappedId();
            final PetFoodConfig config = PetFoodConfig.getInstance();
            if (this.getType().equals(EditorExpectationType.PETFOOD_PET_LIST_ADD)) {
                config.addPet(key, pet.getId());
            }
            else {
                config.removePet(key, pet.getId());
            }
            return true;
        }

        final File file = new File(filePath);
        final FileConfiguration config = YamlConfiguration.loadConfiguration(file);


        if (this.getType().equals(EditorExpectationType.ITEM_SECTION_ID)) {
            final EditorEditing editing = EditorEditing.get(creator);
            final String itemId = editing.getMappedId();

            final ItemStack item = config.getItemStack(itemId);

            config.set(itemId, null);
            config.set(this.value.toString(), item);

            try {
                config.save(file);

                editing.setMappedId(this.value.toString());
                ItemsListConfig.reloadInstance();
                return true;
            }
            catch (final IOException ex) {
                return false;
            }
        }
        else if (this.getType().equals(EditorExpectationType.PETFOOD_ID)) {
            final EditorEditing editing = EditorEditing.get(creator);
            final PetFood petFood = PetFood.getFromId(editing.getMappedId());

            PetFoodConfig.getInstance().changePetFoodKey(petFood, this.value.toString());
            editing.setMappedId(this.value.toString());
            return true;
        }
        else {
            if (this.value.equals(RESET_VALUE_TAG) && resetable)
                this.value = null;
            config.set(variablePath.replace("%path%", variablePathPlaceholder), this.value);
        }

        try {
            config.save(file);
        }
        catch (final IOException ignored) {
            return false;
        }
        return true;
    }


    public String getDisplayLabel() {
        if (this.item != null && this.item.hasItemMeta() && this.item.getItemMeta().hasDisplayName()) {
            final String plain = Utils.stripColors(this.item.getItemMeta().getDisplayName());
            if (!plain.isBlank()) return plain;
        }
        return this.id.replace("_", " ").toLowerCase();
    }

    public void toggleBooleanValue() {
        if (this.type == null)
            return;
        if (value == null && this.type.equals(EditorExpectationType.BOOLEAN)) {
            value = true;
        }
        else if (value != null && this.type.equals(EditorExpectationType.BOOLEAN)) {
            value = !(Boolean) value;
        }
    }

    public ItemStack getItem() {
        final ItemStack it = item.clone();
        final ItemMeta meta = it.getItemMeta();
        if (it.getType().equals(Material.FILLED_MAP))
            it.setType(Material.MAP);
        PDCTag.set(meta, editorTag + getId());

        // Basically, we are replacing the placeholder for the value within the lores
        final List<String> lores = meta.getLore();
        final ArrayList<String> newLores = new ArrayList<>();
        if (lores != null) {
            for (final String lore : lores) {
                if (lore.contains("%value%") && value != null && value instanceof List) {
                    newLores.add(lore.replace("%value%", ""));
                    final List<String> valueAsList = (List<String>) value;
                    if (!valueAsList.isEmpty()) {
                        for (final String entry : valueAsList) {
                            newLores.add("§7 - §e" + entry);
                        }
                    }
                    else {
                        newLores.add("§c空");
                    }

                }
                else {
                    String valueStr = value == null ? "§6默认（未设置）" : value.toString();

                    if (value == null && this.type == EditorExpectationType.BOOLEAN)
                        valueStr = "false";

                    // Just some cute formatting for lores
                    if (valueStr.equalsIgnoreCase("true"))
                        valueStr = "§a开启";
                    else if (valueStr.equalsIgnoreCase("false"))
                        valueStr = "§c关闭";

                    if (Utils.isNumeric(valueStr))
                        valueStr = "§b" + valueStr;

                    newLores.add(lore.replace("%value%", valueStr));
                }
            }
        }

        if (resetable) {
            newLores.add(" ");
            newLores.add("§cShift + 左键§7 可§c重置§7该配置项。");
        }

        meta.setLore(newLores);

        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.addItemFlags(ItemFlag.HIDE_PLACED_ON);
        meta.addItemFlags(ItemFlag.HIDE_DYE);
        meta.addItemFlags(ItemFlag.HIDE_DESTROYS);
        it.setItemMeta(meta);
        return it;
    }

    public static EditorItems getFromItemstack(final ItemStack it) {
        if (it == null || !it.hasItemMeta())
            return null;

        final String localName = PDCTag.get(it.getItemMeta());
        // Item does not have the editor tag, so it's not an editor item
        if (localName == null || !localName.contains(editorTag))
            return null;

        final String id = localName.replace(editorTag, "");

        return Arrays.stream(EditorItems.values()).filter(editorItems -> editorItems.getId().equals(id)).findFirst().orElse(null);
    }

    public EditorItems setValue(final Object any) {
        this.value = any;
        return this;
    }

    /**
     * Items builder methods
     */
    private static ItemStack UNKNOWN() {
        final ItemStack it = new ItemStack(Material.BARRIER);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§c未知物品");
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack FILLER() {
        final ItemStack it = new ItemStack(Material.LIGHT_BLUE_STAINED_GLASS_PANE);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§0");
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack BACK_TO_ITEM(final String where) {
        final ItemStack it = new ItemStack(Material.PAPER);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§c返回" + where);

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击返回" + where + "。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    /**
     * MENU SELECTOR ICONS
     */
    private static ItemStack CONFIG_EDITOR() {
        final ItemStack it = new ItemStack(Material.MOJANG_BANNER_PATTERN);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6全局配置");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击编辑插件全局配置。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR() {
        final ItemStack it = new ItemStack(Material.MAGMA_CUBE_SPAWN_EGG);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6宠物管理");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击编辑或新建宠物。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CATEGORY_EDITOR() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6分类管理");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击编辑或新建分类。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack ITEM_EDITOR() {
        final ItemStack it = new ItemStack(Material.EMERALD);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6物品管理");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击编辑或添加自定义物品。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR() {
        final ItemStack it = new ItemStack(Material.COOKED_CHICKEN);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6宠物食物管理");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击编辑或添加宠物食物。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    /**
     * CONFIG EDIT ICONS
     */
    private static ItemStack CONFIG_EDITOR_PREFIX() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6消息前缀");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击修改插件消息前缀。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_DEFAULT_NAME() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6宠物默认名称");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置未自定义昵称时的宠物默认名称。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_USE_DEFAULT_MYTHICMOBS_NAMES() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6使用 MythicMobs 默认名称");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7是否使用 MythicMobs 怪物名称作为默认名称。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_OVERRIDE_DEFAULT_NAME() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6覆盖默认名称");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7清除宠物昵称时是否覆盖默认名称。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_RIGHT_CLICK_TO_OPEN_MENU() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6右键打开交互菜单");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7右键宠物时是否打开交互菜单。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_LEFT_CLICK_TO_OPEN_MENU() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6左键打开交互菜单");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7左键宠物时是否打开交互菜单。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_SNEAKMODE() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6潜行打开菜单");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7与宠物交互时是否需要潜行才能打开菜单。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_NAMEABLE() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6允许重命名");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7是否允许玩家为宠物自定义昵称。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_MOUNTABLE() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6允许骑乘");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7全局开启或关闭宠物骑乘功能");
        lores.add("§7（需宠物自身也配置为可骑乘）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_DISTANCE_TELEPORT() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6传送跟随距离");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7宠物与主人超过该距离后自动传送回身边。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_MAX_NAME_LENGTH() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6昵称最大长度");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物自定义昵称允许的最大字数。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_INVENTORY_SIZE() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6召唤菜单格子数");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置箱子菜单大小，填 -1 表示自适应大小。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_ENABLE_CLICK_BACK_TO_MENU() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6点击界面外返回分类");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7在分类箱子菜单中点击界面外部时");
        lores.add("§7是否返回上一级分类选择界面。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_ACTIVATE_BACK_MENU_ICON() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6显示返回菜单按钮");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7交互菜单中是否显示「返回菜单」按钮。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_DISMOUNT_ON_DAMAGED() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6受伤自动下骑");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7玩家受到伤害时是否自动从宠物上下来。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_PERCENT_HEALTH_ON_RESPAWN() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6复活恢复血量比例");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7成长宠物死亡复活后恢复的最大生命百分比。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_AUTO_SAVE_DELAY() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6数据库自动保存间隔");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置定期自动保存数据的间隔（秒）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_DEFAULT_RESPAWN_COOLDOWN() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6默认复活冷却");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7成长宠物死亡后的默认复活冷却时间（秒）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_GLOBAL_RESPAWN_COOLDOWN() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6全局复活冷却");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7处于复活冷却期间是否禁止召唤任何宠物。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_GLOBAL_AUTORESPAWN() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6死亡后自动复活召唤");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7宠物死亡冷却结束后是否自动在玩家身边重新召唤。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CONFIG_EDITOR_DISABLE_INVENTORY_WHILE_SIGNAL_STICK() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6手持指令棒时禁用交互菜单");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7手持指令棒点击宠物时是否阻止打开交互菜单。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    /**
     * PET EDITOR icons
     */
    public EditorItems setupPetIcon(final String petId) {
        final Pet pet = PetConfig.loadConfigPet(petId);

        ItemStack it = pet.getIcon().clone();
        if (value != null && value instanceof ItemStack) {
            it = ((ItemStack) value).clone();
        }
        final ItemMeta meta = it.getItemMeta();

        List<String> og_lores = it.getItemMeta().getLore();
        if (og_lores == null)
            og_lores = new ArrayList<>();

        final ArrayList<String> lores = (ArrayList<String>) og_lores;
        lores.add(" ");
        lores.add("§e点击编辑此宠物。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        return this;
    }

    public EditorItems setupPetIconEdit(final String petId) {
        final Pet pet = PetConfig.loadConfigPet(petId);
        ItemStack it = pet.getIcon().clone();
        if (value != null && value instanceof ItemStack) {
            it = (ItemStack) ((ItemStack) value).clone();
        }
        final ItemMeta meta = it.getItemMeta();

        List<String> og_lores = it.getItemMeta().getLore();
        if (og_lores == null)
            og_lores = new ArrayList<>();

        if (og_lores.contains("§e拖拽物品点击此图标"))
            return this;

        final ArrayList<String> lores = (ArrayList<String>) og_lores;
        lores.add(" ");
        lores.add("§e拖拽物品点击此图标");
        lores.add("§e即可替换宠物图标。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        return this;
    }

    public EditorItems setupSignalStickItem(final String petId) {
        final Pet pet = PetConfig.loadConfigPet(petId);
        ItemStack it = pet.getSignalStick().clone();
        if (value != null && value instanceof ItemStack) {
            it = (ItemStack) ((ItemStack) value).clone();
        }
        final ItemMeta meta = it.getItemMeta();
        if (meta.getDisplayName().equals("§c未定义") || meta.getDisplayName().equals("§cUndefined"))
            meta.setDisplayName("§6指令棒");

        List<String> og_lores = it.getItemMeta().getLore();
        if (og_lores == null)
            og_lores = new ArrayList<>();

        final ArrayList<String> lores = (ArrayList<String>) og_lores;
        lores.add(" ");
        lores.add("§e拖拽物品点击此图标");
        lores.add("§e即可替换指令棒物品。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        return this;
    }

    private static ItemStack PAGE_SELECTOR() {
        final ItemStack it = new ItemStack(Material.ARROW);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§a翻页");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§c左键§7 前往上一页");
        lores.add("§a右键§7 前往下一页");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CREATE_NEW_ITEM(final String what, final Material type) {
        final ItemStack it = new ItemStack(type);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§a新建" + what);

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击创建一个新的" + what + "。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack DELETE(final String what) {
        final ItemStack it = new ItemStack(Material.BARRIER);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§c删除此" + what);

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§cShift + 左键§7 删除此" + what + "。");
        lores.add(" ");
        lores.add("§c§l警告：此操作不可撤销！");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_MYTHICMOB() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6MythicMob ID");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置此宠物对应的 MythicMob 怪物 ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_PERMISSION() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6解锁权限");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置解锁并召唤此宠物所需的权限节点。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_MOUNTABLE() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6可骑乘");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7此宠物是否允许骑乘");
        lores.add("§7（模型中需包含骑乘骨骼，详见 Wiki）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_MOUNT_TYPE() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6骑乘类型");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物骑乘方式（walking / flying）");
        lores.add("§7仅在开启可骑乘时生效。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_DESPAWN_ON_DISMOUNT() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6下骑自动收回");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7玩家从宠物上下来时是否自动收回宠物。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_AUTORIDE() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6召唤自动骑乘");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7召唤此宠物时玩家是否自动骑乘上去。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_MOUNT_PERMISSION() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6骑乘权限");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置骑乘该宠物所需的额外权限节点。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_DESPAWN_SKILL() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6收回技能");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物被收回时触发的 MythicMobs 技能（可选）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_DISTANCE() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6开始跟随距离");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7宠物与主人超过该距离后开始走回主人身边。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_SPAWN_RANGE() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6召唤随机半径");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物在主人周围随机生成的半径范围。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_COMING_BACK_RANGE() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6停止跟随距离");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7宠物靠近主人到该距离内时停下待命。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_INVENTORY_SIZE() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6宠物背包大小");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物背包格子数（9 的倍数，0 表示无背包）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_TAMING_PROGRESS_SKILL() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6驯服 - 进度技能");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置玩家喂食驯服宠物时触发的技能。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_TAMING_FINISHED_SKILL() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6驯服 - 完成技能");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置玩家完成驯服时触发的技能。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_ICON() {
        final ItemStack it = new ItemStack(Material.END_CRYSTAL);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6宠物图标");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置该宠物的展示图标。");
        lores.add(" ");
        lores.add("§7用背包中的物品点击此槽位即可替换。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_SIGNALS() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6指令信号列表");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置可通过指令棒施放的信号列表。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_SIGNAL_STICK() {
        final ItemStack it = new ItemStack(Material.BLAZE_ROD);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6指令棒物品");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物对应的指令棒物品。");
        lores.add(" ");
        lores.add("§7用背包中的物品点击此槽位即可替换。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_GET_SIGNAL_STICK_FROM_MENU() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6菜单获取指令棒");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7是否允许在宠物交互菜单中直接领取指令棒。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_SKINS() {
        final ItemStack it = new ItemStack(Material.LEATHER);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6皮肤设置");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7添加、编辑或删除此宠物的皮肤。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVELS() {
        final ItemStack it = new ItemStack(Material.EXPERIENCE_BOTTLE);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6成长与等级系统");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7添加或编辑此宠物的成长等级与属性。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    /**
     * PET EDITOR LEVEL icon
     */
    public EditorItems setupPetLevelIcon(final String petId, final String levelId) {
        final Pet pet = PetConfig.loadConfigPet(petId);
        final PetLevel level = pet.getPetLevels().stream().filter(petLevel -> petLevel.getLevelId().equals(levelId)).findFirst().orElse(null);

        final ItemStack it = new ItemStack(Material.EXPERIENCE_BOTTLE);
        final ItemMeta meta = it.getItemMeta();

        meta.setDisplayName("§a" + level.getLevelName());
        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7升级经验阈值：§a" + level.getExpThreshold());
        lores.add(" ");
        lores.add("§e点击编辑此等级。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = level;

        return this;
    }

    private static ItemStack PET_EDITOR_LEVEL_NAME() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6等级名称");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置该等级的显示名称。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_EXP_THRESHOLD() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6经验阈值");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物达到该等级所需的最低经验值。");
        lores.add("§c注意：第一级应从 0 经验开始。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_MAX_HEALTH() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6最大生命值");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物在该等级的最大生命值。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_REGENERATION() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6生命恢复");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物的生命自然恢复速度。§c（生命/秒）");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_RESISTANCE_MODIFIER() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6抗性修正");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物受到伤害时的减伤除数倍率。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_DAMAGE_MODIFIER() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6伤害修正");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物造成伤害的乘算倍率。");
        lores.add("§c此项不会自动生效，需在 MythicMobs 中通过占位符调用。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_POWER() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6技能威力修正");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物技能威力的乘算倍率。");
        lores.add("§c此项不会自动生效，需在 MythicMobs 中通过占位符调用。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_COOLDOWN_RESPAWN() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6冷却 - 复活");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物死亡后再次召唤的冷却时间（秒）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_COOLDOWN_REVOKE() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6冷却 - 收回");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物被收回后再次召唤的冷却时间（秒）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_INVENTORY_EXTENSION() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6背包扩容");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物达到该等级时额外解锁的背包格子数。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_ANNOUNCEMENT_TEXT() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6升级公告 - 文本");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物升级/进化时展示的公告文本。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_ANNOUNCEMENT_TYPE() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6升级公告 - 类型");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置公告的展示方式（CHAT / TITLE / ACTIONBAR）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_ANNOUNCEMENT_SKILL() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6升级公告 - 技能");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物升级/进化时施放的 MythicMobs 技能。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_EVOLUTION_PET_ID() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6进化 - 目标宠物 ID");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物进化后的目标宠物 ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_EVOLUTION_DELAY() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6进化 - 延迟");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置触发进化前的延迟时间（单位：tick，可配合特效技能）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_LEVEL_EVOLUTION_REMOVE_ACCESS() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6进化 - 移除旧形态权限");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7进化后是否移除旧形态宠物的权限（推荐开启）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    /**
     * PET EDITOR SKIN icon
     */
    public EditorItems setupSkinIcon(final String petId, final String skinId) {

        final Pet pet = PetConfig.loadConfigPet(petId);
        final PetSkin skin = PetSkin.getSkins(pet).stream().filter(petSkin -> petSkin.getPathId().equals(skinId)).findFirst().orElse(null);

        ItemStack it = new ItemStack(Material.LEATHER);
        if (skin.getIcon() != null)
            it = skin.getIcon().clone();

        final ItemMeta meta = it.getItemMeta();

        meta.setDisplayName("§6皮肤：§e" + skin.getMythicMobId());
        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§e点击编辑此皮肤。");

        meta.setLore(lores);

        it.setItemMeta(meta);

        this.item = it;

        this.value = skin;

        return this;
    }

    public EditorItems setupEditSkinIcon(final String petId, final String skinId) {

        final Pet pet = PetConfig.loadConfigPet(petId);
        final PetSkin skin = PetSkin.getSkins(pet).stream().filter(petSkin -> petSkin.getPathId().equals(skinId)).findFirst().orElse(null);

        ItemStack it = new ItemStack(Material.LEATHER);
        if (skin.getIcon() != null)
            it = skin.getIcon().clone();

        final ItemMeta meta = it.getItemMeta();

        meta.setDisplayName("§6皮肤：§e" + skin.getMythicMobId());
        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§e拖拽物品点击此图标");
        lores.add("§e即可替换皮肤图标。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = skin;

        return this;
    }

    private static ItemStack PET_EDITOR_SKIN_MYTHICMOB() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6皮肤 - MythicMob");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置应用此皮肤时切换的 MythicMob ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PET_EDITOR_SKIN_PERMISSION() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6皮肤 - 解锁权限");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置解锁此皮肤所需的权限节点。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }


    /**
     * Category icons
     */
    public EditorItems setupCategoryIcon(final String categoryId) {
        final Category category = CategoryConfig.loadConfigCategory(categoryId);
        ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        if (category.getIcon() != null)
            it = category.getIcon().clone();

        final ItemMeta meta = it.getItemMeta();

        meta.setDisplayName("§6分类：§e" + category.getIconName());
        final ArrayList<String> lores = new ArrayList<>();

        lores.add("§e点击编辑此分类。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = category;

        return this;
    }


    public EditorItems setupEditCategoryIcon(final String categoryId) {
        final Category category = CategoryConfig.loadConfigCategory(categoryId);
        ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        if (category.getIcon() != null)
            it = category.getIcon().clone();

        final ItemMeta meta = it.getItemMeta();

        meta.setDisplayName("§6分类：§e" + category.getIconName());
        final ArrayList<String> lores = new ArrayList<>();

        lores.add("§a已排除分类：");
        if (category.getExcludedCategoriesId().size() == 0)
            lores.add("§7- §6无");
        for(final String excludedCategoryId : category.getExcludedCategoriesId())
            lores.add("§7- " + excludedCategoryId);

        lores.add(" ");

        if (category.isDefaultCategory()) {
            lores.add("§a包含全部宠物 §7（默认分类）");
        }
        else {
            lores.add("§a包含宠物：");
            if (category.getPets().size() == 0)
                lores.add("§7- §6无");
            for(final Pet pet : category.getPets())
                lores.add(" §7 - " + pet.getId());
        }

        lores.add(" ");

        lores.add("§e拖拽物品点击此图标");
        lores.add("§e即可替换分类图标。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = category;

        return this;
    }

    private static ItemStack CATEGORY_EDITOR_CATEGORY_EDIT_ID() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6分类 ID");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7点击修改此分类的 ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CATEGORY_EDITOR_CATEGORY_EDIT_DEFAULT_CATEGORY() {
        final ItemStack it = new ItemStack(Material.KNOWLEDGE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6设为默认分类");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7（可选）是否默认收录所有宠物到此分类。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }


    private static ItemStack CATEGORY_EDITOR_CATEGORY_EDIT_EXCLUDED_CATEGORIES() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6排除分类");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§a（可选）§7排除指定分类中的全部宠物。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CATEGORY_EDITOR_CATEGORY_EDIT_PET_ADD() {
        final ItemStack it = new ItemStack(Material.GOLD_INGOT);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§a添加§6宠物");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7向此分类中添加一个宠物。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CATEGORY_EDITOR_CATEGORY_EDIT_PET_REMOVE() {
        final ItemStack it = new ItemStack(Material.NETHER_BRICK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§c移除§6宠物");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7从此分类中移除一个宠物。");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CATEGORY_EDITOR_CATEGORY_EDIT_TITLE_NAME() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6分类菜单标题");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置打开此分类时显示的菜单标题。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack CATEGORY_EDITOR_CATEGORY_EDIT_ICON_NAME() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6分类图标名称");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置此分类在菜单中展示的图标名称。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    /**
     * Items editor
     */
    public EditorItems setupItemIcon(final String itemId) {
        ItemStack it = new ItemStack(Material.BEDROCK);
        final ItemStack loadedIt = ItemsListConfig.loadConfigItem(itemId);
        if (loadedIt != null)
            it = loadedIt.clone();

        final ItemMeta meta = it.getItemMeta();

        final ArrayList<String> lores = new ArrayList<>();

        lores.add(" ");
        lores.add("§aID：§b" + itemId);
        lores.add(" ");
        lores.add("§e点击编辑此物品。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = itemId;

        return this;
    }

    public EditorItems setupEditItemIcon(final String itemId) {
        ItemStack it = new ItemStack(Material.BEDROCK);
        final ItemStack loadedIt = ItemsListConfig.loadConfigItem(itemId);
        if (loadedIt != null)
            it = loadedIt.clone();

        final ItemMeta meta = it.getItemMeta();

        ArrayList<String> lores = new ArrayList<>();
        if (it.getItemMeta().hasLore() && it.getItemMeta().getLore() != null)
        {
            lores = (ArrayList<String>) it.getItemMeta().getLore();
        }

        lores.add(" ");
        lores.add("§e拖拽物品点击此处即可替换。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = itemId;

        return this;
    }

    private static ItemStack ITEMS_EDIT_ID() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6物品 ID");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7修改此物品的配置键名 ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    /**
     * Pet food editor
     */
    public EditorItems setupPetfoodIcon(final String petFoodId) {
        ItemStack it = new ItemStack(Material.BEDROCK);
        final PetFood petFood = PetFoodConfig.loadConfigPetFood(petFoodId);
        if (petFood.getItemStack() != null)
            it = petFood.getItemStack().clone();

        final ItemMeta meta = it.getItemMeta();

        final ArrayList<String> lores = new ArrayList<>();

        lores.add(" ");
        lores.add("§aID：§b" + petFood.getId());
        lores.add(" ");
        lores.add("§e点击编辑此宠物食物。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = petFood;

        return this;
    }

    public EditorItems setupEditPetFoodIcon(final String petFoodId) {
        ItemStack it = new ItemStack(Material.BEDROCK);
        final PetFood petFood = PetFoodConfig.loadConfigPetFood(petFoodId);
        if (petFood.getItemStack() != null)
            it = petFood.getItemStack().clone();

        final ItemMeta meta = it.getItemMeta();

        ArrayList<String> lores = new ArrayList<>();
        if (it.getItemMeta().hasLore() && it.getItemMeta().getLore() != null)
        {
            lores = (ArrayList<String>) it.getItemMeta().getLore();
        }

        lores.add(" ");
        lores.add("§e拖拽物品点击此处即可替换。");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;

        this.value = petFood;

        return this;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_ID() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6宠物食物 ID");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7修改此宠物食物的 ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    public EditorItems setupPetFoodEditorEditItem(final String petFoodId) {
        final PetFood petFood = PetFoodConfig.loadConfigPetFood(petFoodId);
        ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        if (petFood.getItemStack() != null)
            it = petFood.getItemStack().clone();
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6食物物品");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置食物对应的物品。");
        lores.add("§7可填已注册的§a宠物物品 ID§7，或任意原版 §bMATERIAL§7。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);

        this.item = it;
        return this;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_TYPE() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6宠物食物类型");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物食物的效果类型（详见 Wiki）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_POWER() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6效果数值");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置此宠物食物的强度数值。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_DURATION() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6增益持续时间");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7当食物类型为增益（Buff）时，设置持续时间（单位：tick）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_OPERATOR() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6运算方式");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置应用效果数值时的数学运算方式（详见 Wiki）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_SIGNAL() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6触发信号");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置向宠物喂食该食物时触发的 MythicMobs 信号。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_PETS_ADD() {
        final ItemStack it = new ItemStack(Material.GOLD_INGOT);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§a添加§6适用宠物");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§a添加§7可食用此食物的宠物。§a（可选）");
        lores.add(" ");
        lores.add("§7当前限定宠物：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_PETS_REMOVE() {
        final ItemStack it = new ItemStack(Material.NETHER_BRICK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§c移除§6适用宠物");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§c移除§7适用宠物限制。§a（可选）");
        lores.add(" ");
        lores.add("§7当前限定宠物：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_EVOLUTION() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6进化目标");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§a（可选）§7设置宠物食用后触发进化的目标宠物 ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_EXP_THRESHOLD() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6经验门槛");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置宠物达到该经验值后才可食用此食物。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_DELAY() {
        final ItemStack it = new ItemStack(Material.ENCHANTED_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6进化延迟");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7使用进化食物时，触发进化前的延迟时间（tick）。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_PERMISSION() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6使用权限");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7设置使用此宠物食物所需的权限节点。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }

    private static ItemStack PETFOOD_EDITOR_EDIT_UNLOCKED_PET() {
        final ItemStack it = new ItemStack(Material.WRITABLE_BOOK);
        final ItemMeta meta = it.getItemMeta();
        meta.setDisplayName("§6解锁目标宠物");

        final ArrayList<String> lores = new ArrayList<>();
        lores.add(" ");
        lores.add("§7当食物类型为 §aUNLOCK§7 时，指定要解锁的宠物 ID。");
        lores.add(" ");
        lores.add("§7当前值：§e%value%");

        meta.setLore(lores);
        it.setItemMeta(meta);
        return it;
    }
}
