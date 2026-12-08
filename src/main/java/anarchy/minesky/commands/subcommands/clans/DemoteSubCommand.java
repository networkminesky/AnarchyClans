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

public class DemoteSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "rebaixar";
    }

    @Override
    public String getDescription() {
        return "Rebaixa o cargo de um membro do seu clã";
    }

    @Override
    public String getUsage() {
        return "/clan rebaixar <jogador>";
    }

    @Override
    public List<String> getAliases() {
        return List.of("demote");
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

        if (!ClanRoles.isLeaders(playerRole)) {
            sendError(player, ClanMessages.ERR_LEADERS_DEMOTE);
            return;
        }

        if (args.length < 2) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        UUID targetUUID = target.getUniqueId();

        if (targetUUID.equals(player.getUniqueId())) {
            sendError(player, ClanMessages.ERR_CANNOT_DEMOTE_SELF);
            return;
        }

        if (!clan.getMembers().containsKey(targetUUID)) {
            sendError(player, ClanMessages.ERR_TARGET_NOT_IN_CLAN);
            return;
        }

        ClanRoles targetRole = clan.getRole(targetUUID);

        if (targetRole == ClanRoles.LEADER) {
            sendError(player, ClanMessages.ERR_CANNOT_DEMOTE_LEADER);
            return;
        }

        if (targetRole == ClanRoles.RECRUIT) {
            sendError(player, ClanMessages.ERR_ROLE_LOWEST);
            return;
        }

        if (!playerRole.isHigherThan(targetRole)) {
            sendError(player, ClanMessages.ERR_CANNOT_DEMOTE);
            return;
        }

        ClanRoles newRole = ClanRoles.values()[targetRole.ordinal() + 1];

        clan.getMemberData(targetUUID).setRole(newRole);
        ClanHandler.saveClan(clan);

        String targetName = target.getName() != null ? target.getName() : args[1];
        String roleLabel = newRole.getLabel();

        AnarchyClans.l.info("[CLÃS] " + player.getName() + " rebaixou " + targetName + " para " + roleLabel + " no clã " + clan.getName());

        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_DEMOTED,
                "player", targetName, "role", roleLabel, "actor", player.getName()));

        sendSuccess(player, ClanMessages.format(ClanMessages.OK_DEMOTED_TARGET, "player", targetName, "role", roleLabel));

        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.OK_DEMOTED_YOU, "role", roleLabel));
            UiSoundsAPI.error(targetOnline);
        }
    }
}