package fr.nocsy.mcpets.modeler;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.modeler.bone.AbstractNameTag;
import fr.nocsy.mcpets.modeler.bone.BetterModelNameTag;
import fr.nocsy.mcpets.modeler.listeners.BetterModelListeners;
import fr.nocsy.mcpets.utils.debug.Debugger;
import kr.toxicity.model.api.BetterModel;
import kr.toxicity.model.api.bone.BoneTags;
import kr.toxicity.model.api.bone.RenderedBone;
import kr.toxicity.model.api.bukkit.platform.BukkitAdapter;
import kr.toxicity.model.api.bukkit.platform.BukkitEntity;
import kr.toxicity.model.api.mount.MountController;
import kr.toxicity.model.api.mount.MountControllers;
import kr.toxicity.model.api.nms.HitBox;
import kr.toxicity.model.api.tracker.EntityTracker;
import kr.toxicity.model.api.tracker.EntityTrackerRegistry;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.UUID;

public class BetterModelModeler implements AbstractModeler {

    private BetterModelListeners listeners;

    /**
     * Finds or lazily creates a mountable HitBox from the registry's trackers.
     * Prioritizes driver seats ({@link BoneTags#SEAT}) over generic mountable hitboxes.
     */
    private HitBox findOrCreateMountableHitBox(EntityTrackerRegistry registry) {
        HitBox fallback = null;
        for (EntityTracker tracker : registry.trackers()) {
            for (RenderedBone bone : tracker.bones()) {
                HitBox hb = bone.getHitBox();
                if (hb == null) continue;

                boolean isDriverSeat = bone.name().tagged(BoneTags.SEAT) || hb.mountController().canControl();
                if (isDriverSeat) {
                    if (!hb.hasMountDriver()) return hb;
                    if (fallback == null) fallback = hb;
                } else if (fallback == null && (hb.mountController().canMount() || bone.getGroup().getMountController().canMount())) {
                    fallback = hb;
                }
            }
        }
        if (fallback != null) {
            return fallback;
        }

        // Lazily create a HitBox for seat bones whose HitBox has not been spawned yet
        for (EntityTracker tracker : registry.trackers()) {
            HitBox created = tracker.hitbox(null, bone ->
                    bone.name().tagged(BoneTags.SEAT) || bone.getGroup().getMountController().canMount()
            );
            if (created != null) {
                return created;
            }
        }
        return null;
    }

    @Override
    public boolean mountDriver(UUID petUUID, Entity rider, String mountType) {
        EntityTrackerRegistry registry = BetterModel.registryOrNull(petUUID);

        if (rider.getVehicle() != null) {
            rider.getVehicle().removePassenger(rider);
        }

        if (registry != null) {
            HitBox hitBox = findOrCreateMountableHitBox(registry);
            if (hitBox != null) {
                if (hitBox.hasMountDriver()) {
                    hitBox.dismountAll();
                }

                MountController controller = resolveMountController(mountType);
                hitBox.mountController(controller);
                hitBox.mount(BukkitAdapter.adapt(rider));
                Debugger.send("§a[BetterModel] Mounted " + rider.getName()
                        + " on pet " + petUUID + " via HitBox (mountType: " + mountType + ")");
                return true;
            }
        }

        // Fallback to vanilla passengers if no BetterModel HitBox is available
        Entity petEntity = Bukkit.getEntity(petUUID);
        if (petEntity == null)
            return false;
        petEntity.addPassenger(rider);
        Debugger.send("§e[BetterModel] Mounted " + rider.getName()
                + " on pet " + petUUID + " via vanilla fallback (no HitBox found)");
        return true;
    }

    @Override
    public boolean hasMount(UUID petUUID, Entity rider) {
        if (rider == null) return false;
        EntityTrackerRegistry registry = BetterModel.registryOrNull(petUUID);
        if (registry != null && registry.mountedHitBox().containsKey(rider.getUniqueId())) {
            return true;
        }
        // Fallback to vanilla check
        Entity petEntity = Bukkit.getEntity(petUUID);
        if (petEntity == null)
            return false;
        return petEntity.getPassengers().contains(rider);
    }

    @Override
    public void dismountRider(UUID petUUID, Entity rider) {
        if (rider == null) return;
        EntityTrackerRegistry registry = BetterModel.registryOrNull(petUUID);
        if (registry != null) {
            EntityTrackerRegistry.MountedHitBox mounted = registry.mountedHitBox().get(rider.getUniqueId());
            if (mounted != null) {
                mounted.dismount();
                Debugger.send("§a[BetterModel] Dismounted " + rider.getName()
                        + " from pet " + petUUID + " via HitBox");
                return;
            }
        }
        // Fallback to vanilla
        Entity petEntity = Bukkit.getEntity(petUUID);
        if (petEntity == null)
            return;
        petEntity.removePassenger(rider);
    }

    @Override
    public void dismountAll(UUID petUUID) {
        EntityTrackerRegistry registry = BetterModel.registryOrNull(petUUID);
        if (registry != null && registry.hasPassenger()) {
            for (EntityTrackerRegistry.MountedHitBox mounted : new ArrayList<>(registry.mountedHitBox().values())) {
                mounted.dismountAll();
            }
            Debugger.send("§a[BetterModel] Dismounted all riders from pet " + petUUID);
            return;
        }
        // Fallback to vanilla
        Entity petEntity = Bukkit.getEntity(petUUID);
        if (petEntity == null)
            return;
        petEntity.eject();
    }

    @Override
    public void removeModel(UUID petUUID) {
        EntityTrackerRegistry registry = BetterModel.registryOrNull(petUUID);
        if (registry == null || registry.isClosed())
            return;
        registry.close();
        Debugger.send("§a[BetterModel] Removed model for pet " + petUUID);
    }

    @Override
    public AbstractNameTag getNameTag(UUID petUUID) {
        EntityTrackerRegistry registry = BetterModel.registryOrNull(petUUID);
        if (registry == null)
            return null;

        // First look for a bone specifically named "name" (e.g. tag_name / mtag_name / ptag_name)
        for (EntityTracker tracker : registry.trackers()) {
            RenderedBone bone = tracker.bone("name");
            if (bone != null && bone.getNametag() != null) {
                return new BetterModelNameTag(bone.getNametag());
            }
        }

        // Fallback: match any bone carrying a BetterModel nametag (tag_*, mtag_*, ptag_*)
        for (EntityTracker tracker : registry.trackers()) {
            for (RenderedBone bone : tracker.bones()) {
                if (bone.getNametag() != null) {
                    return new BetterModelNameTag(bone.getNametag());
                }
            }
        }

        Debugger.send("§e[BetterModel] No nametag bone found for pet " + petUUID);
        return null;
    }

    @Override
    public boolean supportsMount(String mountType) {
        return mountType != null && !mountType.isEmpty();
    }

    @Override
    public void handleVanillaDismount(UUID petUUID, Entity rider) {
        // BetterModel's DismountModelEvent handles despawnOnDismount via BetterModelListeners.onDismount().
    }

    @Override
    public boolean isFlyingMount(Pet pet, UUID owner) {
        if (pet.getActiveMob() == null || pet.getActiveMob().getEntity() == null)
            return false;

        UUID uuid = pet.getActiveMob().getEntity().getUniqueId();
        EntityTrackerRegistry registry = BetterModel.registryOrNull(uuid);
        if (registry == null || !registry.hasPassenger())
            return false;

        if (owner != null) {
            EntityTrackerRegistry.MountedHitBox mounted = registry.mountedHitBox().get(owner);
            if (mounted != null && mounted.hitBox().mountController() != null) {
                return mounted.hitBox().mountController().canFly();
            }
        }

        String mountType = pet.getMountType();
        return mountType != null && mountType.toUpperCase().contains("FLY");
    }

    @Override
    public Entity resolveSourceEntity(Entity entity) {
        if (entity instanceof HitBox hitBox && hitBox.source() instanceof BukkitEntity bukkitEntity) {
            return bukkitEntity.source();
        }
        return entity;
    }

    @Override
    public void registerListeners(JavaPlugin plugin) {
        listeners = new BetterModelListeners();
        listeners.register(plugin);
    }

    @Override
    public void unregisterListeners() {
        if (listeners != null) {
            listeners.unregister();
            listeners = null;
        }
    }

    /**
     * Resolves a BetterModel {@link MountController} from the pet mount type string.
     * Supports ModelEngine/BetterModel mount names such as walking, flying, force_walking, force_flying.
     */
    private static MountController resolveMountController(String mountType) {
        String upper = mountType == null ? "" : mountType.toUpperCase();
        MountControllers base = upper.contains("FLY") ? MountControllers.FLY : MountControllers.WALK;
        boolean canDismountBySelf = !upper.contains("FORCE");
        return base.modifier()
                .canMount(true)
                .canControl(true)
                .canDismountBySelf(canDismountBySelf)
                .canBeDamagedByRider(false)
                .build();
    }
}
