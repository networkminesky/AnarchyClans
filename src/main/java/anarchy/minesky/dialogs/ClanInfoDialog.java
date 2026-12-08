package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.utils.ClanSecurity;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;
import org.bukkit.entity.Player;

import java.util.OptionalInt;
import java.util.stream.Collectors;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanInfoDialog {

    public static void open(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());

        if (clan == null) {
            ClanCreateDialog.open(player);
            return;
        }

        final String clanId = clan.getId();
        boolean isLeader = ClanRoles.isLeaders(clan.getRole(player.getUniqueId()));

        String body = TEXT + clan.getName() + " " + tagBracket(clan.getTag()) + "\n"
                + TEXT + "Saldo: " + POSITIVE + formatMoney(clan.getBalance()) + pipe()
                + TEXT + "Membros: " + TEXT + membersCount(clan);

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Meu clã")
                .multiActionColumns(1);
        dialogBody(dialog, body);

        dialog.button(button("Membros " + MUTED + "(" + membersCount(clan) + ")", TEXT, p -> {
            if (ClanDialogGuards.requireMember(p, clanId) != null) {
                ClanMembersDialog.open(p);
            }
        }));
        dialog.button(button("Banco do clã", TEXT, p -> {
            Clan current = ClanDialogGuards.requireMember(p, clanId);
            if (current != null) {
                openBankDialog(p, current);
            }
        }));
        dialog.button(button("Aliados e rivais", TEXT, p -> {
            Clan current = ClanDialogGuards.requireMember(p, clanId);
            if (current != null && ClanDialogGuards.requireRole(p, current, role -> ClanRoles.isLeaders(role))) {
                openRelationsDialog(p, current);
            }
        }));
        if (isLeader) {
            dialog.button(button("Editar clã", TEXT, p -> {
                if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                    ClanEditDialog.open(p);
                }
            }));
        }

        if (isLeader) {
            dialog.button(button("Desfazer clã", DANGER, p -> {
                if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                    p.performCommand("clan acabar");
                }
            }));
        } else {
            dialog.button(button("Sair do clã", DANGER, p -> {
                if (ClanDialogGuards.requireMember(p, clanId) != null) {
                    p.performCommand("clan sair");
                }
            }));
        }

        exitBack(dialog, ClanDialog::open);
        dialog.show(player);
    }

    public static void openBankDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        String body = TEXT + "Saldo atual: " + POSITIVE + formatMoney(clan.getBalance()) + "\n"
                + MUTED + "Informe o valor no campo abaixo";

        MineSkyDialog.Builder bank = MineSkyDialog.builder()
                .title(TITLE_SUB + "Banco do clã")
                .multiActionColumns(2);
        dialogBody(bank, body);
        bank.textInput("bank_amount", "Valor", "Ex: 500", "")
                .button(inputButton("Depositar", POSITIVE, (p, response) -> {
                    Clan current = ClanDialogGuards.requireMember(p, clanId);
                    if (current == null) {
                        return;
                    }
                    OptionalInt amount = ClanSecurity.parseBankAmount(response.getText("bank_amount"));
                    if (amount.isEmpty()) {
                        notifyError(p, ClanMessages.ERR_NUMERIC_AMOUNT);
                        return;
                    }
                    p.performCommand("clan banco depositar " + amount.getAsInt());
                }))
                .button(inputButton("Sacar", DANGER, (p, response) -> {
                    Clan current = ClanDialogGuards.requireMember(p, clanId);
                    if (current == null || !ClanDialogGuards.requireRole(p, current, role -> ClanRoles.isLeaders(role))) {
                        return;
                    }
                    OptionalInt amount = ClanSecurity.parseBankAmount(response.getText("bank_amount"));
                    if (amount.isEmpty()) {
                        notifyError(p, ClanMessages.ERR_NUMERIC_AMOUNT);
                        return;
                    }
                    p.performCommand("clan banco sacar " + amount.getAsInt());
                }));
        exitBack(bank, ClanInfoDialog::open);
        bank.show(player);
    }

    public static void openRelationsDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        StringBuilder body = new StringBuilder();

        if (!clan.getAllies().isEmpty()) {
            String allies = clan.getAllies().stream()
                    .map(ClanHandler::getClanByID)
                    .filter(c -> c != null)
                    .map(c -> Utils.getTag(c.getTag()))
                    .collect(Collectors.joining(", "));
            body.append(TEXT).append("Aliados: ").append(MUTED).append(allies).append("\n");
        }
        if (!clan.getRivals().isEmpty()) {
            String rivals = clan.getRivals().stream()
                    .map(ClanHandler::getClanByID)
                    .filter(c -> c != null)
                    .map(c -> Utils.getTag(c.getTag()))
                    .collect(Collectors.joining(", "));
            body.append(TEXT).append("Rivais: ").append(MUTED).append(rivals).append("\n");
        }
        if (body.isEmpty()) {
            body.append(MUTED).append("Informe a tag do clã alvo abaixo");
        } else {
            body.append(MUTED).append("Informe a tag do clã alvo abaixo");
        }

        MineSkyDialog.Builder relations = MineSkyDialog.builder()
                .title(TITLE_SUB + "Aliados e rivais")
                .multiActionColumns(2);
        dialogBody(relations, body.toString());
        relations.textInput("target_tag", "Tag do clã", "Ex: SANC", "")
                .button(inputButton("+ Aliado", POSITIVE, (p, res) -> executeRelationCommand(p, clanId, "aliado adicionar", res.getText("target_tag"))))
                .button(inputButton("- Aliado", MUTED, (p, res) -> executeRelationCommand(p, clanId, "aliado remover", res.getText("target_tag"))))
                .button(inputButton("+ Rival", DANGER, (p, res) -> executeRelationCommand(p, clanId, "rival adicionar", res.getText("target_tag"))))
                .button(inputButton("- Rival", MUTED, (p, res) -> executeRelationCommand(p, clanId, "rival remover", res.getText("target_tag"))));
        exitBack(relations, ClanInfoDialog::open);
        relations.show(player);
    }

    private static void executeRelationCommand(Player player, String clanId, String subCommand, String tag) {
        Clan current = ClanDialogGuards.requireMember(player, clanId);
        if (current == null || !ClanDialogGuards.requireRole(player, current, role -> ClanRoles.isLeaders(role))) {
            return;
        }
        if (tag == null || tag.isBlank()) {
            notifyError(player, ClanMessages.ERR_TARGET_TAG_REQUIRED);
            return;
        }
        String cleaned = ClanSecurity.stripFormatting(tag.trim());
        if (cleaned.isBlank()) {
            notifyError(player, ClanMessages.ERR_INVALID_TAG);
            return;
        }
        player.performCommand("clan " + subCommand + " " + cleaned);
    }

    public static void openMainMenu(Player player) {
        open(player);
    }
}