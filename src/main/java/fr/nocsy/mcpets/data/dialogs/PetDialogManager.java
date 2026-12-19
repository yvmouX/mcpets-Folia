package fr.nocsy.mcpets.data.dialogs;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.data.Category;
import fr.nocsy.mcpets.data.CategoryType;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.PetSkin;
import fr.nocsy.mcpets.data.config.FormatArg;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.inventories.CategoriesMenu;
import fr.nocsy.mcpets.data.inventories.MountInteractionMenu;
import fr.nocsy.mcpets.data.inventories.MountMenu;
import fr.nocsy.mcpets.data.inventories.PetInteractionMenu;
import fr.nocsy.mcpets.data.inventories.PetMenu;
import fr.nocsy.mcpets.data.livingpets.PetLevel;
import fr.nocsy.mcpets.data.livingpets.PetStats;
import fr.nocsy.mcpets.data.sql.PlayerData;
import fr.nocsy.mcpets.listeners.PetInteractionMenuListener;
import fr.nocsy.mcpets.utils.FoliaScheduler;
import fr.nocsy.mcpets.utils.Utils;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.body.ItemDialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

/**
 * Native Paper / Folia 26.3 Dialog UI manager for MCPets.
 * Automatically falls back to the classic chest GUI for Bedrock players or unsupported clients.
 */
public final class PetDialogManager {

    private static final Duration CALLBACK_LIFETIME = Duration.ofMinutes(5);
    private static final int EXIT_BUTTON_WIDTH = 136;
    private static final int INTERACTION_BUTTON_WIDTH = 136;

    private static final TextColor COLOR_GREEN = TextColor.color(0x52E585);
    private static final TextColor COLOR_RED = TextColor.color(0xFF6B6B);
    private static final TextColor COLOR_AMBER = TextColor.color(0xFFA94D);
    private static final TextColor COLOR_GOLD = TextColor.color(0xFFD166);
    private static final TextColor COLOR_MUTED = TextColor.color(0x9CA3AF);
    private static final TextColor COLOR_DIM = TextColor.color(0x6B7280);

    private PetDialogManager() {
    }

    public static boolean shouldUseDialog(@Nullable final Player player) {
        return DialogSupport.shouldUseDialog(player);
    }

    public static boolean isBedrockPlayer(@NotNull final Player player) {
        return DialogSupport.isBedrockPlayer(player);
    }

    // ==================== 1. Categories Dialog ====================

    public static void openCategories(@NotNull final Player player,
                                      @Nullable final CategoryType filterType,
                                      final int requestedPage) {
        if (!shouldUseDialog(player)) {
            CategoriesMenu.openFilteredInventory(player, filterType, requestedPage);
            return;
        }

        final List<Category> allCategories = filterType == null
                ? Category.getCategories()
                : Category.getCategories(filterType);

        if (allCategories.isEmpty()) {
            if (filterType == CategoryType.MOUNT) {
                openMountMenu(player, player, 0);
            } else {
                openPetMenu(player, player, 0);
            }
            return;
        }

        final List<CategoryEntry> ownedCategories = new ArrayList<>();
        for (final Category category : allCategories) {
            int owned = 0;
            for (final Pet pet : category.getPets()) {
                if (pet.has(player)) owned++;
            }
            if (owned > 0) {
                ownedCategories.add(new CategoryEntry(category, owned));
            }
        }

        final int columns = GlobalConfig.getInstance().getDialogMenuColumns();
        final int pageSize = GlobalConfig.getInstance().getDialogMenuPageSize();
        final int btnWidth = buttonWidthForColumns(columns);
        final int maxPages = Math.max(1, (int) Math.ceil((double) ownedCategories.size() / pageSize));
        final int page = Math.clamp(requestedPage, 0, maxPages - 1);
        final int start = page * pageSize;
        final int end = Math.min(ownedCategories.size(), start + pageSize);

        final Component baseTitle = filterType == CategoryType.MOUNT
                ? Language.DIALOG_MOUNT_CATEGORIES_TITLE.getComponent()
                : Language.DIALOG_CATEGORIES_TITLE.getComponent();
        final Component title = appendPageSuffix(baseTitle, page, maxPages);

        final List<DialogBody> bodies = new ArrayList<>();
        if (ownedCategories.isEmpty()) {
            bodies.add(DialogBody.plainMessage(Language.DIALOG_EMPTY_CATEGORIES.getComponent(), 260));
        }

        final ClickCallback.Options opts = callbackOptions();
        final List<ActionButton> buttons = new ArrayList<>();

        // Quick jump button(s) for currently active pet(s)/mount(s)
        addActivePetShortcuts(buttons, player, filterType == CategoryType.MOUNT, null, btnWidth, opts,
                () -> openCategories(player, filterType, page));

        for (int i = start; i < end; i++) {
            final CategoryEntry entry = ownedCategories.get(i);
            final Category cat = entry.category();
            final Component catName = extractCategoryLabel(cat);
            final Component label = catName.append(Component.text(" (" + entry.ownedCount() + ")", COLOR_DIM));
            final Component tooltip = extractItemTooltip(cat.getIcon());

            final ActionButton.Builder btn = ActionButton.builder(label).width(btnWidth);
            if (tooltip != null) btn.tooltip(tooltip);
            btn.action(DialogAction.customClick((view, audience) -> {
                if (audience instanceof final Player p) {
                    FoliaScheduler.runEntity(p, () -> {
                        if (p.isOnline()) openCategory(p, cat, 0);
                    });
                }
            }, opts));
            buttons.add(btn.build());
        }

        addPaginationButtons(buttons, page, maxPages, btnWidth, opts,
                (p, nextPage) -> openCategories(p, filterType, nextPage));

        final ActionButton exitBtn = buildCloseButton(opts);
        final Dialog dialog = createMultiOrNotice(buildBase(title, bodies, List.of()), buttons, exitBtn, columns);
        showDialogSafely(player, dialog, () -> CategoriesMenu.openFilteredInventory(player, filterType, page));
    }

    // ==================== 2. Single Category Pets Dialog ====================

    public static boolean openCategory(@NotNull final Player player,
                                       @NotNull final Category category,
                                       final int requestedPage) {
        if (!shouldUseDialog(player)) {
            return category.openChestInventory(player, requestedPage);
        }

        PlayerData.get(player.getUniqueId());

        final List<Pet> playerPets = new ArrayList<>();
        for (final Pet template : category.getPets()) {
            if (!template.has(player)) continue;
            final Pet copy = template.copy();
            copy.setOwner(player.getUniqueId());
            copy.setPetStats();
            playerPets.add(copy);
        }

        final int columns = GlobalConfig.getInstance().getDialogMenuColumns();
        final int pageSize = GlobalConfig.getInstance().getDialogMenuPageSize();
        final int btnWidth = buttonWidthForColumns(columns);
        final int maxPages = Math.max(1, (int) Math.ceil((double) playerPets.size() / pageSize));
        final int page = Math.clamp(requestedPage, 0, maxPages - 1);
        final int start = page * pageSize;
        final int end = Math.min(playerPets.size(), start + pageSize);

        final Component title = appendPageSuffix(sanitizeDarkString(category.getDisplayName()), page, maxPages);

        final List<DialogBody> bodies = new ArrayList<>();
        if (playerPets.isEmpty()) {
            final boolean isMountCat = category.getCategoryType() == CategoryType.MOUNT;
            bodies.add(DialogBody.plainMessage(
                    (isMountCat ? Language.DIALOG_EMPTY_MOUNTS : Language.DIALOG_EMPTY_PETS).getComponent(), 260));
        }

        final Map<String, Pet> activeById = indexActivePets(player);
        final ClickCallback.Options opts = callbackOptions();
        final List<ActionButton> buttons = new ArrayList<>();

        for (int i = start; i < end; i++) {
            final Pet pet = playerPets.get(i);
            final Pet activeInstance = activeById.get(pet.getId());
            buttons.add(buildPetCardButton(pet, activeInstance, true, btnWidth, opts,
                    () -> openCategory(player, category, page)));
        }

        addPaginationButtons(buttons, page, maxPages, btnWidth, opts,
                (p, nextPage) -> openCategory(p, category, nextPage));

        final CategoryType backType = category.getCategoryType() == CategoryType.MOUNT
                ? CategoryType.MOUNT
                : CategoryType.PET;
        final ActionButton exitBtn = !Category.getCategories(backType).isEmpty()
                ? buildBackButton(opts, p -> openCategories(p, backType, 0))
                : buildCloseButton(opts);

        final Dialog dialog = createMultiOrNotice(buildBase(title, bodies, List.of()), buttons, exitBtn, columns);
        showDialogSafely(player, dialog, () -> category.openChestInventory(player, page));
        return true;
    }

    // ==================== 3. Pets Menu Dialog ====================

    public static void openPetMenu(@NotNull final Player viewer,
                                   @NotNull final Player targetOwner,
                                   final int requestedPage) {
        if (!shouldUseDialog(viewer)) {
            new PetMenu(targetOwner, requestedPage).openChestInventory(viewer);
            return;
        }

        final boolean viewingSelf = viewer.getUniqueId().equals(targetOwner.getUniqueId());
        if (viewingSelf && requestedPage == 0 && !Category.getCategories(CategoryType.PET).isEmpty()) {
            openCategories(viewer, CategoryType.PET, 0);
            return;
        }

        PlayerData.get(targetOwner.getUniqueId());
        final List<Pet> availablePets = Pet.getAvailablePets(targetOwner);
        openPetListDialog(viewer, targetOwner, availablePets, false, requestedPage,
                () -> new PetMenu(targetOwner, requestedPage).openChestInventory(viewer));
    }

    // ==================== 4. Mounts Menu Dialog ====================

    public static void openMountMenu(@NotNull final Player viewer,
                                     @NotNull final Player targetOwner,
                                     final int requestedPage) {
        if (!shouldUseDialog(viewer)) {
            new MountMenu(targetOwner, requestedPage).openChestInventory(viewer);
            return;
        }

        final boolean viewingSelf = viewer.getUniqueId().equals(targetOwner.getUniqueId());
        if (viewingSelf && requestedPage == 0 && !Category.getCategories(CategoryType.MOUNT).isEmpty()) {
            openCategories(viewer, CategoryType.MOUNT, 0);
            return;
        }

        PlayerData.get(targetOwner.getUniqueId());
        final List<Pet> availableMounts = Pet.getAvailablePets(targetOwner)
                .stream()
                .filter(Pet::isMountable)
                .toList();
        openPetListDialog(viewer, targetOwner, availableMounts, true, requestedPage,
                () -> new MountMenu(targetOwner, requestedPage).openChestInventory(viewer));
    }

    private static void openPetListDialog(@NotNull final Player viewer,
                                          @NotNull final Player targetOwner,
                                          @NotNull final List<Pet> pets,
                                          final boolean isMountMenu,
                                          final int requestedPage,
                                          @NotNull final Runnable chestFallback) {
        final boolean viewingSelf = viewer.getUniqueId().equals(targetOwner.getUniqueId());
        final int columns = GlobalConfig.getInstance().getDialogMenuColumns();
        final int pageSize = GlobalConfig.getInstance().getDialogMenuPageSize();
        final int btnWidth = buttonWidthForColumns(columns);
        final int maxPages = Math.max(1, (int) Math.ceil((double) pets.size() / pageSize));
        final int page = Math.clamp(requestedPage, 0, maxPages - 1);
        final int start = page * pageSize;
        final int end = Math.min(pets.size(), start + pageSize);

        Component baseTitle = (isMountMenu ? Language.DIALOG_MOUNTS_TITLE : Language.DIALOG_PETS_TITLE).getComponent();
        if (!viewingSelf) {
            baseTitle = baseTitle.append(Component.text(" · " + targetOwner.getName(), COLOR_MUTED));
        }
        final Component title = appendPageSuffix(baseTitle, page, maxPages);

        final List<DialogBody> bodies = new ArrayList<>();
        if (pets.isEmpty()) {
            bodies.add(DialogBody.plainMessage(
                    (isMountMenu ? Language.DIALOG_EMPTY_MOUNTS : Language.DIALOG_EMPTY_PETS).getComponent(), 260));
        }

        final Map<String, Pet> activeById = viewingSelf ? indexActivePets(viewer) : Map.of();
        final List<String> visibleIds = new ArrayList<>();
        for (int i = start; i < end; i++) {
            visibleIds.add(pets.get(i).getId());
        }

        final ClickCallback.Options opts = callbackOptions();
        final List<ActionButton> buttons = new ArrayList<>();

        if (viewingSelf && !activeById.isEmpty()) {
            addActivePetShortcuts(buttons, viewer, isMountMenu, visibleIds, btnWidth, opts,
                    () -> {
                        if (isMountMenu) openMountMenu(viewer, targetOwner, page);
                        else openPetMenu(viewer, targetOwner, page);
                    });
        }

        for (int i = start; i < end; i++) {
            final Pet pet = pets.get(i);
            final Pet activeInstance = activeById.get(pet.getId());
            buttons.add(buildPetCardButton(pet, activeInstance, viewingSelf, btnWidth, opts,
                    () -> {
                        if (isMountMenu) openMountMenu(viewer, targetOwner, page);
                        else openPetMenu(viewer, targetOwner, page);
                    }));
        }

        addPaginationButtons(buttons, page, maxPages, btnWidth, opts, (p, nextPage) -> {
            if (isMountMenu) openMountMenu(p, targetOwner, nextPage);
            else openPetMenu(p, targetOwner, nextPage);
        });

        final ActionButton exitBtn = buildCloseButton(opts);
        final Dialog dialog = createMultiOrNotice(buildBase(title, bodies, List.of()), buttons, exitBtn, columns);
        showDialogSafely(viewer, dialog, chestFallback);
    }

    // ==================== 5. Pet / Mount Interaction Dialog ====================

    public static void openInteractionMenu(@NotNull final Player viewer,
                                           @NotNull final Pet pet,
                                           final boolean isMount,
                                           final boolean commandMode) {
        openInteractionMenu(viewer, pet, isMount, commandMode, null);
    }

    public static void openInteractionMenu(@NotNull final Player viewer,
                                           @NotNull final Pet pet,
                                           final boolean isMount,
                                           final boolean commandMode,
                                           @Nullable final Runnable customBack) {
        if (!pet.isStillHere() || pet.getTamingProgress() < 1) {
            return;
        }

        if (!shouldUseDialog(viewer)) {
            openChestInteractionFallback(viewer, pet, isMount, commandMode);
            return;
        }

        if (pet.getOwner() != null && pet.getOwner().equals(viewer.getUniqueId())) {
            pet.setLastInteractedWith(viewer);
        } else if (viewer.hasPermission(PPermission.ADMIN.getPermission())) {
            pet.setLastOpInteracted(viewer);
        }

        final Component petName = extractPetDisplayName(pet);
        final String petPlainName = PlainTextComponentSerializer.plainText().serialize(petName);
        final Component title = Language.DIALOG_PET_INTERACTION_TITLE.getComponentFormatted(
                new FormatArg("%pet%", petPlainName));

        final List<DialogBody> bodies = buildInteractionHeader(pet, petName);
        final ClickCallback.Options opts = callbackOptions();
        final List<ActionButton> buttons = new ArrayList<>();

        // Mount / Dismount
        if (!commandMode && GlobalConfig.getInstance().isMountable() && pet.isMountable()) {
            final boolean isRiding = pet.hasMount(viewer);
            final Component mountLabel = isRiding
                    ? Language.DIALOG_DISMOUNT_BUTTON.getComponent()
                    : Language.MOUNT_ITEM_NAME.getComponent();
            buttons.add(ActionButton.builder(mountLabel)
                    .width(INTERACTION_BUTTON_WIDTH)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (!p.isOnline()) return;
                                p.closeDialog();
                                if (!pet.isStillHere()) {
                                    Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                                    return;
                                }
                                if (pet.hasMount(p)) {
                                    pet.dismount(p);
                                } else {
                                    PetInteractionMenuListener.mount(p, pet);
                                }
                            });
                        }
                    }, opts))
                    .build());
        }

        // Carry on head / Put down
        if (!commandMode && GlobalConfig.getInstance().isCarryable() && pet.isCarryable()) {
            final boolean isCarried = pet.isCurrentlyCarriedBy(viewer) || pet.isCarriedOnHead();
            final Component carryLabel = isCarried
                    ? Language.DIALOG_UNCARRY_BUTTON.getComponent()
                    : Language.DIALOG_CARRY_BUTTON.getComponent();
            buttons.add(ActionButton.builder(carryLabel)
                    .width(INTERACTION_BUTTON_WIDTH)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (!p.isOnline()) return;
                                p.closeDialog();
                                if (!pet.isStillHere()) {
                                    Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                                    return;
                                }
                                final boolean ok = pet.setCarriedByOwner(p, !isCarried);
                                if (ok) {
                                    (!isCarried ? Language.PET_CARRIED : Language.PET_UNCARRIED)
                                            .sendMessageFormatted(p, new FormatArg("%pet%", petPlainName));
                                }
                            });
                        }
                    }, opts))
                    .build());
        }

        // Rename -> opens native text-input Dialog
        if (GlobalConfig.getInstance().isNameable()) {
            buttons.add(ActionButton.builder(Language.RENAME_ITEM_NAME.getComponent())
                    .width(INTERACTION_BUTTON_WIDTH)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (!p.isOnline()) return;
                                if (!pet.isStillHere()) {
                                    p.closeDialog();
                                    Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                                    return;
                                }
                                openRenameDialog(p, pet, null, null,
                                        () -> openInteractionMenu(p, pet, isMount, commandMode, customBack));
                            });
                        }
                    }, opts))
                    .build());
        }

        // Skins -> opens native Skins Dialog
        if (pet.hasSkins()) {
            buttons.add(ActionButton.builder(Language.SKINS_ITEM_NAME.getComponent())
                    .width(INTERACTION_BUTTON_WIDTH)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (!p.isOnline()) return;
                                if (!pet.isStillHere()) {
                                    p.closeDialog();
                                    Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                                    return;
                                }
                                openSkinsDialog(p, pet, 0,
                                        () -> openInteractionMenu(p, pet, isMount, commandMode, customBack));
                            });
                        }
                    }, opts))
                    .build());
        }

        // Signal stick
        if (!commandMode
                && pet.getSignals() != null
                && !pet.getSignals().isEmpty()
                && pet.isEnableSignalStickFromMenu()
                && pet.getSignalStick() != null) {
            final Component stickLabel = extractItemNameOrDefault(
                    pet.getSignalStick(), Language.DIALOG_SIGNAL_STICK_BUTTON.getComponent());
            buttons.add(ActionButton.builder(stickLabel)
                    .width(INTERACTION_BUTTON_WIDTH)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (!p.isOnline()) return;
                                p.closeDialog();
                                if (!pet.isStillHere()) {
                                    Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                                    return;
                                }
                                pet.giveStickSignals(p);
                            });
                        }
                    }, opts))
                    .build());
        }

        // Pet backpack inventory (real chest inventory, cannot be represented in Dialog)
        if (!commandMode && pet.getInventorySize() > 0) {
            buttons.add(ActionButton.builder(Language.INVENTORY_ITEM_NAME.getComponent())
                    .width(INTERACTION_BUTTON_WIDTH)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (!p.isOnline()) return;
                                p.closeDialog();
                                if (!pet.isStillHere()) {
                                    Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                                    return;
                                }
                                PetInteractionMenuListener.inventory(p, pet);
                            });
                        }
                    }, opts))
                    .build());
        }

        // Revoke / Despawn
        buttons.add(ActionButton.builder(Language.DIALOG_REVOKE_BUTTON.getComponent())
                .width(INTERACTION_BUTTON_WIDTH)
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof final Player p) {
                        FoliaScheduler.runEntity(p, () -> {
                            if (!p.isOnline()) return;
                            p.closeDialog();
                            if (!pet.isStillHere()) {
                                Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                                return;
                            }
                            PetInteractionMenuListener.revoke(p, pet);
                        });
                    }
                }, opts))
                .build());

        final ActionButton exitBtn;
        if (customBack != null) {
            exitBtn = buildBackButton(opts, p -> customBack.run());
        } else if (commandMode || GlobalConfig.getInstance().isActivateBackMenuIcon()) {
            exitBtn = buildBackButton(opts, p -> {
                if (isMount) openMountMenu(p, p, 0);
                else openPetMenu(p, p, 0);
            });
        } else {
            exitBtn = buildCloseButton(opts);
        }

        final int cols = buttons.size() <= 1 ? 1 : 2;
        final Dialog dialog = createMultiOrNotice(buildBase(title, bodies, List.of()), buttons, exitBtn, cols);
        showDialogSafely(viewer, dialog, () -> openChestInteractionFallback(viewer, pet, isMount, commandMode));
    }

    // ==================== 6. Inline Rename Input Dialog ====================

    public static void openRenameDialog(@NotNull final Player viewer,
                                        @NotNull final Pet pet,
                                        @Nullable final String draft,
                                        @Nullable final Component errorBanner,
                                        @Nullable final Runnable onReturn) {
        if (!pet.isStillHere()) {
            Language.REVOKED_BEFORE_CHANGES.sendMessage(viewer);
            return;
        }
        if (!shouldUseDialog(viewer)) {
            pet.setLastInteractedWith(viewer);
            PetInteractionMenuListener.changeName(viewer);
            return;
        }

        String initialValue = draft;
        if (initialValue == null) {
            final String cur = pet.getCurrentName();
            if (cur != null && !cur.equalsIgnoreCase(Language.TAG_TO_REMOVE_NAME.getMessage())) {
                initialValue = cur;
            } else {
                initialValue = "";
            }
        }

        final int maxRawLen = Math.max(GlobalConfig.getInstance().getMaxNameLength() * 4, 64);

        final List<DialogBody> bodies = new ArrayList<>();
        if (errorBanner != null) {
            bodies.add(DialogBody.plainMessage(errorBanner, 260));
        }

        final List<DialogInput> inputs = List.of(
                DialogInput.text("pet_name", Language.DIALOG_RENAME_INPUT.getComponent())
                        .width(260)
                        .initial(initialValue)
                        .maxLength(maxRawLen)
                        .build()
        );

        final ClickCallback.Options opts = callbackOptions();
        final List<ActionButton> buttons = new ArrayList<>();

        // Save button
        buttons.add(ActionButton.builder(Language.DIALOG_RENAME_CONFIRM.getComponent())
                .width(INTERACTION_BUTTON_WIDTH)
                .action(DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof final Player p)) return;
                    final String raw = view.getText("pet_name");
                    final String trimmed = raw == null ? "" : raw.trim();
                    FoliaScheduler.runEntity(p, () -> {
                        if (!p.isOnline()) return;
                        if (!pet.isStillHere()) {
                            p.closeDialog();
                            Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                            return;
                        }

                        String name = trimmed.replace("'", "")
                                .replace(";;", ";")
                                .replace(";;;", ";");
                        if (name.isEmpty()) {
                            openRenameDialog(p, pet, trimmed, Language.NICKNAME_NOT_CHANGED.getComponent(), onReturn);
                            return;
                        }

                        final String blackListedWord = Utils.isInBlackList(name);
                        if (blackListedWord != null) {
                            final Component err = Language.BLACKLISTED_WORD.getComponentFormatted(
                                    new FormatArg("%word%", blackListedWord));
                            openRenameDialog(p, pet, trimmed, err, onReturn);
                            return;
                        }

                        final boolean stripColor = !p.hasPermission(PPermission.COLOR.getPermission());
                        pet.setDisplayName(name, true, stripColor);
                        Language.NICKNAME_CHANGED_SUCCESSFULY.sendMessage(p);

                        if (onReturn != null) {
                            onReturn.run();
                        } else {
                            p.closeDialog();
                        }
                    });
                }, opts))
                .build());

        // Clear / reset name button
        buttons.add(ActionButton.builder(Language.DIALOG_RENAME_CLEAR.getComponent())
                .width(INTERACTION_BUTTON_WIDTH)
                .action(DialogAction.customClick((view, audience) -> {
                    if (!(audience instanceof final Player p)) return;
                    FoliaScheduler.runEntity(p, () -> {
                        if (!p.isOnline()) return;
                        if (!pet.isStillHere()) {
                            p.closeDialog();
                            Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                            return;
                        }
                        pet.setDisplayName(Language.TAG_TO_REMOVE_NAME.getMessage(), true, false);
                        Language.NICKNAME_CHANGED_SUCCESSFULY.sendMessage(p);
                        if (onReturn != null) {
                            onReturn.run();
                        } else {
                            p.closeDialog();
                        }
                    });
                }, opts))
                .build());

        final ActionButton exitBtn = onReturn != null
                ? buildBackButton(opts, p -> onReturn.run())
                : buildCloseButton(Language.DIALOG_CANCEL_BUTTON.getComponent(), opts);

        final Dialog dialog = createMultiOrNotice(
                buildBase(Language.DIALOG_RENAME_TITLE.getComponent(), bodies, inputs),
                buttons, exitBtn, 2);
        showDialogSafely(viewer, dialog, () -> {
            pet.setLastInteractedWith(viewer);
            PetInteractionMenuListener.changeName(viewer);
        });
    }

    // ==================== 7. Pet Skins Dialog ====================

    public static boolean openSkinsDialog(@NotNull final Player viewer,
                                          @NotNull final Pet pet,
                                          final int requestedPage,
                                          @Nullable final Runnable onReturn) {
        if (!shouldUseDialog(viewer)) {
            return PetSkin.openChestInventory(viewer, pet);
        }

        final List<PetSkin> allSkins = PetSkin.getSkins(pet);
        if (allSkins.isEmpty()) {
            return false;
        }

        final List<PetSkin> allowedSkins = allSkins.stream()
                .filter(skin -> skin.getPermission() == null
                        || skin.getPermission().isEmpty()
                        || viewer.hasPermission(skin.getPermission()))
                .toList();

        final int columns = GlobalConfig.getInstance().getDialogMenuColumns();
        final int pageSize = GlobalConfig.getInstance().getDialogMenuPageSize();
        final int btnWidth = buttonWidthForColumns(columns);
        final int maxPages = Math.max(1, (int) Math.ceil((double) allowedSkins.size() / pageSize));
        final int page = Math.clamp(requestedPage, 0, maxPages - 1);
        final int start = page * pageSize;
        final int end = Math.min(allowedSkins.size(), start + pageSize);

        final String petPlainName = PlainTextComponentSerializer.plainText().serialize(extractPetDisplayName(pet));
        final Component title = appendPageSuffix(
                Language.DIALOG_SKINS_TITLE.getComponentFormatted(new FormatArg("%pet%", petPlainName)),
                page, maxPages);

        final List<DialogBody> bodies = new ArrayList<>();
        if (allowedSkins.isEmpty()) {
            bodies.add(DialogBody.plainMessage(Language.DIALOG_EMPTY_SKINS.getComponent(), 260));
        }

        final PetSkin activeSkin = pet.getActiveSkin();
        final ClickCallback.Options opts = callbackOptions();
        final List<ActionButton> buttons = new ArrayList<>();

        for (int i = start; i < end; i++) {
            final PetSkin skin = allowedSkins.get(i);
            final boolean isActive = activeSkin != null && activeSkin.getUuid().equals(skin.getUuid());
            Component label = extractItemNameOrDefault(skin.getIcon(), Component.text(skin.getMythicMobId()));
            if (isActive) {
                label = Component.text("✔ ", COLOR_GREEN).append(label);
            }
            final Component tooltip = extractItemTooltip(skin.getIcon());

            final ActionButton.Builder btn = ActionButton.builder(label).width(btnWidth);
            if (tooltip != null) btn.tooltip(tooltip);
            btn.action(DialogAction.customClick((view, audience) -> {
                if (audience instanceof final Player p) {
                    FoliaScheduler.runEntity(p, () -> {
                        if (!p.isOnline()) return;
                        p.closeDialog();
                        if (!pet.isStillHere()) {
                            Language.REVOKED_BEFORE_CHANGES.sendMessage(p);
                            return;
                        }
                        if (skin.apply(pet)) {
                            Language.SKIN_APPLIED.sendMessage(p);
                        } else {
                            Language.SKIN_COULD_NOT_APPLY.sendMessage(p);
                        }
                        pet.setActiveSkin(skin);
                    });
                }
            }, opts));
            buttons.add(btn.build());
        }

        addPaginationButtons(buttons, page, maxPages, btnWidth, opts,
                (p, nextPage) -> openSkinsDialog(p, pet, nextPage, onReturn));

        final ActionButton exitBtn = onReturn != null
                ? buildBackButton(opts, p -> onReturn.run())
                : buildCloseButton(opts);

        final Dialog dialog = createMultiOrNotice(buildBase(title, bodies, List.of()), buttons, exitBtn, columns);
        showDialogSafely(viewer, dialog, () -> PetSkin.openChestInventory(viewer, pet));
        return true;
    }

    // ==================== Shared UI Helpers ====================

    private static void addActivePetShortcuts(@NotNull final List<ActionButton> buttons,
                                              @NotNull final Player player,
                                              final boolean mountsOnly,
                                              @Nullable final List<String> alreadyVisibleIds,
                                              final int btnWidth,
                                              @NotNull final ClickCallback.Options opts,
                                              @NotNull final Runnable onReturn) {
        for (final Pet active : Pet.getActivePetsForOwner(player.getUniqueId())) {
            if (!active.isStillHere() || active.getTamingProgress() < 1) continue;
            final boolean isMountPet = active.isMount();
            if (mountsOnly && !isMountPet && !active.isMountable()) continue;
            if (!mountsOnly && isMountPet && !Category.getCategories(CategoryType.MOUNT).isEmpty()) continue;
            if (alreadyVisibleIds != null && alreadyVisibleIds.contains(active.getId())) continue;

            final String plain = PlainTextComponentSerializer.plainText().serialize(extractPetDisplayName(active));
            final Component label = Language.DIALOG_ACTIVE_PET_BUTTON.getComponentFormatted(
                    new FormatArg("%pet%", plain));
            final ItemStack infoStack = safeBuildPetItem(active);
            final Component tooltip = extractItemTooltip(infoStack);

            final ActionButton.Builder btn = ActionButton.builder(label).width(btnWidth);
            if (tooltip != null) btn.tooltip(tooltip);
            btn.action(DialogAction.customClick((view, audience) -> {
                if (audience instanceof final Player p) {
                    FoliaScheduler.runEntity(p, () -> {
                        if (!p.isOnline()) return;
                        if (!active.isStillHere()) {
                            onReturn.run();
                            return;
                        }
                        openInteractionMenu(p, active, active.isMount(), false, onReturn);
                    });
                }
            }, opts));
            buttons.add(btn.build());
        }
    }

    private static ActionButton buildPetCardButton(@NotNull final Pet pet,
                                                   @Nullable final Pet activeInstance,
                                                   final boolean viewingSelf,
                                                   final int btnWidth,
                                                   @NotNull final ClickCallback.Options opts,
                                                   @NotNull final Runnable onReturn) {
        final ItemStack displayStack = safeBuildPetItem(pet);
        Component label = extractPetDisplayName(pet);

        if (activeInstance != null && activeInstance.isStillHere()) {
            label = Component.text("● ", COLOR_GREEN).append(label);
        } else if (pet.getPetStats() != null && pet.getPetStats().isRespawnTimerRunning()) {
            label = Component.text("✕ ", COLOR_RED).append(label);
        } else if (pet.getPetStats() != null && pet.getPetStats().isRevokeTimerRunning()) {
            label = Component.text("⏳ ", COLOR_AMBER).append(label);
        }

        final Component tooltip = extractItemTooltip(displayStack);
        final ActionButton.Builder btn = ActionButton.builder(label).width(btnWidth);
        if (tooltip != null) btn.tooltip(tooltip);

        btn.action(DialogAction.customClick((view, audience) -> {
            if (!(audience instanceof final Player p)) return;
            FoliaScheduler.runEntity(p, () -> {
                if (!p.isOnline()) return;
                if (viewingSelf && activeInstance != null && activeInstance.isStillHere()
                        && activeInstance.getTamingProgress() >= 1) {
                    openInteractionMenu(p, activeInstance, activeInstance.isMount(), false, onReturn);
                    return;
                }
                p.closeDialog();
                final Pet template = Pet.getFromId(pet.getId());
                if (template != null) {
                    template.spawnWithMessage(p);
                }
            });
        }, opts));
        return btn.build();
    }

    private static List<DialogBody> buildInteractionHeader(@NotNull final Pet pet,
                                                           @NotNull final Component petName) {
        final List<Component> lines = new ArrayList<>();
        lines.add(petName);

        final String curName = pet.getCurrentName();
        if (curName != null
                && !curName.isBlank()
                && !curName.equalsIgnoreCase(Language.TAG_TO_REMOVE_NAME.getMessage())
                && GlobalConfig.getInstance().isNameable()) {
            lines.add(Language.NICKNAME.getComponentFormatted(new FormatArg("%nickname%", curName)));
        }

        final PetSkin activeSkin = pet.getActiveSkin();
        if (activeSkin != null) {
            final Component skinName = extractItemNameOrDefault(
                    activeSkin.getIcon(), Component.text(activeSkin.getMythicMobId(), COLOR_GOLD));
            lines.add(Language.SKINS_ITEM_NAME.getComponent()
                    .append(Component.text(": ", COLOR_DIM))
                    .append(skinName));
        }

        final PetStats stats = pet.getPetStats();
        if (stats != null && stats.getCurrentLevel() != null) {
            final PetLevel level = stats.getCurrentLevel();
            final PetLevel nextLevel = stats.getNextLevel();
            final int hp = (int) Math.round(stats.getCurrentHealth());
            final int maxHp = (int) Math.round(level.getMaxHealth());

            Component statsLine = Language.DIALOG_STATS_FORMAT.getComponentFormatted(
                    new FormatArg("%levelname%", level.getLevelName()),
                    new FormatArg("%health%", Integer.toString(hp)),
                    new FormatArg("%maxhealth%", Integer.toString(maxHp)));

            if (nextLevel != null && !nextLevel.equals(level)) {
                statsLine = statsLine.append(Language.DIALOG_STATS_XP_SUFFIX.getComponentFormatted(
                        new FormatArg("%experience%", Integer.toString((int) stats.getExperience())),
                        new FormatArg("%threshold%", Integer.toString((int) nextLevel.getExpThreshold()))));
            }
            lines.add(statsLine);
        }

        Component summary = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) summary = summary.append(Component.newline());
            summary = summary.append(lines.get(i));
        }

        final ItemStack infoStack = safeBuildPetItem(pet);
        if (infoStack != null && !infoStack.getType().isAir()) {
            final ItemDialogBody itemBody = DialogBody.item(infoStack.asOne())
                    .width(16)
                    .height(16)
                    .showDecorations(false)
                    .showTooltip(true)
                    .description(DialogBody.plainMessage(summary, 240))
                    .build();
            return List.of(itemBody);
        }
        return List.of(DialogBody.plainMessage(summary, 280));
    }

    private static void addPaginationButtons(@NotNull final List<ActionButton> buttons,
                                             final int page,
                                             final int maxPages,
                                             final int btnWidth,
                                             @NotNull final ClickCallback.Options opts,
                                             @NotNull final PageNavigator navigator) {
        if (page > 0) {
            final int prevPage = page - 1;
            buttons.add(ActionButton.builder(Language.DIALOG_PREV_PAGE.getComponent())
                    .width(btnWidth)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (p.isOnline()) navigator.navigate(p, prevPage);
                            });
                        }
                    }, opts))
                    .build());
        }
        if (page < maxPages - 1) {
            final int nextPage = page + 1;
            buttons.add(ActionButton.builder(Language.DIALOG_NEXT_PAGE.getComponent())
                    .width(btnWidth)
                    .action(DialogAction.customClick((view, audience) -> {
                        if (audience instanceof final Player p) {
                            FoliaScheduler.runEntity(p, () -> {
                                if (p.isOnline()) navigator.navigate(p, nextPage);
                            });
                        }
                    }, opts))
                    .build());
        }
    }

    private static DialogBase buildBase(@NotNull final Component title,
                                        @NotNull final List<DialogBody> bodies,
                                        @NotNull final List<DialogInput> inputs) {
        return DialogBase.builder(title)
                .canCloseWithEscape(true)
                .pause(false)
                .afterAction(DialogBase.DialogAfterAction.NONE)
                .body(bodies)
                .inputs(inputs)
                .build();
    }

    private static Dialog createMultiOrNotice(@NotNull final DialogBase base,
                                              @NotNull final List<ActionButton> buttons,
                                              @NotNull final ActionButton exitBtn,
                                              final int columns) {
        if (buttons.isEmpty()) {
            return Dialog.create(b -> b.empty().base(base).type(DialogType.notice(exitBtn)));
        }
        final int safeCols = Math.max(1, columns);
        return Dialog.create(b -> b.empty().base(base).type(DialogType.multiAction(buttons, exitBtn, safeCols)));
    }

    private static ActionButton buildCloseButton(@NotNull final ClickCallback.Options opts) {
        return buildCloseButton(Language.DIALOG_CLOSE_BUTTON.getComponent(), opts);
    }

    private static ActionButton buildCloseButton(@NotNull final Component label,
                                                 @NotNull final ClickCallback.Options opts) {
        return ActionButton.builder(label)
                .width(EXIT_BUTTON_WIDTH)
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof final Player p) {
                        FoliaScheduler.runEntity(p, () -> {
                            if (p.isOnline()) p.closeDialog();
                        });
                    } else {
                        audience.closeDialog();
                    }
                }, opts))
                .build();
    }

    private static ActionButton buildBackButton(@NotNull final ClickCallback.Options opts,
                                                @NotNull final java.util.function.Consumer<Player> onBack) {
        return ActionButton.builder(Language.DIALOG_BACK_BUTTON.getComponent())
                .width(EXIT_BUTTON_WIDTH)
                .action(DialogAction.customClick((view, audience) -> {
                    if (audience instanceof final Player p) {
                        FoliaScheduler.runEntity(p, () -> {
                            if (p.isOnline()) onBack.accept(p);
                        });
                    }
                }, opts))
                .build();
    }

    private static void showDialogSafely(@NotNull final Player player,
                                         @NotNull final Dialog dialog,
                                         @Nullable final Runnable fallback) {
        final Runnable show = () -> {
            if (!player.isOnline()) return;
            try {
                player.showDialog(dialog);
            } catch (final Throwable ex) {
                MCPets.getLog().log(Level.WARNING, "Failed to open Dialog menu for " + player.getName() + ", falling back to chest GUI", ex);
                if (fallback != null) {
                    fallback.run();
                }
            }
        };

        if (Bukkit.isOwnedByCurrentRegion(player)) {
            show.run();
        } else {
            FoliaScheduler.runEntity(player, show);
        }
    }

    private static void openChestInteractionFallback(@NotNull final Player viewer,
                                                     @NotNull final Pet pet,
                                                     final boolean isMount,
                                                     final boolean commandMode) {
        if (commandMode) {
            fr.nocsy.mcpets.commands.mcpets.ArgumentMenu.openChestCommandMenu(viewer, pet, isMount);
        } else if (isMount) {
            new MountInteractionMenu(pet, pet.getOwner() != null ? pet.getOwner() : viewer.getUniqueId())
                    .openChestInventory(viewer);
        } else {
            new PetInteractionMenu(pet, pet.getOwner() != null ? pet.getOwner() : viewer.getUniqueId())
                    .openChestInventory(viewer);
        }
    }

    private static ClickCallback.Options callbackOptions() {
        return ClickCallback.Options.builder()
                .uses(ClickCallback.UNLIMITED_USES)
                .lifetime(CALLBACK_LIFETIME)
                .build();
    }

    private static int buttonWidthForColumns(final int columns) {
        return switch (columns) {
            case 1 -> 220;
            case 3 -> 106;
            case 4 -> 88;
            default -> 140;
        };
    }

    private static Component appendPageSuffix(@NotNull final Component title, final int page, final int maxPages) {
        if (maxPages <= 1) return title;
        return title.append(Component.text(" (" + (page + 1) + "/" + maxPages + ")", COLOR_MUTED));
    }

    private static Map<String, Pet> indexActivePets(@NotNull final Player player) {
        final Map<String, Pet> map = new LinkedHashMap<>();
        for (final Pet active : Pet.getActivePetsForOwner(player.getUniqueId())) {
            if (active.isStillHere()) {
                map.putIfAbsent(active.getId(), active);
            }
        }
        return map;
    }

    private static @Nullable ItemStack safeBuildPetItem(@NotNull final Pet pet) {
        final ItemStack baseIcon = pet.getIcon();
        if (baseIcon == null || baseIcon.getType().isAir()) return null;
        return pet.buildItem(baseIcon, true);
    }

    private static Component extractPetDisplayName(@NotNull final Pet pet) {
        return extractItemNameOrDefault(pet.getIcon(), Component.text(pet.getId(), NamedTextColor.WHITE));
    }

    private static Component extractCategoryLabel(@NotNull final Category category) {
        if (category.getIcon() != null && category.getIcon().hasItemMeta()) {
            final Component display = category.getIcon().getItemMeta().displayName();
            if (display != null && !PlainTextComponentSerializer.plainText().serialize(display).isBlank()) {
                return display.decoration(TextDecoration.ITALIC, false);
            }
        }
        final String fallback = category.getIconName() != null && !category.getIconName().isBlank()
                ? category.getIconName()
                : category.getDisplayName();
        return sanitizeDarkString(fallback != null ? fallback : category.getId());
    }

    private static Component extractItemNameOrDefault(@Nullable final ItemStack item,
                                                      @NotNull final Component fallback) {
        if (item != null && item.hasItemMeta()) {
            final Component display = item.getItemMeta().displayName();
            if (display != null && !PlainTextComponentSerializer.plainText().serialize(display).isBlank()) {
                return display.decoration(TextDecoration.ITALIC, false);
            }
        }
        return fallback;
    }

    private static @Nullable Component extractItemTooltip(@Nullable final ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        final ItemMeta meta = item.getItemMeta();
        final List<Component> lore = meta.lore();
        if (lore == null || lore.isEmpty()) return null;

        Component result = Component.empty();
        boolean first = true;
        final Component display = meta.displayName();
        if (display != null && !PlainTextComponentSerializer.plainText().serialize(display).isBlank()) {
            result = display.decoration(TextDecoration.ITALIC, false);
            first = false;
        }
        for (final Component line : lore) {
            if (!first) result = result.append(Component.newline());
            result = result.append(line.decoration(TextDecoration.ITALIC, false));
            first = false;
        }
        return result;
    }

    /**
     * Legacy chest GUI titles often use §0 (black) for light-gray inventory headers.
     * Lift pure black codes so titles remain crisp on dark native Dialog backgrounds.
     */
    private static Component sanitizeDarkString(@Nullable final String raw) {
        if (raw == null || raw.isBlank()) return Component.empty();
        final String lifted = raw.replace("§0", "§f").replace("&0", "&f");
        return Utils.toComponent(lifted);
    }

    private record CategoryEntry(Category category, int ownedCount) {
    }

    @FunctionalInterface
    private interface PageNavigator {
        void navigate(Player player, int page);
    }
}
