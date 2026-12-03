package fr.nocsy.mcpets.data.flags;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.utils.FoliaScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.UUID;

public class DismountFlyPetFlag extends AbstractFlag implements StoppableFlag {

    private volatile ScheduledTask task;

    public static String NAME = "mcpets-dismount-flying";

    public DismountFlyPetFlag(final MCPets instance) {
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
        else {
            MCPets.getLog().info("Starting flag " + getFlagName() + ".");
        }

        task = FoliaScheduler.runGlobalTimer(() -> {
            if (MCPets.getMythicMobs() == null)
                return;

            for (final UUID owner : new ArrayList<>(Pet.getActivePets().keySet())) {
                final Player p = Bukkit.getPlayer(owner);
                if (p == null || !p.isOnline()) continue;

                FoliaScheduler.runEntity(p, () -> {
                    if (!p.isOnline()) return;
                    for (final Pet pet : new ArrayList<>(Pet.getActivePetsForOwner(owner))) {
                        if (!pet.isMountable())
                            continue;

                        if (!MCPets.getModeler().isFlyingMount(pet, owner))
                            continue;

                        if (!pet.hasMount(p))
                            continue;

                        if (testState(p.getLocation())) {
                            pet.dismount(p);
                            Language.NOT_MOUNTABLE_HERE.sendMessage(p);
                        }
                    }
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
