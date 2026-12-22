package fr.nocsy.mcpets.data.chest;

import fr.nocsy.mcpets.data.Category;
import fr.nocsy.mcpets.data.CategoryType;
import fr.nocsy.mcpets.data.Pet;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Runtime-isolated contract between {@link PetChestSupport} (zero YLib bytecode references)
 * and {@link PetChestManager} (backed by YLib 2.0 Menu v2).
 */
interface PetChestBridge {

    void registerAll();

    void reload();

    void shutdown();

    void clearPlayer(@Nullable UUID playerId);

    boolean isBedrock(@NotNull Player viewer);

    boolean openPets(@NotNull Player viewer,
                     @NotNull Player targetOwner,
                     @Nullable Category filterCategory,
                     int page);

    boolean openMounts(@NotNull Player viewer,
                       @NotNull Player targetOwner,
                       int page);

    boolean openCategories(@NotNull Player viewer,
                           @Nullable CategoryType filterType,
                           int page);

    boolean openInteraction(@NotNull Player viewer,
                            @NotNull Pet pet,
                            boolean isMount,
                            boolean commandMode);

    boolean openSkins(@NotNull Player viewer,
                      @NotNull Pet pet,
                      int page);
}
