package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import org.bukkit.entity.Player;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public final class ClanCommandsDialog {

    private static final String BODY = TEXT + "/clan " + DIVIDER + "- " + MUTED + "Abre o menu principal\n"
            + TEXT + "/clan criar " + DIVIDER + "- " + MUTED + "Cria um novo clã\n"
            + TEXT + "/clan convidar <jogador> " + DIVIDER + "- " + MUTED + "Convida um jogador\n"
            + TEXT + "/clan aceitar " + DIVIDER + "- " + MUTED + "Aceita convites e pedidos\n"
            + TEXT + "/clan rejeitar " + DIVIDER + "- " + MUTED + "Rejeita convites e pedidos\n"
            + TEXT + "/clan sair " + DIVIDER + "- " + MUTED + "Sai do seu clã\n"
            + TEXT + "/clan banco <depositar|sacar> <valor> " + DIVIDER + "- " + MUTED + "Banco do clã\n"
            + TEXT + "/clan aliado <adicionar|remover> <tag> " + DIVIDER + "- " + MUTED + "Gerencia aliados\n"
            + TEXT + "/clan rival <adicionar|remover> <tag> " + DIVIDER + "- " + MUTED + "Gerencia rivais\n"
            + TEXT + "/clan editar " + DIVIDER + "- " + MUTED + "Edita tag, descrição e liderança\n"
            + TEXT + "/c <mensagem> " + DIVIDER + "- " + MUTED + "Chat do clã";

    private ClanCommandsDialog() {
    }

    public static void open(Player player) {
        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Comandos")
                .multiActionColumns(1);
        dialogBody(dialog, BODY);
        exitBack(dialog, ClanDialog::open);
        dialog.show(player);
    }
}