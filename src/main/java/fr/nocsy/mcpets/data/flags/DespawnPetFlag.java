package fr.nocsy.mcpets.data.flags;

import java.util.UUID;
import java.util.ArrayList;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.PetDespawnReason;
import fr.nocsy.mcpets.utils.FoliaScheduler;

public class DespawnPetFlag extends AbstractFlag implements StoppableFlag {

    private volatile ScheduledTask task;

    public static String NAME = "mcpets-despawn";

    public DespawnPetFlag(final MCPets instance) {
        super(NAME, false, instance);
    }

    @Override
    public void register() {
        super.register();
    }

    @Override
    public void launch() {
        if (getFlag() == null) {
            MCPets.getLog().warning("Flag " + getFlagName() + " couldn't not be launched as it's null. Please contact Nocsy.");
            return;
        }

        MCPets.getLog().info("Starting flag " + getFlagName() + ".");

        task = FoliaScheduler.runGlobalTimer(() -> {
            if (MCPets.getMythicMobs() == null) return;

            for (UUID owner : new ArrayList<>(Pet.getActivePets().keySet())) {
                final Player pl = Bukkit.getPlayer(owner);
                if (pl == null || !pl.isOnline()) continue;

                FoliaScheduler.runEntity(pl, () -> {
                    if (!pl.isOnline() || !testState(pl.getLocation())) return;

                    final var pets = new ArrayList<>(Pet.getActivePetsForOwner(owner));
                    if (pets.isEmpty()) return;

                    for (Pet pet : pets) {
                        pet.despawn(PetDespawnReason.TELEPORT);
                    }

                    Language.CANT_FOLLOW_HERE.sendMessage(pl);
                });
            }
        }, 1L, 20L);
    }

    @Override
    public void stop() {
        final ScheduledTask current = task;
        task = null;
        if (current != null) {
            current.cancel();
        }
    }

}
