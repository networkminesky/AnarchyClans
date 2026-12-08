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

public class RivalSubCommand extends SubCommand {

    private final AnarchyClans plugin = AnarchyClans.getInstance();

    @Override
    public String getName() {
        return "rival";
    }

    @Override
    public String getDescription() {
        return "Gerencia rivalidades do clã";
    }

    @Override
    public String getUsage() {
        return "/clan rival <adicionar,remover,lista> [clã]";
    }

    @Override
    public List<String> getAliases() {
        return List.of("rivals", "inimigo");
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
            sendError(player, ClanMessages.ERR_LEADERS_RIVAL);
            return;
        }

        switch (action) {
            case "adicionar", "add" -> {
                if (args.length < 3) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", "/clan rival adicionar <tag>"));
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

                if (clan.isAlly(targetClan)) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_RIVAL_IS_ALLY, "clan", targetClan.getName()));
                    return;
                }

                if (clan.isRival(targetClan)) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_RIVAL_EXISTS, "clan", targetClan.getName()));
                    return;
                }

                ClanHandler.addRival(clan, targetClan, player);
                AnarchyClans.l.info("[CLÃS] " + player.getName() + " declarou rivalidade com " + targetClan.getName());

                ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_RIVAL_DECLARED, "clan", targetClan.getName()));
            }

            case "remover", "remove" -> {
                if (args.length < 3) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", "/clan rival remover <tag>"));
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

                if (!clan.isRival(targetClan)) {
                    sendError(player, ClanMessages.format(ClanMessages.ERR_RIVAL_NOT_FOUND, "clan", targetClan.getName()));
                    return;
                }

                ClanRequestHandler rivalHandler = plugin.getRequestManager().getHandler(ClanRequestType.RIVAL);

                if (rivalHandler.hasRequest(targetClan) && clan.equals(rivalHandler.getRequestClan(targetClan))) {
                    sendError(player, ClanMessages.ERR_PEACE_REQUEST_SENT);
                    return;
                }

                rivalHandler.sendRequest(clan, targetClan, player);
                ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_PEACE_REQUEST,
                        "player", player.getName(), "clan", targetClan.getName()));
                AnarchyClans.l.info("[CLÃS] " + player.getName() + " enviou pedido de paz para " + targetClan.getName());

                ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_PEACE_REQUEST, "clan", targetClan.getName()));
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

                List<Clan> rivals = targetClan.getRivals().stream()
                        .map(ClanHandler::getClanByID)
                        .filter(Objects::nonNull)
                        .toList();

                player.sendMessage(Utils.c(ClanMessages.format(ClanMessages.LIST_RIVALS_HEADER,
                        "clan", ClanMessages.clanLabel(targetClan.getName(), targetClan.getTag()))));

                if (rivals.isEmpty()) {
                    player.sendMessage(Utils.c(ClanMessages.LIST_EMPTY_RIVALS));
                } else {
                    for (Clan rival : rivals) {
                        player.sendMessage(Utils.c(ClanMessages.format(ClanMessages.LIST_ENTRY,
                                "clan", ClanMessages.clanLabel(rival.getName(), rival.getTag()))));
                    }
                }

                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.2f);
            }

            default -> sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
        }
    }
}