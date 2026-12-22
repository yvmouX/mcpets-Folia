package fr.nocsy.mcpets.commands.mcpets;

import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.commands.AArgument;
import fr.nocsy.mcpets.data.CategoryType;
import fr.nocsy.mcpets.data.chest.PetChestSupport;
import fr.nocsy.mcpets.data.config.FormatArg;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.inventories.CategoriesMenu;
import fr.nocsy.mcpets.utils.FoliaScheduler;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Argument to filter the categories menu by only showing mounts
 */
public class ArgumentMounts extends AArgument {

    public ArgumentMounts(CommandSender sender, String[] args) {
        super("mounts", new int[]{1, 2}, sender, args, "/mcpets mounts [玩家]");
    }

    @Override
    public boolean additionalConditions() {
        if (sender instanceof Player) {
            return sender.hasPermission(PPermission.USE.getPermission());
        }
        return sender.hasPermission(PPermission.ADMIN.getPermission());
    }

    @Override
    public void commandEffect() {
        if (args.length == 1) {
            if (sender instanceof Player p) {
                if (!PetChestSupport.openMounts(p, p, 0)) {
                    CategoriesMenu.openFiltered(p, CategoryType.MOUNT);
                }
            } else {
                sender.sendMessage("§c参数不足，用法：§e/mcpets mounts <玩家>");
            }
            return;
        }

        if (args.length == 2 && sender.hasPermission(PPermission.ADMIN.getPermission())) {
            final String playerName = args[1];
            final Player target = Bukkit.getPlayer(playerName);
            if (target == null) {
                Language.PLAYER_NOT_CONNECTED.sendMessageFormatted(sender, new FormatArg("%player%", playerName));
                return;
            }
            FoliaScheduler.runEntity(target, () -> {
                if (target.isOnline()) {
                    if (!PetChestSupport.openMounts(target, target, 0)) {
                        CategoriesMenu.openFiltered(target, CategoryType.MOUNT);
                    }
                }
            });
        } else {
            Language.NO_PERM.sendMessage(sender);
        }
    }
}
