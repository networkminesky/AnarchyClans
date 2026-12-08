package anarchy.minesky.commands.subcommands.clans.admin;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class ForceJoinSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "forçar-entrada";
    }

    @Override
    public String getDescription() {
        return "Força a entrada de um jogador em um clã";
    }

    @Override
    public String getUsage() {
        return "/clan admin forçar-entrada <tag> [jogador] [cargo]";
    }

    @Override
    public List<String> getAliases() {
        return List.of("forcarentrada", "forcejoin");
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

        String tag = args[1];
        String targetNick = args.length >= 3 ? args[2] : player.getName();
        String roleArg = args.length >= 4 ? args[3] : "RECRUTA";

        Clan clan = ClanHandler.getClanByTag(tag);
        if (clan == null) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_CLAN_TAG_NOT_FOUND, "tag", tag));
            return;
        }

        Player targetOnline = Bukkit.getPlayerExact(targetNick);
        OfflinePlayer target = targetOnline != null ? targetOnline : Bukkit.getOfflinePlayer(targetNick);

        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_PLAYER_NOT_FOUND, "player", targetNick));
            return;
        }

        UUID targetUUID = target.getUniqueId();
        String targetName = target.getName() != null ? target.getName() : targetNick;

        if (clan.getMembers().containsKey(targetUUID)) {
            sendError(player, ClanMessages.ERR_TARGET_IN_CLAN);
            return;
        }

        Clan oldClan = ClanHandler.getClanByPlayer(targetUUID);
        if (oldClan != null) {
            oldClan.removeMember(targetUUID);
            ClanHandler.saveClan(oldClan);
            FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_FORCE_JOIN_REMOVED, "clan", oldClan.getName()));
        }

        ClanRoles newRole = ClanRoles.getRole(roleArg);
        if (newRole == null || newRole == ClanRoles.LEADER) {
            sendError(player, ClanMessages.ERR_ROLE_INVALID);
            return;
        }

        clan.addMember(targetUUID, newRole, 0, System.currentTimeMillis());
        ClanHandler.saveClan(clan);

        var locator = AnarchyClans.getInstance().getLocator();
        if (locator != null) {
            if (targetOnline != null) locator.updatePlayer(targetOnline);
            locator.updateClan(clan);
        }

        String roleLabel = newRole.getLabel();
        AnarchyClans.l.info("[ADMIN] " + player.getName() + " forçou a entrada de " + targetName + " no clã " + clan.getName() + " como " + roleLabel);

        Bukkit.broadcastMessage(Utils.c(ClanMessages.format(ClanMessages.GLOBAL_FORCE_JOIN,
                "player", targetName,
                "clan", ClanMessages.clanLabel(clan.getName(), clan.getTag()))));

        FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_FORCE_JOIN,
                "player", targetName, "clan", clan.getName(), "role", roleLabel));

        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.ADMIN_FORCE_JOIN_TARGET,
                    "clan", clan.getName(), "role", roleLabel));
        }
    }
}