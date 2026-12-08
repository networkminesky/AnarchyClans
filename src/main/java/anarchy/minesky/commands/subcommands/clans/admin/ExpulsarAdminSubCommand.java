package anarchy.minesky.commands.subcommands.clans.admin;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class ExpulsarAdminSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "expulsar-admin";
    }

    @Override
    public String getDescription() {
        return "Expulsa um membro de qualquer clã";
    }

    @Override
    public String getUsage() {
        return "/clan admin expulsar-admin <jogador>";
    }

    @Override
    public List<String> getAliases() {
        return List.of("kick-admin", "expulsarglobal");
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

        if (clan.getLeader().equals(targetUUID)) {
            sendError(player, ClanMessages.ERR_ADMIN_CANNOT_KICK_LEADER);
            return;
        }

        ClanHandler.removeMember(targetUUID, clan);

        String targetName = target.getName() != null ? target.getName() : args[1];
        String clanName = clan.getName();

        AnarchyClans.l.info("[ADMIN] " + player.getName() + " expulsou " + targetName + " do clã " + clanName);

        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_ADMIN_KICK, "player", targetName));

        FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_KICK, "player", targetName, "clan", clanName));

        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.OK_KICKED_ADMIN, "clan", clanName));
        }
    }
}