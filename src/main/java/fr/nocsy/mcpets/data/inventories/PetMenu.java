package fr.nocsy.mcpets.data.inventories;

import java.util.UUID;
import java.util.List;
import java.util.ArrayList;

import lombok.Getter;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.Items;
import fr.nocsy.mcpets.data.Category;
import fr.nocsy.mcpets.data.chest.PetChestSupport;
import fr.nocsy.mcpets.data.dialogs.DialogSupport;
import fr.nocsy.mcpets.data.dialogs.PetDialogManager;
import fr.nocsy.mcpets.data.sql.PlayerData;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.utils.MenuPaginationHelper;
import fr.nocsy.mcpets.utils.MenuPaginationHelper.PaginationConfig;
import org.bukkit.Bukkit;

public class PetMenu {

    @Getter
    private static final String title = Language.INVENTORY_PETS_MENU.getMessage();

    @Getter
    private final Inventory inventory;

    @Getter
    private final UUID owner;

    @Getter
    private final int page;

    public PetMenu(final Player p, final int page) {
        this.page = page;
        // Load the data from the player
        // Mainly for the pet stats
        PlayerData.get(p.getUniqueId());
        owner = p.getUniqueId();

        final List<Pet> availablePets = Pet.getAvailablePets(p);

        PaginationConfig config = MenuPaginationHelper.calculatePagination(page, availablePets.size());
        
        final List<Pet> selectedPets = new ArrayList<>();
        for (int i = config.startIndex(); i < config.startIndex() + config.itemsToShow() && i < availablePets.size(); i++) {
            selectedPets.add(availablePets.get(i));
        }

        inventory = new PetInventoryHolder(config.invSize(), title, PetInventoryHolder.Type.PET_MENU).getInventory();
        int slot = config.startSlot();
        for (final Pet pet : selectedPets) {
            inventory.setItem(slot++, pet.buildItem(pet.getIcon(), true));
        }

        int maxPages = MenuPaginationHelper.calculateMaxPages(availablePets.size());

        if (config.needsPreviousButton()) {
            inventory.setItem(0, Items.previousPage(page, p, maxPages));
        }

        if (config.needsNextButton()) {
            inventory.setItem(config.invSize() - 1, Items.nextPage(page, p, maxPages));
        }
    }

    public void open(final Player p) {
        final Player target = Bukkit.getPlayer(owner);
        final Player effectiveTarget = target != null ? target : p;
        if (PetChestSupport.openPets(p, effectiveTarget, null, page)) {
            return;
        }
        if (DialogSupport.shouldUseDialog(p)) {
            PetDialogManager.openPetMenu(p, effectiveTarget, page);
            return;
        }
        openChestInventory(p);
    }

    public void openChestInventory(final Player p) {
        if (p.getUniqueId().equals(owner) && !Category.getCategories(fr.nocsy.mcpets.data.CategoryType.PET).isEmpty()) {
            CategoriesMenu.openFilteredInventory(p, fr.nocsy.mcpets.data.CategoryType.PET, 0);
            return;
        }
        p.openInventory(inventory);
    }

}
