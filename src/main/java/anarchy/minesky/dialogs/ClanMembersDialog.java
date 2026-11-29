package anarchy.minesky.dialogs;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.data.Clan;
import anarchy.minesky.data.MemberData;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyVanishHook;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public final class ClanMembersDialog {

    private static final int MEMBERS_PER_PAGE = 8;
    private static final DateTimeFormatter JOINED_FORMAT = DateTimeFormatter
            .ofPattern("dd/MM/yyyy HH:mm", Locale.forLanguageTag("pt-BR"))
            .withZone(ZoneId.of("America/Sao_Paulo"));

    private ClanMembersDialog() {
    }

    public static void open(Player viewer) {
        Clan clan = ClanHandler.getClanByPlayer(viewer.getUniqueId());
        if (clan == null) {
            FeedbackAPI.display(viewer, "&cVocê não pertence a um clã.", FeedbackPriority.HIGH);
            return;
        }
        openList(viewer, clan.getId(), 1);
    }

    public static void openList(Player viewer, String clanId, int page) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        List<MemberEntry> members = buildSortedMembers(clan);
        int totalPages = Math.max(1, (int) Math.ceil((double) members.size() / MEMBERS_PER_PAGE));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int start = (currentPage - 1) * MEMBERS_PER_PAGE;
        int end = Math.min(start + MEMBERS_PER_PAGE, members.size());

        String line1 = c(TEXT, clan.getName() + " ") + tagBracket(clan.getTag())
                + c(DIVIDER, " • ")
                + c(TEXT, membersCount(clan) + " ")
                + sc(MUTED, "membros");
        String line2 = sc(MUTED, "Toque para gerenciar");

        String title = sc(TEXT, "Membros ") + tagBracket(clan.getTag());
        if (totalPages > 1) {
            title += c(MUTED, " (" + currentPage + "/" + totalPages + ")");
        }

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(title)
                .multiActionColumns(2);
        dialogBody(dialog, line1 + "\n" + line2);

        for (int i = start; i < end; i++) {
            MemberEntry entry = members.get(i);
            dialog.button(buildMemberListButton(viewer, clan, entry, clanId, currentPage));
        }

        if (currentPage > 1) {
            dialog.button(gridNavButton("← Anterior", p -> openList(p, clanId, currentPage - 1)));
        }
        if (currentPage < totalPages) {
            dialog.button(gridNavButton("Próxima →", p -> openList(p, clanId, currentPage + 1)));
        }

        exitBack(dialog, ClanInfoDialog::open);
        runOnPlayer(viewer, () -> dialog.show(viewer));
    }

    private static DialogButton buildMemberListButton(Player viewer, Clan clan, MemberEntry entry, String clanId, int returnPage) {
        String dot = entry.online ? c(POSITIVE, "● ") : c(MUTED, "● ");
        String roleColor = entry.role == ClanRoles.LEADER ? ACCENT : MUTED;
        String label = dot + c(TEXT, entry.name + " ")
                + c(roleColor, "[" + tiny(entry.role.getLabel()) + "]");

        String status = entry.online ? c(POSITIVE, "Online") : c(MUTED, "Offline");
        boolean canManage = canManageMember(viewer, clan, entry.uuid, entry.role);
        String actionHint = canManage
                ? sc(ACCENT, "Clique para gerenciar")
                : sc(ACCENT, "Clique para ver detalhes");

        String tooltip = c(TEXT, "&l" + entry.name + "&r")
                + divider()
                + status
                + "\n"
                + sc(MUTED, "Cargo: ") + c(TEXT, entry.role.getLabel())
                + "\n"
                + sc(MUTED, "Kills: ") + c(POSITIVE, String.valueOf(entry.kills))
                + "\n"
                + sc(MUTED, "Membro desde: ") + c(TEXT, formatJoinedAt(entry.joinedAt))
                + "\n"
                + actionHint;

        return DialogButton.builder()
                .label(label)
                .tooltip(tooltip)
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(p -> {
                    if (ClanDialogGuards.requireMember(p, clanId) != null) {
                        openManage(p, clanId, entry.uuid, returnPage);
                    }
                })
                .build();
    }

    private static DialogButton gridNavButton(String staticLabel, java.util.function.Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(sc(MUTED, staticLabel))
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(onClick)
                .build();
    }

    private static boolean canManageMember(Player viewer, Clan clan, UUID targetUuid, ClanRoles targetRole) {
        if (viewer.getUniqueId().equals(targetUuid)) {
            return false;
        }
        ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
        return viewerRole != null && viewerRole.isHigherThan(targetRole);
    }

    public static void openManage(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        MemberData data = clan.getMemberData(targetUuid);
        if (data == null) {
            FeedbackAPI.display(viewer, "&cEste jogador não pertence mais ao clã.", FeedbackPriority.HIGH);
            runOnPlayer(viewer, () -> openList(viewer, clanId, returnPage));
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
        String targetName = target.getName() != null ? target.getName() : "Desconhecido";
        boolean online = isMemberOnline(targetUuid);
        ClanRoles targetRole = data.getRole();
        String roleLabel = ClanRoles.getLabelRole(targetRole);

        String status = online ? c(POSITIVE, "Online") : c(MUTED, "Offline");
        String line1 = c(TEXT, targetName) + c(DIVIDER, " • ") + status;
        String line2 = sc(MUTED, "Cargo: ") + c(TEXT, roleLabel)
                + c(DIVIDER, "  •  ")
                + sc(MUTED, "Kills: ") + c(POSITIVE, String.valueOf(data.getKills()));
        String line3 = sc(MUTED, "Entrou: ") + c(TEXT, formatJoinedAtShort(data.getJoinedAt()));

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(sc(TEXT, "Membro • ") + c(ACCENT, targetName))
                .multiActionColumns(2);
        dialogBody(dialog, line1 + "\n" + line2 + "\n" + line3);

        boolean self = viewer.getUniqueId().equals(targetUuid);
        if (!self) {
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            if (viewerRole != null && viewerRole.isHigherThan(targetRole)) {
                ClanRoles nextRole = ClanRoles.roleAbove(targetRole);
                if (canShowPromote(viewerRole, targetRole, nextRole)) {
                    String nextLabel = nextRole.getLabel();
                    String promoteTooltip = sc(MUTED, "Promover para ") + c(TEXT, nextLabel);
                    dialog.button(DialogButton.builder()
                            .label(sc(POSITIVE, "Promover"))
                            .tooltip(promoteTooltip)
                            .width(BUTTON_WIDTH)
                            .closeOnClick(false)
                            .onClick(p -> handlePromote(p, clanId, targetUuid, returnPage))
                            .build());
                }
                if (canShowDemote(viewerRole, targetRole)) {
                    ClanRoles prevRole = ClanRoles.roleBelow(targetRole);
                    if (prevRole != null) {
                        String demoteTooltip = sc(MUTED, "Rebaixar para ") + c(TEXT, prevRole.getLabel());
                        dialog.button(DialogButton.builder()
                                .label(sc(ACCENT, "Rebaixar"))
                                .tooltip(demoteTooltip)
                                .width(BUTTON_WIDTH)
                                .closeOnClick(false)
                                .onClick(p -> handleDemote(p, clanId, targetUuid, returnPage))
                                .build());
                    }
                }
                if (canShowKick(viewerRole, targetRole, targetUuid, clan)) {
                    dialog.button(actionButton("Expulsar", DANGER, null, p -> openKickConfirm(p, clanId, targetUuid, returnPage)));
                }
            }
        }

        exitBack(dialog, p -> openList(p, clanId, returnPage));
        runOnPlayer(viewer, () -> dialog.show(viewer));
    }

    private static DialogButton actionButton(String label, String color, String tooltip, java.util.function.Consumer<Player> onClick) {
        DialogButton.Builder builder = DialogButton.builder()
                .label(sc(color, label))
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(onClick);
        if (tooltip != null) {
            builder.tooltip(tooltip.startsWith("&#") || tooltip.contains("&#") ? tooltip : sc(MUTED, tooltip));
        }
        return builder.build();
    }

    private static void openKickConfirm(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }
        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
        String targetName = target.getName() != null ? target.getName() : "Desconhecido";

        MineSkyDialog.Builder confirm = MineSkyDialog.builder()
                .title(sc(DANGER, "Expulsar ") + c(TEXT, targetName))
                .multiActionColumns(2);
        dialogBody(confirm, sc(MUTED, "Confirmar expulsão?"));
        confirm.button(confirmDanger("Confirmar", p -> handleKick(p, clanId, targetUuid, returnPage)));
        confirm.button(actionButton("Cancelar", TEXT, null, p -> openManage(p, clanId, targetUuid, returnPage)));
        exitBack(confirm, p -> openManage(p, clanId, targetUuid, returnPage));
        runOnPlayer(viewer, () -> confirm.show(viewer));
    }

    private static void handlePromote(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
        String targetName = target.getName() != null ? target.getName() : "Desconhecido";
        ClanRoles newRole;

        synchronized (clan) {
            if (!clan.getMembers().containsKey(viewer.getUniqueId()) || !clan.getMembers().containsKey(targetUuid)) {
                FeedbackAPI.display(viewer, "&cO contexto deste menu expirou.", FeedbackPriority.HIGH);
                return;
            }
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            ClanRoles targetRole = clan.getRole(targetUuid);
            ClanRoles next = ClanRoles.roleAbove(targetRole);
            if (!canShowPromote(viewerRole, targetRole, next) || !ClanRoles.canPromoteTo(viewerRole, targetRole, next)) {
                FeedbackAPI.display(viewer, "&cVocê não pode mais promover este membro.", FeedbackPriority.HIGH);
                runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
                return;
            }
            clan.getMemberData(targetUuid).setRole(next);
            newRole = next;
        }

        ClanHandler.saveClanImmediately(clan);
        String roleLabel = newRole.getLabel();
        AnarchyClans.l.info("[CLÃS] " + viewer.getName() + " promoveu " + targetName + " para " + roleLabel);
        ClanHandler.broadcastClanMessage(clan,
                "&f" + targetName + " &afoi promovido a &f" + roleLabel + "&a por &f" + viewer.getName() + "&a.");
        FeedbackAPI.display(viewer, "&aVocê promoveu &f" + targetName + " &apara &f" + roleLabel + "&a.");
        viewer.playSound(viewer.getLocation(), Sound.BLOCK_NOTE_BLOCK_BIT, 1f, 1f);
        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, "&aVocê foi promovido a &f" + roleLabel + "&a no clã!");
            targetOnline.playSound(targetOnline.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
        }
        runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
    }

    private static void handleDemote(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
        String targetName = target.getName() != null ? target.getName() : "Desconhecido";
        ClanRoles newRole;

        synchronized (clan) {
            if (!clan.getMembers().containsKey(viewer.getUniqueId()) || !clan.getMembers().containsKey(targetUuid)) {
                FeedbackAPI.display(viewer, "&cO contexto deste menu expirou.", FeedbackPriority.HIGH);
                return;
            }
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            ClanRoles targetRole = clan.getRole(targetUuid);
            ClanRoles prev = ClanRoles.roleBelow(targetRole);
            if (!canShowDemote(viewerRole, targetRole) || prev == null) {
                FeedbackAPI.display(viewer, "&cVocê não pode mais rebaixar este membro.", FeedbackPriority.HIGH);
                runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
                return;
            }
            if (targetRole == ClanRoles.LEADER) {
                FeedbackAPI.display(viewer, "&cVocê não pode rebaixar o líder.", FeedbackPriority.HIGH);
                return;
            }
            clan.getMemberData(targetUuid).setRole(prev);
            newRole = prev;
        }

        ClanHandler.saveClanImmediately(clan);
        String roleLabel = newRole.getLabel();
        AnarchyClans.l.info("[CLÃS] " + viewer.getName() + " rebaixou " + targetName + " para " + roleLabel);
        ClanHandler.broadcastClanMessage(clan,
                "&f" + targetName + " &cfoi rebaixado para &f" + roleLabel + "&c por &f" + viewer.getName() + "&c.");
        FeedbackAPI.display(viewer, "&aVocê rebaixou &f" + targetName + " &apara &f" + roleLabel + "&a.");
        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, "&cVocê foi rebaixado para &f" + roleLabel + "&c.");
        }
        runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
    }

    private static void handleKick(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(targetUuid);
        String targetName = target.getName() != null ? target.getName() : "Desconhecido";

        synchronized (clan) {
            if (!clan.getMembers().containsKey(viewer.getUniqueId()) || !clan.getMembers().containsKey(targetUuid)) {
                FeedbackAPI.display(viewer, "&cO contexto deste menu expirou.", FeedbackPriority.HIGH);
                return;
            }
            if (targetUuid.equals(viewer.getUniqueId())) {
                FeedbackAPI.display(viewer, "&cVocê não pode expulsar a si mesmo.", FeedbackPriority.HIGH);
                return;
            }
            if (targetUuid.equals(clan.getLeader())) {
                FeedbackAPI.display(viewer, "&cVocê não pode expulsar o líder.", FeedbackPriority.HIGH);
                return;
            }
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            ClanRoles targetRole = clan.getRole(targetUuid);
            if (!canShowKick(viewerRole, targetRole, targetUuid, clan)) {
                FeedbackAPI.display(viewer, "&cVocê não pode expulsar este membro.", FeedbackPriority.HIGH);
                runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
                return;
            }
            ClanHandler.removeMember(targetUuid, clan);
        }

        AnarchyClans.l.info("[CLÃS] " + viewer.getName() + " expulsou " + targetName + " do clã " + clan.getName());
        ClanHandler.broadcastClanMessage(clan, "&f" + targetName + " &cfoi expulso do clã por &f" + viewer.getName() + "&c.");
        FeedbackAPI.display(viewer, "&aVocê expulsou &f" + targetName + " &ado clã.");
        Player targetOnline = target.getPlayer();
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, "&cVocê foi expulso do clã &f" + clan.getName() + "&c.", FeedbackPriority.HIGH);
        }
        runOnPlayer(viewer, () -> openList(viewer, clanId, returnPage));
    }

    private static boolean canShowPromote(ClanRoles viewer, ClanRoles target, ClanRoles nextRole) {
        if (!ClanRoles.isLeadership(viewer) || nextRole == null || nextRole == ClanRoles.LEADER) {
            return false;
        }
        if (!viewer.isHigherThan(target) || !viewer.isHigherThan(nextRole)) {
            return false;
        }
        return ClanRoles.canPromoteTo(viewer, target, nextRole);
    }

    private static boolean canShowDemote(ClanRoles viewer, ClanRoles target) {
        if (!ClanRoles.isLeaders(viewer)) {
            return false;
        }
        if (target == ClanRoles.LEADER || target == ClanRoles.RECRUIT) {
            return false;
        }
        return viewer.isHigherThan(target) && ClanRoles.roleBelow(target) != null;
    }

    private static boolean canShowKick(ClanRoles viewer, ClanRoles target, UUID targetUuid, Clan clan) {
        if (!ClanRoles.isLeadership(viewer)) {
            return false;
        }
        if (targetUuid.equals(clan.getLeader())) {
            return false;
        }
        return viewer.isHigherThan(target);
    }

    private static List<MemberEntry> buildSortedMembers(Clan clan) {
        List<MemberEntry> list = new ArrayList<>();
        for (Map.Entry<UUID, MemberData> entry : clan.getMembers().entrySet()) {
            UUID uuid = entry.getKey();
            MemberData data = entry.getValue();
            OfflinePlayer op = Bukkit.getOfflinePlayer(uuid);
            String name = op.getName() != null ? op.getName() : uuid.toString().substring(0, 8);
            list.add(new MemberEntry(uuid, name, data.getRole(), data.getKills(), data.getJoinedAt(), isMemberOnline(uuid)));
        }
        list.sort(Comparator
                .comparingInt((MemberEntry e) -> e.role.ordinal())
                .thenComparing(e -> e.name, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Comparator.comparingInt((MemberEntry e) -> e.kills).reversed()));
        return list;
    }

    private static boolean isMemberOnline(UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        return online != null && online.isOnline() && !AnarchyVanishHook.isPlayerVanished(uuid);
    }

    private static String formatJoinedAt(long joinedAt) {
        return JOINED_FORMAT.format(Instant.ofEpochMilli(joinedAt));
    }

    private static String formatJoinedAtShort(long joinedAt) {
        return DateTimeFormatter.ofPattern("dd/MM/yy", Locale.forLanguageTag("pt-BR"))
                .withZone(ZoneId.of("America/Sao_Paulo"))
                .format(Instant.ofEpochMilli(joinedAt));
    }

    private record MemberEntry(UUID uuid, String name, ClanRoles role, int kills, long joinedAt, boolean online) {
    }
}