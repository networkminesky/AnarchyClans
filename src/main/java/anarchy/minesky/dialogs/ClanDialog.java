package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import org.bukkit.entity.Player;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanDialog {

    public static void open(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());
        int totalClans = ClanHandler.getClans().size();
        int totalPlayers = PlayerListDialog.countRankedPlayers(player);

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_MAIN + "Clãs")
                .multiActionColumns(1);

        if (clan == null) {
            int invites = ClanInvitesDialog.pendingInviteCount(player.getUniqueId());
            String body = MUTED + "Você não pertence a um clã";
            if (invites > 0) {
                body += "\n" + TEXT + "Convites pendentes: " + WARNING + invites;
            }
            dialogBody(dialog, body);

            if (ClanDialogGuards.canCreateClan(player)) {
                dialog.button(button("Criar clã", POSITIVE, ClanCreateDialog::open));
            } else {
                dialog.button(button("Criar clã", MUTED, ClanDialogGuards::denyCreateClan));
            }
            if (invites > 0) {
                dialog.button(button("Convites (" + invites + ")", WARNING, ClanInvitesDialog::open));
            }
        } else {
            String roleLabel = ClanRoles.getLabelRole(clan.getRole(player.getUniqueId()));
            String body = TEXT + "Clã: " + MUTED + clan.getName() + " " + tagBracket(clan.getTag()) + "\n"
                    + TEXT + "Cargo: " + MUTED + roleLabel + pipe()
                    + TEXT + "Membros: " + POSITIVE + onlineMembersCount(clan, player);

            dialogBody(dialog, body);
            dialog.button(button("Meu clã", POSITIVE, ClanInfoDialog::open));
        }

        dialog.button(button("Lista de clãs " + MUTED + "(" + totalClans + ")", TEXT, ClanListDialog::openMainMenu));
        dialog.button(button("Jogadores " + MUTED + "(" + totalPlayers + ")", TEXT, PlayerListDialog::openMainMenu));
        dialog.button(button("Comandos", TEXT, ClanCommandsDialog::open));
        exitClose(dialog, p -> {});

        dialog.show(player);
    }
}