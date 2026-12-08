package anarchy.minesky.commands.subcommands.clans.admin;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.data.MemberData;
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

public class DadosAdminSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "dados";
    }

    @Override
    public String getDescription() {
        return "Gerenciar dados de clãs e jogadores (editar, deletar, resetar)";
    }

    @Override
    public String getUsage() {
        return "/clan admin dados <editar,deletar,resetar> <clans,jogadores> <tag,nick> [campo] [valor]";
    }

    @Override
    public List<String> getAliases() {
        return List.of("data");
    }

    @Override
    public boolean getAdminCommand() {
        return true;
    }

    @Override
    public void perform(Player player, String[] args) {
        if (args.length < 4) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return;
        }

        String action = args[1].toLowerCase();
        String targetType = args[2].toLowerCase();
        String targetName = args[3];

        if (targetType.equals("clans") || targetType.equals("guildas")) {
            handleClans(player, action, targetName, args);
        } else if (targetType.equals("jogadores") || targetType.equals("players")) {
            handleJogadores(player, action, targetName, args);
        } else {
            sendError(player, ClanMessages.ERR_ADMIN_INVALID_TARGET);
        }
    }

    private void handleClans(Player admin, String action, String tag, String[] args) {
        Clan clan = ClanHandler.getClanByTag(tag);
        if (clan == null) {
            sendError(admin, ClanMessages.format(ClanMessages.ERR_CLAN_TAG_NOT_FOUND, "tag", tag));
            return;
        }

        switch (action) {
            case "deletar" -> {
                AnarchyClans.l.info("[ADMIN] " + admin.getName() + " deletou o clã " + clan.getName());
                ClanHandler.deleteClan(clan.getId());
                FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_CLAN_DELETED, "clan", clan.getName()));
            }

            case "resetar" -> {
                clan.setLevel(0);
                clan.setXP(0.0);
                clan.setBalance(0);
                ClanHandler.saveClan(clan);

                AnarchyClans.l.info("[ADMIN] " + admin.getName() + " resetou os dados do clã " + clan.getName());
                FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_CLAN_RESET, "clan", clan.getName()));
            }

            case "editar" -> {
                if (args.length < 6) {
                    sendError(admin, ClanMessages.format(ClanMessages.ERR_USAGE,
                            "usage", "/clan admin dados editar clans <tag> <level,xp,balance,mudar-lider> <valor>"));
                    return;
                }

                String field = args[4].toLowerCase();
                String valueStr = args[5];

                if (field.equals("mudar-lider")) {
                    handleMudarLiderField(admin, clan, valueStr);
                    return;
                }

                try {
                    switch (field) {
                        case "level" -> {
                            int level = Integer.parseInt(valueStr);
                            clan.setLevel(Math.max(0, level));
                            ClanHandler.saveClan(clan);
                            AnarchyClans.l.info("[ADMIN] " + admin.getName() + " definiu o nível do clã " + clan.getName() + " para " + level);
                            FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_LEVEL_SET,
                                    "clan", clan.getName(), "value", String.valueOf(level)));
                        }
                        case "xp" -> {
                            double xp = Double.parseDouble(valueStr);
                            clan.setXP(Math.max(0.0, xp));
                            ClanHandler.saveClan(clan);
                            AnarchyClans.l.info("[ADMIN] " + admin.getName() + " definiu o XP do clã " + clan.getName() + " para " + xp);
                            FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_XP_SET,
                                    "clan", clan.getName(), "value", String.valueOf(xp)));
                        }
                        case "balance" -> {
                            int balance = Integer.parseInt(valueStr);
                            clan.setBalance(Math.max(0, balance));
                            ClanHandler.saveClan(clan);
                            AnarchyClans.l.info("[ADMIN] " + admin.getName() + " definiu o saldo do clã " + clan.getName() + " para $" + balance);
                            FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_BALANCE_SET,
                                    "clan", clan.getName(), "amount", ClanMessages.moneyGreen(balance)));
                        }
                        default -> sendError(admin, ClanMessages.ERR_ADMIN_INVALID_FIELD);
                    }
                } catch (NumberFormatException e) {
                    sendError(admin, ClanMessages.ERR_ADMIN_NUMERIC);
                }
            }

            default -> sendError(admin, ClanMessages.ERR_ADMIN_INVALID_ACTION);
        }
    }

    private void handleMudarLiderField(Player admin, Clan clan, String newLeaderNick) {
        OfflinePlayer target = Bukkit.getOfflinePlayer(newLeaderNick);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sendError(admin, ClanMessages.format(ClanMessages.ERR_PLAYER_NOT_FOUND, "player", newLeaderNick));
            return;
        }

        UUID newLeaderUuid = target.getUniqueId();
        UUID oldLeaderUuid = clan.getLeader();

        if (newLeaderUuid.equals(oldLeaderUuid)) {
            sendError(admin, ClanMessages.ERR_ADMIN_ALREADY_LEADER);
            return;
        }

        Clan otherClan = ClanHandler.getClanByPlayer(newLeaderUuid);
        if (otherClan != null && !otherClan.getId().equals(clan.getId())) {
            otherClan.removeMember(newLeaderUuid);
            ClanHandler.saveClan(otherClan);
            admin.sendMessage(Utils.c(ClanMessages.format(ClanMessages.ADMIN_FORCE_JOIN_REMOVED,
                    "clan", otherClan.getName())));
        }

        if (!clan.getMembers().containsKey(newLeaderUuid)) {
            clan.addMember(newLeaderUuid, ClanRoles.LEADER, 0, System.currentTimeMillis());
        } else {
            clan.getMemberData(newLeaderUuid).setRole(ClanRoles.LEADER);
        }

        MemberData oldLeaderData = clan.getMemberData(oldLeaderUuid);
        if (oldLeaderData != null) {
            oldLeaderData.setRole(ClanRoles.SUB_LEADER);
        }

        clan.setLeader(newLeaderUuid);
        ClanHandler.saveClan(clan);

        AnarchyClans.l.info("[ADMIN] " + admin.getName() + " transferiu a liderança do clã " + clan.getName() + " para " + target.getName());
        FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_LEADER_SET,
                "clan", clan.getName(), "player", target.getName()));

        Player newLeaderOnline = target.getPlayer();
        if (newLeaderOnline != null && newLeaderOnline.isOnline()) {
            FeedbackAPI.display(newLeaderOnline, ClanMessages.format(ClanMessages.ADMIN_LEADER_NOTIFY, "clan", clan.getName()));
        }
    }

    private void handleJogadores(Player admin, String action, String nick, String[] args) {
        OfflinePlayer target = Bukkit.getOfflinePlayer(nick);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sendError(admin, ClanMessages.format(ClanMessages.ERR_PLAYER_NOT_FOUND, "player", nick));
            return;
        }

        UUID uuid = target.getUniqueId();
        Clan clan = ClanHandler.getClanByPlayer(uuid);

        switch (action) {
            case "deletar" -> {
                if (clan == null) {
                    sendError(admin, ClanMessages.ERR_NOT_IN_CLAN);
                    return;
                }
                clan.removeMember(uuid);
                ClanHandler.saveClan(clan);

                AnarchyClans.l.info("[ADMIN] " + admin.getName() + " removeu " + target.getName() + " do clã " + clan.getName());
                FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_PLAYER_REMOVED,
                        "player", target.getName(), "clan", clan.getName()));
            }

            case "resetar" -> {
                if (clan != null) {
                    MemberData data = clan.getMemberData(uuid);
                    if (data != null) {
                        data.setKills(0);
                    }
                    ClanHandler.saveClan(clan);
                }
                AnarchyClans.l.info("[ADMIN] " + admin.getName() + " resetou os dados do jogador " + target.getName());
                FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_STATS_RESET, "player", target.getName()));
            }

            case "editar" -> {
                if (args.length < 6) {
                    sendError(admin, ClanMessages.format(ClanMessages.ERR_USAGE,
                            "usage", "/clan admin dados editar jogadores <nick> <kills,role> <valor>"));
                    return;
                }

                if (clan == null) {
                    sendError(admin, ClanMessages.ERR_NOT_IN_CLAN);
                    return;
                }

                MemberData data = clan.getMemberData(uuid);
                if (data == null) {
                    sendError(admin, ClanMessages.ERR_MEMBER_NOT_IN_CLAN);
                    return;
                }

                String field = args[4].toLowerCase();
                String valueStr = args[5];

                if (field.equals("kills")) {
                    try {
                        int kills = Integer.parseInt(valueStr);
                        data.setKills(Math.max(0, kills));
                        ClanHandler.saveClan(clan);

                        AnarchyClans.l.info("[ADMIN] " + admin.getName() + " definiu as kills de " + target.getName() + " para " + kills);
                        FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_KILLS_SET,
                                "player", target.getName(), "value", String.valueOf(kills)));
                    } catch (NumberFormatException e) {
                        sendError(admin, ClanMessages.ERR_ADMIN_QUANTITY);
                    }
                } else if (field.equals("role")) {
                    ClanRoles role = ClanRoles.getRole(valueStr);
                    if (role == null) {
                        sendError(admin, ClanMessages.ERR_ROLE_INVALID);
                        return;
                    }

                    data.setRole(role);
                    ClanHandler.saveClan(clan);

                    AnarchyClans.l.info("[ADMIN] " + admin.getName() + " definiu o cargo de " + target.getName() + " para " + role.getLabel());
                    FeedbackAPI.display(admin, ClanMessages.format(ClanMessages.ADMIN_ROLE_SET,
                            "player", target.getName(), "role", role.getLabel()));
                } else {
                    sendError(admin, ClanMessages.ERR_ADMIN_INVALID_FIELD);
                }
            }

            default -> sendError(admin, ClanMessages.ERR_ADMIN_INVALID_ACTION);
        }
    }
}