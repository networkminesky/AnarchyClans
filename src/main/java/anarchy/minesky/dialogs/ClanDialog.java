package anarchy.minesky.dialogs;

import anarchy.minesky.config.Config;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.utils.Utils;
import org.bukkit.entity.Player;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanDialog {

    public static void open(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());

        String line1 = sc(MUTED, "Jogador ") + c(TEXT, player.getName());
        String line2;
        if (clan == null) {
            line2 = sc(MUTED, "Clã ") + c(DANGER, "Sem Clã");
        } else {
            line2 = sc(MUTED, "Clã ") + c(TEXT, clan.getName() + " ") + tagBracket(clan.getTag());
        }
        String body = line1 + "\n" + line2;

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(sc(TEXT, "Clãs"))
                .multiActionColumns(2);
        dialogBody(dialog, body);

        if (clan == null) {
            if (ClanDialogGuards.canCreateClan(player)) {
                String costTip = Config.ClanPrice > 0
                        ? sc(MUTED, "Custo: ") + c(POSITIVE, formatMoney(Config.ClanPrice))
                        : sc(MUTED, "Criação gratuita no servidor.");
                dialog.button(button("Fundar Clã", POSITIVE, costTip, ClanCreateDialog::open));
            } else {
                String vipTip = sc(DANGER, "Requer VIP+ para criar um clã");
                dialog.button(button("Fundar Clã", MUTED, vipTip, p ->
                        p.sendMessage(Utils.c(sc(DANGER, "Sem permissão") + divider() + sc(MUTED, "Apenas VIP+ pode criar clãs.")))));
            }
        } else {
            dialog.button(button("Meu Clã", POSITIVE, p -> ClanInfoDialog.openMainMenu(p)));
        }

        dialog.button(button("Lista de Clãs", TEXT, p -> ClanListDialog.openMainMenu(p)));
        dialog.button(button("Jogadores", TEXT, p -> PlayerListDialog.openMainMenu(p)));
        dialog.button(button("Comandos", ACCENT, p -> p.performCommand("clan ajuda")));
        exitClose(dialog, p -> {});

        dialog.show(player);
    }
}