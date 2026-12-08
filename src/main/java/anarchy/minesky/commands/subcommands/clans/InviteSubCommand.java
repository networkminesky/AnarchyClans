package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.config.Config;
import anarchy.minesky.commands.ClanCommand;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyEconomyHook;
import anarchy.minesky.messages.ClanMessages;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class InviteSubCommand extends SubCommand {

    private final AnarchyClans plugin = AnarchyClans.getInstance();

    @Override
    public String getName() {
        return "convidar";
    }

    @Override
    public String getDescription() {
        return "Convida um jogador para o seu clã";
    }

    @Override
    public String getUsage() {
        return "/clan convidar <jogador>";
    }

    @Override
    public List<String> getAliases() {
        return List.of("invite");
    }

    @Override
    public boolean getAdminCommand() {
        return false;
    }

    @Override
    public void perform(Player player, String[] args) {
        if (args.length < 2) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return;
        }

        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());
        if (clan == null) {
            sendError(player, ClanMessages.ERR_NOT_IN_CLAN);
            return;
        }

        if (!ClanRoles.isLeadershipAndRecruiter(clan.getRole(player.getUniqueId()))) {
            sendError(player, ClanMessages.ERR_CAPTAINS_INVITE);
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null || !target.isOnline()) {
            sendError(player, ClanMessages.ERR_PLAYER_OFFLINE);
            return;
        }

        if (target.equals(player)) {
            sendError(player, ClanMessages.ERR_CANNOT_INVITE_SELF);
            return;
        }

        if (clan.getMembers().containsKey(target.getUniqueId())) {
            sendError(player, ClanMessages.ERR_TARGET_IN_CLAN);
            return;
        }

        if (ClanHandler.hasClan(target)) {
            sendError(player, ClanMessages.ERR_TARGET_HAS_CLAN);
            return;
        }

        if (clan.getMembers().size() >= clan.getMemberLimit()) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_MEMBER_LIMIT, "limit", String.valueOf(clan.getMemberLimit())));
            return;
        }

        if (plugin.getInviteHandler().hasInvite(target.getUniqueId())) {
            Clan invitedClan = plugin.getInviteHandler().getInviteClan(target.getUniqueId());
            if (invitedClan != null && invitedClan.getId().equals(clan.getId())) {
                sendError(player, ClanMessages.ERR_INVITE_PENDING);
                return;
            }
        }

        double price = Config.InvitePrice;

        if (price > 0) {
            AnarchyEconomyHook.withdraw(player, price, success -> {
                if (!success) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_INVITE_COST, "amount", ClanMessages.moneyGreen((long) price)));
                    return;
                }
                finishInvite(player, target, clan, price);
            });
        } else {
            finishInvite(player, target, clan, 0);
        }
    }

    private void finishInvite(Player player, Player target, Clan clan, double price) {
        plugin.getInviteHandler().sendInvite(target, clan);

        AnarchyClans.l.info("[CLÃS] " + player.getName() + " convidou " + target.getName() + " para o clã " + clan.getName());

        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_INVITED,
                "player", target.getName(), "actor", player.getName()));

        if (price > 0) {
            ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_INVITE_SENT_COST,
                    "player", target.getName(), "amount", ClanMessages.moneyGreen((long) price)));
        } else {
            ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_INVITE_SENT, "player", target.getName()));
        }
    }
}