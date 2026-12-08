package anarchy.minesky.commands.subcommands.clans.admin;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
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

public class DemoteAdminSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "rebaixar-admin";
    }

    @Override
    public String getDescription() {
        return "Rebaixa o cargo de um membro de qualquer clã";
    }

    @Override
    public String getUsage() {
        return "/clan admin rebaixar-admin <jogador>";
    }

    @Override
    public List<String> getAliases() {
        return List.of("demote-admin", "rebaixarglobal");
    }

    @Override
    public boolean getAdminCommand() {
        return true;
    }

    @Override
    public void perform(Player player, String[] args) {
        if (args.length < 2) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_PLAYER_NOT_FOUND, "player", args[1]));
            return;
        }

        UUID targetUUID = target.getUniqueId();
        Clan clan = ClanHandler.getClanByPlayer(targetUUID);

        if (clan == null) {
            sendError(player, ClanMessages.ERR_NOT_IN_CLAN);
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

        ClanRoles newRole = ClanRoles.values()[targetRole.ordinal() + 1];

        clan.getMemberData(targetUUID).setRole(newRole);
        ClanHandler.saveClan(clan);

        String targetName = target.getName() != null ? target.getName() : args[1];
        String roleLabel = newRole.getLabel();

        AnarchyClans.l.info("[ADMIN] " + player.getName() + " rebaixou " + targetName + " para " + roleLabel + " no clã " + clan.getName());

        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_ADMIN_DEMOTE,
                "player", targetName, "role", roleLabel));

        FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_DEMOTE,
                "player", targetName, "role", roleLabel));

        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.OK_DEMOTED_YOU, "role", roleLabel));
        }
    }
}