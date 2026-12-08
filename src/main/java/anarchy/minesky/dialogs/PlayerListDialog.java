package anarchy.minesky.dialogs;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.data.Clan;
import anarchy.minesky.database.PlayerDataManager;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyVanishHook;
import anarchy.minesky.utils.ClanStatsManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class PlayerListDialog {
    private static final int PLAYERS_PER_PAGE = 8;

    private PlayerListDialog() {
    }

    public static void open(Player player) {
        open(player, 1);
    }

    public static int countRankedPlayers(Player viewer) {
        return buildPlayerRanking(viewer, AnarchyClans.getInstance().getPlayerData().getRegistrySnapshot()).size();
    }

    public static void open(Player player, int page) {
        PlayerDataManager playerData = AnarchyClans.getInstance().getPlayerData();
        playerData.loadRegistrySnapshot(() -> {
            List<PlayerEntry> entries = buildPlayerRanking(player, playerData.getRegistrySnapshot());
            runOnPlayer(player, () -> renderPage(player, page, entries));
        });
    }

    private static void renderPage(Player player, int page, List<PlayerEntry> entries) {
        if (entries.isEmpty()) {
            MineSkyDialog.Builder empty = MineSkyDialog.builder()
                    .title(TITLE_SUB + "Jogadores")
                    .multiActionColumns(1);
            dialogBody(empty, MUTED + "Nenhum jogador registrado no momento.");
            exitBack(empty, ClanDialog::open);
            empty.show(player);
            return;
        }

        int totalPlayers = entries.size();
        int totalPages = (int) Math.ceil((double) totalPlayers / PLAYERS_PER_PAGE);
        int currentPage = Math.max(1, Math.min(page, totalPages));

        int start = (currentPage - 1) * PLAYERS_PER_PAGE;
        int end = Math.min(start + PLAYERS_PER_PAGE, totalPlayers);

        String body = TEXT + "Ranking por KDR: " + POSITIVE + totalPlayers + pipe() + MUTED + "Passe o mouse para detalhes";

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(pageTitle("Jogadores", currentPage, totalPages))
                .multiActionColumns(1);
        dialogBody(dialog, body);

        for (int i = start; i < end; i++) {
            PlayerEntry pe = entries.get(i);
            int rank = i + 1;

            String label = MUTED + "#" + rank + " " + TEXT + pe.name;
            if (pe.clan != null) {
                label += " " + tagBracket(pe.clan.getTag());
            }
            label += " " + DIVIDER + "• " + MUTED + "KDR: " + TEXT + pe.kdrFormatted;

            String clanLine = pe.clan != null
                    ? TEXT + pe.clan.getName() + " " + tagBracket(pe.clan.getTag())
                    : MUTED + "Sem clã";
            String role = pe.role != null ? ClanRoles.getLabelRole(pe.role) : "Nenhum";
            String status = pe.isOnline ? POSITIVE + "Online" : MUTED + "Offline";
            String tooltip = TEXT + pe.name + "\n"
                    + TEXT + "Status: " + status + "\n"
                    + TEXT + "Clã: " + clanLine + "\n"
                    + TEXT + "Cargo: " + MUTED + role + "\n"
                    + TEXT + "KDR: " + POSITIVE + pe.kdrFormatted + pipe()
                    + TEXT + "Kills: " + POSITIVE + pe.kills + pipe()
                    + TEXT + "Mortes: " + MUTED + pe.deaths;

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
                ? TEXT + target.clan.getName() + " " + tagBracket(target.clan.getTag())
                : MUTED + "Sem clã";
        String role = target.role != null ? ClanRoles.getLabelRole(target.role) : "Nenhum";
        String status = target.isOnline ? POSITIVE + "Online" : MUTED + "Offline";

        String body = TEXT + target.name + pipe() + status + "\n"
                + TEXT + "Clã: " + clanLine + "\n"
                + TEXT + "Cargo: " + MUTED + role + "\n"
                + TEXT + "KDR: " + POSITIVE + target.kdrFormatted + pipe()
                + TEXT + "Kills: " + POSITIVE + target.kills + pipe()
                + TEXT + "Mortes: " + MUTED + target.deaths;

        MineSkyDialog.Builder profile = MineSkyDialog.builder()
                .title(TITLE_SUB + target.name)
                .multiActionColumns(1);
        dialogBody(profile, body);
        exitBack(profile, p -> open(p, returnPage));
        profile.show(viewer);
    }

    private static List<PlayerEntry> buildPlayerRanking(Player viewer, List<PlayerDataManager.PlayerProfile> profiles) {
        List<PlayerEntry> list = new ArrayList<>();

        for (PlayerDataManager.PlayerProfile profile : profiles) {
            UUID uuid = profile.uuid();
            if (!AnarchyVanishHook.isVisibleTo(viewer, uuid)) {
                continue;
            }

            Clan clan = ClanHandler.getClanByPlayer(uuid);
            ClanRoles role = clan != null ? clan.getRole(uuid) : null;
            String name = resolveDisplayName(uuid, profile.nickname());
            boolean online = Bukkit.getPlayer(uuid) != null;
            double kdr = ClanStatsManager.calculateKdr(profile.kills(), profile.deaths());
            String kdrFormatted = PlayerDataManager.formatKdr(profile.kills(), profile.deaths());

            list.add(new PlayerEntry(uuid, name, clan, role, profile.kills(), profile.deaths(), kdr, kdrFormatted, online));
        }

        list.sort(Comparator
                .comparingDouble(PlayerEntry::getKdr).reversed()
                .thenComparingInt(PlayerEntry::getKills).reversed()
                .thenComparing(e -> e.name, String.CASE_INSENSITIVE_ORDER));

        return list;
    }

    private static String resolveDisplayName(UUID uuid, String nickname) {
        if (nickname != null && !nickname.isEmpty() && !"Desconhecido".equals(nickname)) {
            return nickname;
        }
        return AnarchyClans.getInstance().getPlayerData().getNicknameSync(uuid);
    }

    public static class PlayerEntry {
        private final UUID uuid;
        private final String name;
        private final Clan clan;
        private final ClanRoles role;
        private final int kills;
        private final int deaths;
        private final double kdr;
        private final String kdrFormatted;
        private final boolean isOnline;

        public PlayerEntry(UUID uuid, String name, Clan clan, ClanRoles role,
                           int kills, int deaths, double kdr, String kdrFormatted, boolean isOnline) {
            this.uuid = uuid;
            this.name = name;
            this.clan = clan;
            this.role = role;
            this.kills = kills;
            this.deaths = deaths;
            this.kdr = kdr;
            this.kdrFormatted = kdrFormatted;
            this.isOnline = isOnline;
        }

        public double getKdr() {
            return kdr;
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