package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import org.bukkit.entity.Player;

import java.util.List;

import static anarchy.minesky.commands.ClanCommand.sendError;
import static anarchy.minesky.commands.ClanCommand.sendSuccess;
import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class LeaveSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "abandonar";
    }

    @Override
    public String getDescription() {
        return "Abandona o seu clã atual";
    }

    @Override
    public String getUsage() {
        return "/clan abandonar";
    }

    @Override
    public List<String> getAliases() {
        return List.of("sair", "leave");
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

        if (clan.getRole(player.getUniqueId()) == ClanRoles.LEADER) {
            sendError(player, ClanMessages.ERR_LEAVE_AS_LEADER);
            return;
        }

        openConfirmDialog(player, clan);
    }

    private void openConfirmDialog(Player player, Clan clan) {
        String body = MUTED + "Sair de " + TEXT + clan.getName() + " " + tagBracket(clan.getTag()) + "\n"
                + MUTED + "Você perderá cargo e benefícios do clã.";

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Sair do clã")
                .multiActionColumns(1);
        dialogBody(dialog, body);
        dialog.button(confirmDanger("Confirmar", p -> handleLeave(p, clan)));
        dialog.cancelButton(MUTED + "Cancelar", p -> {});
        exitBack(dialog, p -> {});
        dialog.show(player);
    }

    private void handleLeave(Player player, Clan clan) {
        if (!clan.getMembers().containsKey(player.getUniqueId())) {
            sendError(player, ClanMessages.ERR_LEAVE_NOT_MEMBER);
            return;
        }

        String clanName = clan.getName();

        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_LEFT, "player", player.getName()));
        ClanHandler.removeMember(player, clan);

        AnarchyClans.l.info("[CLÃS] " + player.getName() + " saiu do clã " + clanName);
        sendSuccess(player, ClanMessages.OK_LEFT_CLAN);
    }
}