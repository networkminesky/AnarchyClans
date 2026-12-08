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
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class AllySubCommand extends SubCommand {

    private final AnarchyClans plugin = AnarchyClans.getInstance();

    @Override
    public String getName() {
        return "aliado";
    }

    @Override
    public String getDescription() {
        return "Gerenciar alianças do clã";
    }

    @Override
    public String getUsage() {
        return "/clan aliado <adicionar,remover,lista> [clã]";
    }

    @Override
    public List<String> getAliases() {
        return List.of("ally");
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

        String action = args[1].toLowerCase();

        boolean isListAction = action.equals("listar") || action.equals("list") || action.equals("lista");
        if (!ClanRoles.isLeaders(clan.getRole(player.getUniqueId())) && !isListAction) {
            sendError(player, ClanMessages.ERR_LEADERS_ALLIANCE);
            return;
        }

        ClanRequestHandler allyHandler = plugin.getRequestManager().getHandler(ClanRequestType.ALLY);

        switch (action) {
            case "adicionar", "add" -> {
                if (args.length < 3) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", "/clan aliado adicionar <tag>"));
                    return;
                }

                String targetTag = args[2];
                Clan targetClan = ClanHandler.getClanByTag(targetTag);

                if (targetClan == null) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_CLAN_TAG_NOT_FOUND, "tag", targetTag));
                    return;
                }

                if (targetClan.getId().equals(clan.getId())) {
                    sendError(player, ClanMessages.ERR_OWN_CLAN);
                    return;
                }

                if (clan.isRival(targetClan)) {
                    sendError(player, ClanMessages.ERR_ALLY_IS_RIVAL);
                    return;
                }

                if (clan.isAlly(targetClan)) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_ALLY_EXISTS, "clan", targetClan.getName()));
                    return;
                }

                if (allyHandler.hasRequest(targetClan) && clan.equals(allyHandler.getRequestClan(targetClan))) {
                    sendError(player, ClanMessages.ERR_ALLY_REQUEST_SENT);
                    return;
                }

                allyHandler.sendRequest(clan, targetClan, player);
                ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_ALLY_REQUEST,
                        "player", player.getName(), "clan", targetClan.getName()));
                AnarchyClans.l.info("[CLÃS] " + player.getName() + " enviou pedido de aliança para " + targetClan.getName());

                ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_ALLY_REQUEST, "clan", targetClan.getName()));
            }

            case "remover", "remove" -> {
                if (args.length < 3) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", "/clan aliado remover <tag>"));
                    return;
                }

                String targetTag = args[2];
                Clan targetClan = ClanHandler.getClanByTag(targetTag);

                if (targetClan == null) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_CLAN_TAG_NOT_FOUND, "tag", targetTag));
                    return;
                }

                if (targetClan.getId().equals(clan.getId())) {
                    sendError(player, ClanMessages.ERR_OWN_CLAN);
                    return;
                }

                if (!clan.isAlly(targetClan)) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_ALLY_NOT_FOUND, "clan", targetClan.getName()));
                    return;
                }

                ClanHandler.removeAlly(clan, targetClan, player);
                AnarchyClans.l.info("[CLÃS] " + player.getName() + " rompeu a aliança com " + targetClan.getName());

                ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_ALLY_BROKEN, "clan", targetClan.getName()));
            }

            case "listar", "list", "lista" -> {
                Clan targetClan = clan;
                if (args.length >= 3) {
                    targetClan = ClanHandler.getClanByTag(args[2]);
                    if (targetClan == null) {
                        sendError(player, ClanMessages.format(ClanMessages.ERR_CLAN_TAG_NOT_FOUND, "tag", args[2]));
                        return;
                    }
                }

                List<Clan> allies = targetClan.getAllies().stream()
                        .map(ClanHandler::getClanByID)
                        .filter(Objects::nonNull)
                        .toList();

                player.sendMessage(Utils.c(ClanMessages.format(ClanMessages.LIST_ALLIES_HEADER,
                        "clan", ClanMessages.clanLabel(targetClan.getName(), targetClan.getTag()))));

                if (allies.isEmpty()) {
                    player.sendMessage(Utils.c(ClanMessages.LIST_EMPTY_ALLIES));
                } else {
                    for (Clan ally : allies) {
                        player.sendMessage(Utils.c(ClanMessages.format(ClanMessages.LIST_ENTRY,
                                "clan", ClanMessages.clanLabel(ally.getName(), ally.getTag()))));
                    }
                }

                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.2f);
            }

            default -> sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
        }
    }
}