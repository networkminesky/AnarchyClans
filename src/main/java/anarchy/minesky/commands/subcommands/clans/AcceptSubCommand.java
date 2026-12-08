package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.commands.ClanCommand;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.handlers.requests.ClanRequestHandler;
import anarchy.minesky.handlers.requests.ClanRequestType;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class AcceptSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "aceitar";
    }

    @Override
    public String getDescription() {
        return "Aceita convites, alianças ou pedidos de paz";
    }

    @Override
    public String getUsage() {
        return "/clan aceitar";
    }

    @Override
    public List<String> getAliases() {
        return List.of("accept");
    }

    @Override
    public boolean getAdminCommand() {
        return false;
    }

    @Override
    public void perform(Player player, String[] args) {
        AnarchyClans plugin = AnarchyClans.getInstance();
        UUID playerId = player.getUniqueId();
        Clan ownClan = ClanHandler.getClanByPlayer(playerId);

        ClanRequestHandler allyHandler = plugin.getRequestManager().getHandler(ClanRequestType.ALLY);
        ClanRequestHandler rivalHandler = plugin.getRequestManager().getHandler(ClanRequestType.RIVAL);

        boolean hasInvite = plugin.getInviteHandler().hasInvite(playerId);
        boolean hasAllyRequest = ownClan != null && allyHandler.hasRequest(ownClan);
        boolean hasRivalRequest = ownClan != null && rivalHandler.hasRequest(ownClan);

        if (!hasInvite && !hasAllyRequest && !hasRivalRequest) {
            sendError(player, ClanMessages.ERR_NO_PENDING_REQUESTS);
            return;
        }

        if (hasAllyRequest) {
            if (!ClanRoles.isLeaders(ownClan.getRole(playerId))) {
                sendError(player, ClanMessages.ERR_LEADERS_ACCEPT_ALLY);
                return;
            }

            Clan allyClan = allyHandler.getRequestClan(ownClan);
            if (allyClan == null) {
                allyHandler.removeRequest(ownClan);
                sendError(player, ClanMessages.ERR_REQUESTER_NOT_FOUND);
                return;
            }

            ClanHandler.addAlly(allyClan, ownClan, player);
            allyHandler.removeRequest(ownClan);

            AnarchyClans.l.info("[Clãs] " + player.getName() + " aceitou aliança com " + allyClan.getName());
            ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_ALLY_SEALED, "clan", allyClan.getName()));
            return;
        }

        if (hasRivalRequest) {
            if (!ClanRoles.isLeaders(ownClan.getRole(playerId))) {
                sendError(player, ClanMessages.ERR_LEADERS_ACCEPT_PEACE);
                return;
            }

            Clan rivalClan = rivalHandler.getRequestClan(ownClan);
            if (rivalClan == null) {
                rivalHandler.removeRequest(ownClan);
                sendError(player, ClanMessages.ERR_REQUESTER_NOT_FOUND);
                return;
            }

            ClanHandler.removeRival(rivalClan, ownClan, player);
            rivalHandler.removeRequest(ownClan);

            AnarchyClans.l.info("[Clãs] " + player.getName() + " aceitou pedido de paz com " + rivalClan.getName());
            ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_PEACE_SEALED, "clan", rivalClan.getName()));
            return;
        }

        if (hasInvite) {
            if (ClanHandler.hasClan(player)) {
                sendError(player, ClanMessages.ERR_ACCEPT_HAS_CLAN);
                return;
            }

            Clan clan = plugin.getInviteHandler().getInviteClan(playerId);
            if (clan == null || ClanHandler.getClanByID(clan.getId()) == null) {
                plugin.getInviteHandler().removeInvite(playerId);
                sendError(player, ClanMessages.ERR_INVITE_CLAN_GONE);
                return;
            }

            clan = ClanHandler.getClanByID(clan.getId());
            if (!ClanHandler.tryAddMember(player, clan)) {
                plugin.getInviteHandler().removeInvite(playerId);
                sendError(player, ClanMessages.format(ClanMessages.ERR_MEMBER_LIMIT, "limit", String.valueOf(clan.getMemberLimit())));
                return;
            }

            plugin.getInviteHandler().removeInvite(playerId);
            AnarchyClans.l.info("[Clãs] " + player.getName() + " aceitou o convite do clã " + clan.getName());
            Bukkit.broadcastMessage(Utils.c(ClanMessages.format(ClanMessages.GLOBAL_CLAN_JOINED,
                    "player", player.getName(),
                    "clan", ClanMessages.clanLabel(clan.getName(), clan.getTag()))));

            ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_JOINED_CLAN, "clan", clan.getName()));
        }
    }
}