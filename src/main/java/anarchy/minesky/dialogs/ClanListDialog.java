package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanListDialog {

    private static final int CLANS_PER_PAGE = 8;

    public static void open(Player player) {
        open(player, 1);
    }

    public static void open(Player player, int page) {
        List<Clan> clans = new ArrayList<>(ClanHandler.getClans().values());
        clans.sort((a, b) -> Integer.compare(b.getLevel(), a.getLevel()));

        if (clans.isEmpty()) {
            MineSkyDialog.Builder empty = MineSkyDialog.builder()
                    .title(TITLE_SUB + "Clãs")
                    .multiActionColumns(1);
            dialogBody(empty, MUTED + "Nenhum clã registrado.\n" + MUTED + "Seja o primeiro a criar um.");
            if (ClanDialogGuards.canCreateClan(player)) {
                empty.button(button("Criar clã", POSITIVE, ClanCreateDialog::open));
            }
            exitBack(empty, ClanDialog::open);
            empty.show(player);
            return;
        }

        int totalClans = clans.size();
        int totalPages = (int) Math.ceil((double) totalClans / CLANS_PER_PAGE);
        int currentPage = Math.max(1, Math.min(page, totalPages));

        int start = (currentPage - 1) * CLANS_PER_PAGE;
        int end = Math.min(start + CLANS_PER_PAGE, totalClans);

        String body = TEXT + "Total: " + POSITIVE + totalClans + pipe() + MUTED + "Toque para inspecionar";

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(pageTitle("Clãs", currentPage, totalPages))
                .multiActionColumns(1);
        dialogBody(dialog, body);

        for (int i = start; i < end; i++) {
            Clan c = clans.get(i);
            String label = TEXT + c.getName() + " " + tagBracket(c.getTag())
                    + " " + MUTED + "(" + membersCount(c) + ")";

            dialog.button(DialogButton.builder()
                    .label(label)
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

        String allies = clan.getAllies().stream()
                .map(ClanHandler::getClanByID)
                .filter(c -> c != null)
                .map(c -> Utils.getTag(c.getTag()))
                .collect(Collectors.joining(", "));
        if (allies.isEmpty()) {
            allies = "Nenhum";
        }

        String rivals = clan.getRivals().stream()
                .map(ClanHandler::getClanByID)
                .filter(c -> c != null)
                .map(c -> Utils.getTag(c.getTag()))
                .collect(Collectors.joining(", "));
        if (rivals.isEmpty()) {
            rivals = "Nenhum";
        }

        String body = TEXT + "Tag: " + MUTED + Utils.getTag(clan.getTag()) + "\n"
                + TEXT + "Líder: " + MUTED + leaderName + "\n"
                + TEXT + "Membros: " + MUTED + membersCount(clan) + "\n"
                + TEXT + "Aliados: " + MUTED + allies + "\n"
                + TEXT + "Rivais: " + MUTED + rivals;

        MineSkyDialog.Builder view = MineSkyDialog.builder()
                .title(TITLE_SUB + clan.getName())
                .multiActionColumns(1);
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