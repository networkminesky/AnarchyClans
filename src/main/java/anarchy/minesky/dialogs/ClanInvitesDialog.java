package anarchy.minesky.dialogs;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;
import org.bukkit.entity.Player;

import java.util.UUID;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public final class ClanInvitesDialog {

    private ClanInvitesDialog() {
    }

    public static int pendingInviteCount(UUID playerId) {
        return AnarchyClans.getInstance().getInviteHandler().hasInvite(playerId) ? 1 : 0;
    }

    public static void open(Player player) {
        Clan invite = AnarchyClans.getInstance().getInviteHandler().getInviteClan(player.getUniqueId());
        if (invite == null) {
            notifyError(player, ClanMessages.ERR_NO_INVITES);
            runOnPlayer(player, () -> ClanDialog.open(player));
            return;
        }

        String cleanTag = Utils.getTag(invite.getTag());
        String body = TEXT + "Clã: " + MUTED + invite.getName() + " " + tagBracket(cleanTag) + "\n"
                + MUTED + "Deseja aceitar o convite?";

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Convites")
                .multiActionColumns(1);
        dialogBody(dialog, body);
        dialog.button(confirmPositive("Aceitar", p -> p.performCommand("clan aceitar")));
        dialog.button(confirmDanger("Recusar", p -> p.performCommand("clan rejeitar")));
        exitBack(dialog, ClanDialog::open);
        dialog.show(player);
    }
}