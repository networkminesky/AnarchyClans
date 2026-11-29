package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.handlers.ClanHandler;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanListDialog {

    private static final int CLANS_PER_PAGE = 5;

    public static void open(Player player) {
        open(player, 1);
    }

    public static void open(Player player, int page) {
        List<Clan> clans = new ArrayList<>(ClanHandler.getClans().values());
        clans.sort((a, b) -> Integer.compare(b.getLevel(), a.getLevel()));

        if (clans.isEmpty()) {
            MineSkyDialog.Builder empty = MineSkyDialog.builder()
                    .title(sc(TEXT, "Clãs"))
                    .multiActionColumns(2);
            dialogBody(empty, sc(MUTED, "Nenhum clã registrado.") + "\n" + sc(MUTED, "Seja o primeiro a fundar um."));
            empty.button(button("Fundar Clã", POSITIVE, ClanCreateDialog::open));
            exitBack(empty, ClanDialog::open);
            empty.show(player);
            return;
        }

        int totalClans = clans.size();
        int totalPages = (int) Math.ceil((double) totalClans / CLANS_PER_PAGE);
        int currentPage = Math.max(1, Math.min(page, totalPages));

        int start = (currentPage - 1) * CLANS_PER_PAGE;
        int end = Math.min(start + CLANS_PER_PAGE, totalClans);

        String body = sc(MUTED, "Clãs")
                + c(DIVIDER, " • ")
                + c(TEXT, String.valueOf(totalClans) + " ")
                + sc(MUTED, "no total")
                + "\n"
                + sc(MUTED, "Toque para inspecionar");

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(pageTitle("Clãs", currentPage, totalPages))
                .multiActionColumns(2);
        dialogBody(dialog, body);

        for (int i = start; i < end; i++) {
            Clan c = clans.get(i);
            OfflinePlayer leader = Bukkit.getOfflinePlayer(c.getLeader());
            String leaderName = leader.getName() != null ? leader.getName() : "Desconhecido";

            String label = c(TEXT, c.getName() + " ")
                    + tagBracket(c.getTag())
                    + c(MUTED, " • " + membersCount(c));

            String tooltip = c(TEXT, c.getName() + " ") + tagBracket(c.getTag())
                    + "\n" + sc(MUTED, "Nível: ") + c(POSITIVE, String.valueOf(c.getLevel()))
                    + "\n" + sc(MUTED, "Líder: ") + c(TEXT, leaderName)
                    + "\n" + sc(MUTED, "Membros: ") + c(TEXT, membersCount(c))
                    + "\n" + sc(ACCENT, "Clique para inspecionar");

            dialog.button(DialogButton.builder()
                    .label(label)
                    .tooltip(tooltip)
                    .width(BUTTON_WIDTH)
                    .onClick(p -> openClanView(p, c, currentPage))
                    .build());
        }

        if (currentPage > 1) {
            dialog.button(pagePrev(p -> open(p, currentPage - 1)));
        }
        if (currentPage < totalPages) {
            dialog.button(pageNext(p -> open(p, currentPage + 1)));
        }

        exitBack(dialog, ClanDialog::open);
        dialog.show(player);
    }

    public static void openClanView(Player player, Clan clan, int returnPage) {
        OfflinePlayer leader = Bukkit.getOfflinePlayer(clan.getLeader());
        String leaderName = leader.getName() != null ? leader.getName() : "Desconhecido";
        String description = clan.getDescription() != null && !clan.getDescription().isBlank()
                ? clan.getDescription()
                : null;

        String line1 = c(TEXT, clan.getName() + " ") + tagBracket(clan.getTag())
                + divider()
                + sc(POSITIVE, "Nível ") + c(POSITIVE, String.valueOf(clan.getLevel()));

        String line2 = sc(MUTED, "Líder ") + c(TEXT, leaderName)
                + pipe()
                + sc(MUTED, "Membros ") + c(TEXT, membersCount(clan));

        String line3 = sc(MUTED, "Aliados ") + c(ACCENT, String.valueOf(clan.getAllies().size()))
                + pipe()
                + sc(MUTED, "Rivais ") + c(DANGER, String.valueOf(clan.getRivals().size()));

        String body = line1 + "\n" + line2 + "\n" + line3;
        if (description != null) {
            body += "\n" + sc(MUTED, "Descrição: ") + c(TEXT, description);
        }

        MineSkyDialog.Builder view = MineSkyDialog.builder()
                .title(sc(TEXT, "Clã ") + tagBracket(clan.getTag()));
        dialogBody(view, body);
        exitBack(view, p -> open(p, returnPage));
        view.show(player);
    }

    public static void openMainMenu(Player player) {
        open(player, 1);
    }

    public static void openMainMenu(Player player, int page) {
        open(player, page);
    }
}