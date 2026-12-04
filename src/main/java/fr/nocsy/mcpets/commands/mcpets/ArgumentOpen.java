package fr.nocsy.mcpets.commands.mcpets;

import fr.nocsy.mcpets.PPermission;
import fr.nocsy.mcpets.commands.AArgument;
import fr.nocsy.mcpets.data.config.FormatArg;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.data.inventories.PetMenu;
import fr.nocsy.mcpets.utils.FoliaScheduler;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ArgumentOpen extends AArgument {

    public ArgumentOpen(CommandSender sender, String[] args) {
        super("open", new int[]{2, 3}, sender, args, "/mcpets open <玩家> [查看者]");
    }

    @Override
    public boolean additionalConditions() {
        return sender.hasPermission(PPermission.ADMIN.getPermission());
    }

    @Override
    public void commandEffect() {
        final String ownerName = args[1];
        final Player owner = Bukkit.getPlayer(ownerName);
        if (owner == null) {
            Language.PLAYER_NOT_CONNECTED.sendMessageFormatted(sender, new FormatArg("%player%", ownerName));
            return;
        }

        final Player viewer;
        if (args.length == 3) {
            final String viewerName = args[2];
            viewer = Bukkit.getPlayer(viewerName);
            if (viewer == null) {
                Language.PLAYER_NOT_CONNECTED.sendMessageFormatted(sender, new FormatArg("%player%", viewerName));
                return;
            }
        } else if (sender instanceof Player playerSender) {
            viewer = playerSender;
        } else {
            viewer = owner;
        }

        FoliaScheduler.runEntity(viewer, () -> {
            if (!viewer.isOnline()) return;
            PetMenu menu = new PetMenu(owner, 0);
            menu.open(viewer);
        });
    }
}
