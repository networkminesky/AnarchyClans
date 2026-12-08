package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static anarchy.minesky.commands.ClanCommand.sendError;
import static anarchy.minesky.commands.ClanCommand.sendSuccess;

public class BannerSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "estandarte";
    }

    @Override
    public String getDescription() {
        return "Altera o estandarte do clã com o item da sua mão";
    }

    @Override
    public String getUsage() {
        return "/clan estandarte";
    }

    @Override
    public List<String> getAliases() {
        return List.of("banner");
    }

    @Override
    public boolean getAdminCommand() {
        return false;
    }

    @Override
    public void perform(Player player, String[] args) {
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item == null || !item.getType().name().endsWith("_BANNER")) {
            sendError(player, ClanMessages.ERR_HOLD_BANNER);
            return;
        }

        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());
        if (clan == null) {
            sendError(player, ClanMessages.ERR_NOT_IN_CLAN);
            return;
        }

        if (!ClanRoles.isLeaders(clan.getRole(player.getUniqueId()))) {
            sendError(player, ClanMessages.ERR_LEADERS_BANNER);
            return;
        }

        ItemStack bannerItem = item.clone();
        bannerItem.setAmount(1);

        ClanHandler.setBanner(bannerItem, clan);
        AnarchyClans.l.info("[CLÃS] " + player.getName() + " alterou o estandarte do clã " + clan.getName());

        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_BANNER, "player", player.getName()));
        sendSuccess(player, ClanMessages.OK_BANNER);
    }
}