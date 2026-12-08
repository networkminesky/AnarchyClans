package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.handlers.requests.ClanRequestHandler;
import anarchy.minesky.handlers.requests.ClanRequestType;
import anarchy.minesky.messages.ClanMessages;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class RejectSubCommand extends SubCommand {

    private final AnarchyClans plugin = AnarchyClans.getInstance();

    @Override
    public String getName() {
        return "rejeitar";
    }

    @Override
    public String getDescription() {
        return "Rejeita convites ou pedidos de aliança/paz";
    }

    @Override
    public String getUsage() {
        return "/clan rejeitar";
    }

    @Override
    public List<String> getAliases() {
        return List.of("recusar", "reject");
    }

    @Override
    public boolean getAdminCommand() {
        return false;
    }

    @Override
    public void perform(Player player, String[] args) {
        UUID playerId = player.getUniqueId();
        Clan ownClan = ClanHandler.getClanByPlayer(playerId);

        ClanRequestHandler allyHandler = plugin.getRequestManager().getHandler(ClanRequestType.ALLY);
        ClanRequestHandler rivalHandler = plugin.getRequestManager().getHandler(ClanRequestType.RIVAL);

        boolean hasInvite = plugin.getInviteHandler().hasInvite(playerId);
        boolean hasAllyRequest = ownClan != null && allyHandler.hasRequest(ownClan);
        boolean hasRivalRequest = ownClan != null && rivalHandler.hasRequest(ownClan);

        if (!hasInvite && !hasAllyRequest && !hasRivalRequest) {
            sendError(player, ClanMessages.ERR_NO_PENDING_REJECT);
            return;
        }

        if (hasAllyRequest) {
            if (!ClanRoles.isLeaders(ownClan.getRole(playerId))) {
                sendError(player, ClanMessages.ERR_LEADERS_REJECT_ALLY);
                return;
            }

            Clan allyClan = allyHandler.getRequestClan(ownClan);
            allyHandler.removeRequest(ownClan);

            if (allyClan != null) {
                ClanHandler.broadcastClanMessage(allyClan, ClanMessages.broadcast(ClanMessages.BC_ALLY_REJECTED_TARGET, "clan", ownClan.getName()));
                ClanHandler.broadcastClanMessage(ownClan, ClanMessages.broadcast(ClanMessages.BC_ALLY_REJECTED_OWN,
                        "player", player.getName(), "clan", allyClan.getName()));
                FeedbackAPI.display(player, ClanMessages.format(ClanMessages.OK_REJECT_ALLY, "clan", allyClan.getName()));
                AnarchyClans.l.info("[CLÃS] " + player.getName() + " recusou o pedido de aliança de " + allyClan.getName());
            } else {
                FeedbackAPI.display(player, ClanMessages.OK_REJECT_ALLY_DISCARD);
            }

            UiSoundsAPI.error(player);
            return;
        }

        if (hasRivalRequest) {
            if (!ClanRoles.isLeaders(ownClan.getRole(playerId))) {
                sendError(player, ClanMessages.ERR_LEADERS_REJECT_PEACE);
                return;
            }

            Clan rivalClan = rivalHandler.getRequestClan(ownClan);
            rivalHandler.removeRequest(ownClan);

            if (rivalClan != null) {
                ClanHandler.broadcastClanMessage(rivalClan, ClanMessages.broadcast(ClanMessages.BC_PEACE_REJECTED_TARGET, "clan", ownClan.getName()));
                ClanHandler.broadcastClanMessage(ownClan, ClanMessages.broadcast(ClanMessages.BC_PEACE_REJECTED_OWN,
                        "player", player.getName(), "clan", rivalClan.getName()));
                FeedbackAPI.display(player, ClanMessages.format(ClanMessages.OK_REJECT_PEACE, "clan", rivalClan.getName()));
                AnarchyClans.l.info("[CLÃS] " + player.getName() + " recusou o pedido de paz de " + rivalClan.getName());
            } else {
                FeedbackAPI.display(player, ClanMessages.OK_REJECT_PEACE_DISCARD);
            }

            UiSoundsAPI.error(player);
            return;
        }

        if (hasInvite) {
            Clan clan = plugin.getInviteHandler().getInviteClan(playerId);
            plugin.getInviteHandler().removeInvite(playerId);

            if (clan != null) {
                ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_INVITE_REJECTED, "player", player.getName()));
                FeedbackAPI.display(player, ClanMessages.format(ClanMessages.OK_REJECT_INVITE, "clan", clan.getName()));
                AnarchyClans.l.info("[CLÃS] " + player.getName() + " recusou o convite do clã " + clan.getName());
            } else {
                FeedbackAPI.display(player, ClanMessages.OK_REJECT_INVITE_DISCARD);
            }

            UiSoundsAPI.error(player);
        }
    }
}