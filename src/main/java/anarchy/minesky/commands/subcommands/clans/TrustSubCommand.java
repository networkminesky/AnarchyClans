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

public class TrustSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "confiar";
    }

    @Override
    public String getDescription() {
        return "Promove um recruta para membro confiável";
    }

    @Override
    public String getUsage() {
        return "/clan confiar <jogador>";
    }

    @Override
    public List<String> getAliases() {
        return List.of("trust");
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
            sendError(player, ClanMessages.ERR_CAPTAINS_TRUST);
            return;
        }

        if (args.length < 2) {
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
            sendError(player, ClanMessages.ERR_CANNOT_TRUST_SELF);
            return;
        }

        if (!clan.getMembers().containsKey(targetUUID)) {
            sendError(player, ClanMessages.ERR_TARGET_NOT_IN_CLAN);
            return;
        }

        ClanRoles targetRole = clan.getRole(targetUUID);
        if (targetRole != ClanRoles.RECRUIT) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_ALREADY_TRUSTED, "role", targetRole.getLabel()));
            return;
        }

        clan.getMemberData(targetUUID).setRole(ClanRoles.MEMBER);
        ClanHandler.saveClan(clan);

        String targetName = target.getName() != null ? target.getName() : args[1];
        AnarchyClans.l.info("[CLÃS] " + player.getName() + " confiou em " + targetName + " no clã " + clan.getName());
        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_TRUST,
                "player", targetName, "actor", player.getName()));
        sendSuccess(player, ClanMessages.format(ClanMessages.OK_TRUST, "player", targetName));

        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.OK_TRUSTED);
            UiSoundsAPI.success(targetOnline);
        }
    }
}