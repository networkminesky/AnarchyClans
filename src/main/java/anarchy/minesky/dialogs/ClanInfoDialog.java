package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.utils.ClanSecurity;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.OptionalInt;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanInfoDialog {

    public static void open(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());

        if (clan == null) {
            ClanCreateDialog.open(player);
            return;
        }

        final String clanId = clan.getId();

        OfflinePlayer leader = Bukkit.getOfflinePlayer(clan.getLeader());
        String leaderName = leader.getName() != null ? leader.getName() : "Desconhecido";
        String line1 = c(TEXT, clan.getName() + " ") + tagBracket(clan.getTag());
        String line2 = sc(POSITIVE, "Nível ") + c(POSITIVE, String.valueOf(clan.getLevel()))
                + sc(MUTED, " (" + formatCompact(clan.getXp()) + "/" + formatCompact(clan.xpRequiredForNextLevel()) + " ")
                + sc(MUTED, "xp") + c(MUTED, ")");
        String line3 = sc(MUTED, "Líder ") + c(TEXT, leaderName)
                + divider()
                + sc(MUTED, "Membros ") + c(TEXT, membersCount(clan));
        String line4 = sc(MUTED, "Banco ") + c(POSITIVE, formatMoney(clan.getBalance()))
                + divider()
                + sc(MUTED, "Aliados ") + c(ACCENT, String.valueOf(clan.getAllies().size()))
                + divider()
                + sc(MUTED, "Rivais ") + c(DANGER, String.valueOf(clan.getRivals().size()));

        String body = line1 + "\n" + line2 + "\n" + line3 + "\n" + line4;
        String title = sc(TEXT, "Gerenciar Clã ") + tagBracket(clan.getTag());

        String bankLabel = sc(POSITIVE, "Banco") + c(POSITIVE, " (" + formatMoney(clan.getBalance()) + ")");

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(title)
                .multiActionColumns(2);
        dialogBody(dialog, body);

        dialog.button(button("Membros", TEXT, p -> {
            if (ClanDialogGuards.requireMember(p, clanId) != null) {
                ClanMembersDialog.open(p);
            }
        }));
        dialog.button(button("Editar", TEXT, p -> {
            if (ClanDialogGuards.requireMember(p, clanId) != null) {
                p.performCommand("clan editar");
            }
        }));
        dialog.button(DialogButton.builder()
                .label(bankLabel)
                .width(BUTTON_WIDTH)
                .onClick(p -> {
                    Clan current = ClanDialogGuards.requireMember(p, clanId);
                    if (current != null) {
                        openBankDialog(p, current);
                    }
                })
                .build());
        dialog.button(button("Aliados & Rivais", ACCENT, p -> {
            Clan current = ClanDialogGuards.requireMember(p, clanId);
            if (current != null && ClanDialogGuards.requireRole(p, current, role -> ClanRoles.isLeaders(role))) {
                openRelationsDialog(p, current);
            }
        }));
        dialog.button(button("Abandonar Clã", DANGER, p -> {
            if (ClanDialogGuards.requireMember(p, clanId) != null) {
                p.performCommand("clan sair");
            }
        }));
        dialog.button(button("Dissolver Clã", DANGER, p -> {
            Clan current = ClanDialogGuards.requireMember(p, clanId);
            if (current != null && ClanDialogGuards.requireRole(p, current, role -> ClanRoles.isLeaders(role))) {
                p.performCommand("clan acabar");
            }
        }));

        exitBack(dialog, ClanDialog::open);
        dialog.show(player);
    }

    public static void openBankDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        String body = sc(MUTED, "Saldo: ") + c(POSITIVE, formatMoney(clan.getBalance()))
                + "\n" + sc(MUTED, "Informe o valor no campo abaixo.");

        MineSkyDialog.Builder bank = MineSkyDialog.builder()
                .title(sc(TEXT, "Banco do Clã"))
                .multiActionColumns(2);
        dialogBody(bank, body);
        bank
                .textInput("amount", sc(TEXT, "Valor"), "Ex: 1000", "")
                .button(inputButton("Depositar", POSITIVE, (p, response) -> {
                    Clan current = ClanDialogGuards.requireMember(p, clanId);
                    if (current == null) {
                        return;
                    }
                    OptionalInt amount = ClanSecurity.parseBankAmount(response.getText("amount"));
                    if (amount.isEmpty()) {
                        return;
                    }
                    p.performCommand("clan banco depositar " + amount.getAsInt());
                }))
                .button(inputButton("Sacar", DANGER, (p, response) -> {
                    Clan current = ClanDialogGuards.requireMember(p, clanId);
                    if (current == null || !ClanDialogGuards.requireRole(p, current, role -> ClanRoles.isLeaders(role))) {
                        return;
                    }
                    OptionalInt amount = ClanSecurity.parseBankAmount(response.getText("amount"));
                    if (amount.isEmpty()) {
                        return;
                    }
                    p.performCommand("clan banco sacar " + amount.getAsInt());
                }));
        exitBack(bank, ClanInfoDialog::open);
        bank.show(player);
    }

    public static void openRelationsDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        String body = sc(MUTED, "Informe a tag do clã alvo.");

        MineSkyDialog.Builder relations = MineSkyDialog.builder()
                .title(sc(ACCENT, "Aliados & Rivais"))
                .multiActionColumns(2);
        dialogBody(relations, body);
        relations
                .textInput("tag", sc(TEXT, "Tag do Clã"), "Ex: TAG", "")
                .button(inputButton("+ Aliado", ACCENT, (p, res) -> executeRelationCommand(p, clanId, "aliado adicionar", res.getText("tag"))))
                .button(inputButton("- Aliado", MUTED, (p, res) -> executeRelationCommand(p, clanId, "aliado remover", res.getText("tag"))))
                .button(inputButton("+ Rival", DANGER, (p, res) -> executeRelationCommand(p, clanId, "rival adicionar", res.getText("tag"))))
                .button(inputButton("- Rival", MUTED, (p, res) -> executeRelationCommand(p, clanId, "rival remover", res.getText("tag"))));
        exitBack(relations, ClanInfoDialog::open);
        relations.show(player);
    }

    private static void executeRelationCommand(Player player, String clanId, String subCommand, String tag) {
        Clan current = ClanDialogGuards.requireMember(player, clanId);
        if (current == null || !ClanDialogGuards.requireRole(player, current, role -> ClanRoles.isLeaders(role))) {
            return;
        }
        if (tag != null && !tag.isBlank()) {
            String cleaned = ClanSecurity.stripFormatting(tag.trim());
            if (!cleaned.isBlank()) {
                player.performCommand("clan " + subCommand + " " + cleaned);
            }
        }
    }

    public static void openMainMenu(Player player) {
        open(player);
    }
}