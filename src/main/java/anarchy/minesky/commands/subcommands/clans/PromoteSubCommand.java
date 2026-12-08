package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

import static anarchy.minesky.commands.ClanCommand.sendError;
import static anarchy.minesky.commands.ClanCommand.sendSuccess;

public class PromoteSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "promover";
    }

    @Override
    public String getDescription() {
        return "Promove o cargo de um membro do seu clã";
    }

    @Override
    public String getUsage() {
        return "/clan promover <membro> <cargo>";
    }

    @Override
    public List<String> getAliases() {
        return List.of("promote");
    }

    @Override
    public boolean getAdminCommand() {
        return false;
    }

    @Override
    public void perform(Player player, String[] args) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());
        if (clan == null) {
            sendError(player, ClanMessages.ERR_NOT_IN_CLAN);
            return;
        }

        ClanRoles playerRole = clan.getRole(player.getUniqueId());

        if (!ClanRoles.isLeadership(playerRole)) {
            sendError(player, ClanMessages.ERR_CAPTAINS_PROMOTE);
            return;
        }

        if (args.length < 3) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return;
        }

        OfflinePlayer target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            target = Bukkit.getOfflinePlayer(args[1]);
        }

        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_PLAYER_NOT_FOUND, "player", args[1]));
            return;
        }

        UUID targetUUID = target.getUniqueId();

        if (targetUUID.equals(player.getUniqueId())) {
            sendError(player, ClanMessages.ERR_CANNOT_PROMOTE_SELF);
            return;
        }

        if (!clan.getMembers().containsKey(targetUUID)) {
            sendError(player, ClanMessages.ERR_TARGET_NOT_IN_CLAN);
            return;
        }

        ClanRoles targetRole = clan.getRole(targetUUID);

        ClanRoles newRole = ClanRoles.getRole(args[2]);
        if (newRole == null || newRole == ClanRoles.LEADER) {
            sendError(player, ClanMessages.ERR_ROLE_INVALID);
            return;
        }

        if (targetRole == newRole) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_ROLE_ALREADY, "role", newRole.getLabel()));
            return;
        }

        if (!ClanRoles.canPromoteTo(playerRole, targetRole, newRole)) {
            sendError(player, ClanMessages.ERR_PROMOTE_PERMISSION);
            return;
        }

        clan.getMemberData(targetUUID).setRole(newRole);
        ClanHandler.saveClan(clan);

        String targetName = target.getName() != null ? target.getName() : args[1];
        String roleLabel = newRole.getLabel();

        AnarchyClans.l.info("[CLÃS] " + player.getName() + " promoveu " + targetName + " para " + roleLabel + " no clã " + clan.getName());
        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_PROMOTED,
                "player", targetName, "role", roleLabel, "actor", player.getName()));
        sendSuccess(player, ClanMessages.format(ClanMessages.OK_PROMOTED_TARGET, "player", targetName, "role", roleLabel));

        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.OK_PROMOTED_YOU, "role", roleLabel));
            UiSoundsAPI.success(targetOnline);
        }
    }
}