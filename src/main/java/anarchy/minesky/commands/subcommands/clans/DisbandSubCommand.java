package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

import static anarchy.minesky.commands.ClanCommand.sendError;
import static anarchy.minesky.commands.ClanCommand.sendSuccess;
import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class DisbandSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "desbandar";
    }

    @Override
    public String getDescription() {
        return "Dissolve e encerra seu clã permanentemente";
    }

    @Override
    public String getUsage() {
        return "/clan desbandar";
    }

    @Override
    public List<String> getAliases() {
        return List.of("acabar", "disband");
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

        if (clan.getRole(player.getUniqueId()) != ClanRoles.LEADER) {
            sendError(player, ClanMessages.ERR_LEADERS_DISBAND);
            return;
        }

        openConfirmDialog(player, clan);
    }

    private void openConfirmDialog(Player player, Clan clan) {
        String body = MUTED + "Desfazer " + TEXT + clan.getName() + " " + tagBracket(clan.getTag()) + "\n"
                + DANGER + "Ação permanente e irreversível.";

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Desfazer clã")
                .multiActionColumns(1);
        dialogBody(dialog, body);
        dialog.button(confirmDanger("Confirmar", p -> handleDisband(p, clan)));
        dialog.cancelButton(MUTED + "Cancelar", p -> {});
        dialog.show(player);
    }

    private void handleDisband(Player player, Clan clan) {
        if (!clan.getLeader().equals(player.getUniqueId())) {
            sendError(player, ClanMessages.ERR_DISBAND_PERMISSION);
            return;
        }

        String clanName = clan.getName();
        String displayTag = Utils.getTag(clan.getTag());

        ClanHandler.deleteClan(clan.getId());
        AnarchyClans.l.info("[CLÃS] " + player.getName() + " dissolveu o clã " + clanName);
        Bukkit.broadcastMessage(Utils.c(ClanMessages.format(ClanMessages.GLOBAL_CLAN_DISBANDED,
                "clan", ClanMessages.clanLabel(clanName, displayTag))));
        sendSuccess(player, ClanMessages.OK_DISBANDED);
    }
}