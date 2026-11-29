package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.data.MemberData;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.*;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class PlayerListDialog {
    private static final int PLAYERS_PER_PAGE = 5;

    public static void open(Player player) {
        open(player, 1);
    }

    public static void open(Player player, int page) {
        List<PlayerEntry> entries = buildPlayerRanking();

        if (entries.isEmpty()) {
            MineSkyDialog.Builder empty = MineSkyDialog.builder()
                    .title(sc(TEXT, "Jogadores"));
            dialogBody(empty, sc(MUTED, "Nenhum jogador registrado no momento."));
            exitBack(empty, ClanDialog::open);
            empty.show(player);
            return;
        }

        int totalPlayers = entries.size();
        int totalPages = (int) Math.ceil((double) totalPlayers / PLAYERS_PER_PAGE);
        int currentPage = Math.max(1, Math.min(page, totalPages));

        int start = (currentPage - 1) * PLAYERS_PER_PAGE;
        int end = Math.min(start + PLAYERS_PER_PAGE, totalPlayers);

        String body = sc(MUTED, "Ranking")
                + c(DIVIDER, " • ")
                + c(TEXT, String.valueOf(totalPlayers) + " ")
                + sc(MUTED, "jogadores")
                + "\n"
                + sc(MUTED, "Passe o mouse para ver detalhes");

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(pageTitle("Jogadores", currentPage, totalPages))
                .multiActionColumns(2);
        dialogBody(dialog, body);

        for (int i = start; i < end; i++) {
            PlayerEntry pe = entries.get(i);
            int rank = i + 1;

            String label = c(ACCENT, "#" + rank + " ")
                    + c(TEXT, pe.name);
            if (pe.clan != null) {
                label += " " + tagBracket(pe.clan.getTag());
            }

            String clanLine = pe.clan != null
                    ? c(TEXT, pe.clan.getName() + " ") + tagBracket(pe.clan.getTag())
                    : c(DANGER, "Sem Clã");
            String role = pe.role != null ? ClanRoles.getLabelRole(pe.role) : "Nenhum";

            String tooltip = c(TEXT, pe.name)
                    + "\n" + sc(MUTED, "Clã: ") + clanLine
                    + "\n" + sc(MUTED, "Cargo: ") + c(TEXT, role)
                    + "\n" + sc(MUTED, "Kills: ") + c(POSITIVE, String.valueOf(pe.kills))
                    + "\n" + sc(ACCENT, "Clique para ver o perfil");

            dialog.button(DialogButton.builder()
                    .label(label)
                    .tooltip(tooltip)
                    .width(BUTTON_WIDTH)
                    .onClick(p -> openPlayerProfile(p, pe, currentPage))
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

    public static void openPlayerProfile(Player viewer, PlayerEntry target, int returnPage) {
        String clanLine = target.clan != null
                ? c(TEXT, target.clan.getName() + " ") + tagBracket(target.clan.getTag())
                : c(DANGER, "Sem Clã");
        String role = target.role != null ? ClanRoles.getLabelRole(target.role) : "Nenhum";
        String status = target.isOnline ? c(POSITIVE, "Online") : c(DANGER, "Offline");

        String line1 = c(TEXT, target.name) + c(DIVIDER, " • ") + status;
        String line2 = sc(MUTED, "Clã: ") + clanLine;
        String line3 = sc(MUTED, "Cargo: ") + c(TEXT, role)
                + c(DIVIDER, "  •  ")
                + sc(MUTED, "Kills: ") + c(POSITIVE, String.valueOf(target.kills));
        String body = line1 + "\n" + line2 + "\n" + line3;

        MineSkyDialog.Builder profile = MineSkyDialog.builder()
                .title(sc(TEXT, "Perfil") + c(MUTED, " · ") + c(TEXT, target.name));
        dialogBody(profile, body);
        exitBack(profile, p -> open(p, returnPage));
        profile.show(viewer);
    }

    private static List<PlayerEntry> buildPlayerRanking() {
        Map<UUID, PlayerEntry> map = new HashMap<>();

        for (Clan clan : ClanHandler.getClans().values()) {
            for (Map.Entry<UUID, MemberData> entry : clan.getMembers().entrySet()) {
                UUID uuid = entry.getKey();
                MemberData data = entry.getValue();
                OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
                String name = op.getName() != null ? op.getName() : "Desconhecido";

                map.put(uuid, new PlayerEntry(uuid, name, clan, data.getRole(), data.getKills(), op.isOnline()));
            }
        }

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (!map.containsKey(online.getUniqueId())) {
                map.put(online.getUniqueId(), new PlayerEntry(
                        online.getUniqueId(),
                        online.getName(),
                        null,
                        null,
                        0,
                        true
                ));
            }
        }

        List<PlayerEntry> list = new ArrayList<>(map.values());
        list.sort(Comparator
                .comparingInt(PlayerEntry::getKills).reversed()
                .thenComparing(PlayerEntry::isOnline).reversed()
        );

        return list;
    }

    public static class PlayerEntry {
        private final UUID uuid;
        private final String name;
        private final Clan clan;
        private final ClanRoles role;
        private final int kills;
        private final boolean isOnline;

        public PlayerEntry(UUID uuid, String name, Clan clan, ClanRoles role, int kills, boolean isOnline) {
            this.uuid = uuid;
            this.name = name;
            this.clan = clan;
            this.role = role;
            this.kills = kills;
            this.isOnline = isOnline;
        }

        public int getKills() {
            return kills;
        }

        public boolean isOnline() {
            return isOnline;
        }
    }

    public static void openMainMenu(Player player) {
        open(player, 1);
    }

    public static void openMainMenu(Player player, int page) {
        open(player, page);
    }
}