package fr.nocsy.mcpets.modeler.listeners;

import fr.nocsy.mcpets.MCPets;
import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.PetDespawnReason;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.flags.DismountPetFlag;
import fr.nocsy.mcpets.data.flags.FlagsManager;
import fr.nocsy.mcpets.utils.FoliaScheduler;
import fr.nocsy.mcpets.utils.debug.Debugger;
import kr.toxicity.model.api.bukkit.BetterModelBukkit;
import kr.toxicity.model.api.bukkit.entity.BaseBukkitEntity;
import kr.toxicity.model.api.bukkit.platform.BukkitEntity;
import kr.toxicity.model.api.entity.BaseEntity;
import kr.toxicity.model.api.event.DismountModelEvent;
import kr.toxicity.model.api.event.ModelEventListener;
import kr.toxicity.model.api.event.MountModelEvent;
import kr.toxicity.model.api.nms.HitBox;
import kr.toxicity.model.api.platform.PlatformEntity;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class BetterModelListeners implements Listener {

    private ModelEventListener mountListener;
    private ModelEventListener dismountListener;
    private boolean bukkitRegistered = false;

    public void register(JavaPlugin plugin) {
        mountListener = BetterModelBukkit.platform().eventBus().subscribe(
                plugin,
                MountModelEvent.class,
                this::onMount
        );

        dismountListener = BetterModelBukkit.platform().eventBus().subscribe(
                plugin,
                DismountModelEvent.class,
                this::onDismount
        );

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        bukkitRegistered = true;
    }

    public void unregister() {
        if (mountListener != null) {
            mountListener.unregister();
            mountListener = null;
        }
        if (dismountListener != null) {
            dismountListener.unregister();
            dismountListener = null;
        }
        if (bukkitRegistered) {
            HandlerList.unregisterAll(this);
            bukkitRegistered = false;
        }
    }

    /**
     * BetterModel's EntityManager listens to PlayerInteractEntityEvent at MONITOR priority
     * on HitBox entities: if the event is not cancelled, it immediately auto-mounts the player
     * (bypassing MCPets' RightClickToOpenMenu, FastMount, Mountable, PetFood, permission, and
     * WorldGuard checks), then resets {@code isCancelled = false} so NMS forwards the click to
     * the base entity.
     *
     * Cancelling here when the player is not already mounted on this pet suppresses BetterModel's
     * auto-mount while preserving BetterModel's forwarding to the base pet entity for MCPets.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onHitBoxInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof HitBox hitBox))
            return;

        Entity baseEntity = unwrapPlatformEntity(hitBox.source());
        Pet pet = Pet.getFromEntity(baseEntity);
        if (pet == null)
            return;

        Player player = event.getPlayer();
        // Allow right-click dismount when already riding this pet (important for flying mounts)
        if (pet.hasMount(player)) {
            return;
        }

        event.setCancelled(true);
    }

    private void onMount(MountModelEvent event) {
        if (event.entity() == null || event.tracker() == null)
            return;

        Entity mountEntity = unwrapBaseEntity(event.tracker().sourceEntity());
        Entity riderEntity = unwrapPlatformEntity(event.entity());
        if (mountEntity == null || riderEntity == null) {
            MCPets.getLog().warning("[BetterModel] Unable to resolve Bukkit entities in MountModelEvent — permission checks skipped.");
            return;
        }

        Pet pet = Pet.getFromEntity(mountEntity);
        if (pet == null)
            return;

        boolean isDriver = event.hitbox().mountController() != null
                && event.hitbox().mountController().canControl();

        // Check owner/admin permission
        if (isDriver
                && pet.getOwner() != null
                && !pet.getOwner().equals(riderEntity.getUniqueId())
                && !riderEntity.hasPermission(PPermission.ADMIN.getPermission())) {
            rejectMount(event, mountEntity);
            Debugger.send("[MountModelEvent] §c" + riderEntity.getName()
                    + " can not mount model of " + pet.getId()
                    + " as he's not the owner, nor an admin.");
            return;
        }

        // Check WorldGuard dismount flag
        if (GlobalConfig.getInstance().isWorldGuardSupport()
                && FlagsManager.getFlag(DismountPetFlag.NAME) != null
                && FlagsManager.getFlag(DismountPetFlag.NAME).testState(riderEntity.getLocation())) {
            rejectMount(event, mountEntity);
            Debugger.send("§c" + riderEntity.getName()
                    + " can not mount model of " + pet.getId()
                    + " as a region is preventing mounting.");
            Language.NOT_MOUNTABLE_HERE.sendMessage(riderEntity);
            if (pet.isDespawnOnDismount()) {
                FoliaScheduler.runEntity(mountEntity, () -> pet.despawn(PetDespawnReason.FLAG));
            }
            return;
        }

        // Check mount permission
        if (pet.getMountPermission() != null
                && !riderEntity.hasPermission(pet.getMountPermission())
                && isDriver) {
            rejectMount(event, mountEntity);
            Language.CANT_MOUNT_PET_YET.sendMessage(riderEntity);
        }
    }

    private void onDismount(DismountModelEvent event) {
        if (event.tracker() == null)
            return;

        Entity mountEntity = unwrapBaseEntity(event.tracker().sourceEntity());
        if (mountEntity == null)
            return;

        FoliaScheduler.runEntityNextTick(mountEntity, () -> {
            Pet pet = Pet.getFromEntity(mountEntity);
            if (pet != null && pet.isDespawnOnDismount()) {
                pet.despawn(PetDespawnReason.DISMOUNT);
            }
        });
    }

    /**
     * BetterModel fires MountModelEvent after addPassenger without checking isCancelled(),
     * so we both cancel the event and explicitly dismount the rider on the owning region thread.
     */
    private static void rejectMount(MountModelEvent event, Entity mountEntity) {
        event.setCancelled(true);
        FoliaScheduler.runEntity(mountEntity, () -> event.hitbox().dismount(event.entity()));
    }

    private static Entity unwrapBaseEntity(BaseEntity base) {
        if (base == null) return null;
        if (base instanceof BaseBukkitEntity bukkitBase) {
            return bukkitBase.entity();
        }
        return unwrapPlatformEntity(base.platform());
    }

    private static Entity unwrapPlatformEntity(PlatformEntity platformEntity) {
        if (platformEntity instanceof BukkitEntity bukkitEntity) {
            return bukkitEntity.source();
        }
        return null;
    }
}
