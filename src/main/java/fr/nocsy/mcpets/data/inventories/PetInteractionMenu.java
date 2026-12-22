package fr.nocsy.mcpets.data.inventories;

import java.util.UUID;

import lombok.Getter;

import org.jetbrains.annotations.NotNull;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.Items;
import fr.nocsy.mcpets.data.chest.PetChestSupport;
import fr.nocsy.mcpets.data.dialogs.DialogSupport;
import fr.nocsy.mcpets.data.dialogs.PetDialogManager;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.config.GlobalConfig;

public class PetInteractionMenu {

    @Getter
    private static final String title = Language.INVENTORY_PETS_MENU_INTERACTIONS.getMessage();

    @Getter
    private final Inventory inventory;

    private final Pet pet;

    public PetInteractionMenu(@NotNull final Pet pet, final UUID owner) {
        // If the taming is incomplete then there is no pet menu available
        if (pet.getTamingProgress() < 1) {
            this.pet = null;
            inventory = null;
            return;
        }
        this.pet = pet;
        pet.setOwner(owner);
        inventory = new PetInventoryHolder(9, title, PetInventoryHolder.Type.PET_INTERACTION_MENU).getInventory();

        if (GlobalConfig.getInstance().isActivateBackMenuIcon())
            inventory.setItem(0, Items.PETMENU.getItem());
        if (pet.hasSkins())
            inventory.setItem(2, Items.SKINS.getItem());
        if (GlobalConfig.getInstance().isNameable())
            inventory.setItem(3, Items.RENAME.getItem());
        if (GlobalConfig.getInstance().isMountable() && pet.isMountable())
            inventory.setItem(5, Items.MOUNT.getItem());
        if (GlobalConfig.getInstance().isCarryable() && pet.isCarryable()) {
            final org.bukkit.entity.Player viewer = owner != null ? org.bukkit.Bukkit.getPlayer(owner) : null;
            final int carrySlot = (GlobalConfig.getInstance().isMountable() && pet.isMountable()) ? 1 : 5;
            inventory.setItem(carrySlot, Items.carry(pet, viewer));
        }
        if (!pet.getSignals().isEmpty() && pet.isEnableSignalStickFromMenu())
            inventory.setItem(6, pet.getSignalStick());
        if (pet.getInventorySize() > 0)
            inventory.setItem(7, Items.INVENTORY.getItem());
        inventory.setItem(4, pet.buildItem(Items.petInfo(pet), true));
    }

    public void open(final Player p) {
        if (pet != null && PetChestSupport.openInteraction(p, pet, false, false)) {
            return;
        }
        if (pet != null && DialogSupport.shouldUseDialog(p)) {
            PetDialogManager.openInteractionMenu(p, pet, false, false);
            return;
        }
        openChestInventory(p);
    }

    public void openChestInventory(final Player p) {
        if (inventory != null) p.openInventory(inventory);
    }

}
