package anarchy.minesky.dialogs;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.data.MemberData;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.database.PlayerDataManager;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyVanishHook;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.ClanSecurity;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.*;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public final class ClanMembersDialog {

    private static final int MEMBERS_PER_PAGE = 8;

    private ClanMembersDialog() {
    }

    public static void open(Player viewer) {
        Clan clan = ClanHandler.getClanByPlayer(viewer.getUniqueId());
        if (clan == null) {
            notifyError(viewer, ClanMessages.ERR_NOT_IN_CLAN);
            return;
        }
        openList(viewer, clan.getId(), 1);
    }

    public static void openList(Player viewer, String clanId, int page) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        List<MemberEntry> members = buildSortedMembers(clan, viewer);
        int totalPages = Math.max(1, (int) Math.ceil((double) members.size() / MEMBERS_PER_PAGE));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int start = (currentPage - 1) * MEMBERS_PER_PAGE;
        int end = Math.min(start + MEMBERS_PER_PAGE, members.size());

        String body = canManageMembers(viewer, clan)
                ? MUTED + "Toque em um membro para gerenciar"
                : MUTED + "Lista de membros do seu clã";

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Membros " + MUTED + "(" + membersCount(clan) + ")")
                .multiActionColumns(1);
        dialogBody(dialog, body);

        for (int i = start; i < end; i++) {
            MemberEntry entry = members.get(i);
            dialog.button(buildMemberListButton(viewer, clan, entry, clanId, currentPage));
        }

        if (currentPage > 1) {
            dialog.button(pagePrev(p -> openList(p, clanId, currentPage - 1)));
        }
        if (currentPage < totalPages) {
            dialog.button(pageNext(p -> openList(p, clanId, currentPage + 1)));
        }

        if (canInvite(viewer, clan)) {
            dialog.button(button("Convidar jogador", POSITIVE, p -> openInviteDialog(p, clanId, currentPage)));
        }

        exitBack(dialog, ClanInfoDialog::open);
        runOnPlayer(viewer, () -> dialog.show(viewer));
    }

    private static boolean canInvite(Player viewer, Clan clan) {
        ClanRoles role = clan.getRole(viewer.getUniqueId());
        return role != null && ClanRoles.isLeadershipAndRecruiter(role);
    }

    private static boolean canManageMembers(Player viewer, Clan clan) {
        ClanRoles role = clan.getRole(viewer.getUniqueId());
        return role != null && ClanRoles.isLeadership(role);
    }

    private static void openInviteDialog(Player viewer, String clanId, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null || !canInvite(viewer, clan)) {
            return;
        }

        MineSkyDialog.Builder invite = MineSkyDialog.builder()
                .title(TITLE_SUB + "Convidar jogador")
                .multiActionColumns(1);
        dialogBody(invite, MUTED + "Informe o nick do jogador");
        invite.textInput("player_name", "Jogador", "Nick", "")
                .button(inputButton("Enviar convite", POSITIVE, (p, response) -> {
                    String name = response.getText("player_name");
                    if (name == null || name.isBlank()) {
                        notifyError(p, ClanMessages.ERR_NICK_REQUIRED);
                        return;
                    }
                    String cleaned = ClanSecurity.stripFormatting(name.trim());
                    p.performCommand("clan convidar " + cleaned);
                    runOnPlayer(p, () -> openList(p, clanId, returnPage));
                }));
        exitBack(invite, p -> openList(p, clanId, returnPage));
        invite.show(viewer);
    }

    private static DialogButton buildMemberListButton(Player viewer, Clan clan, MemberEntry entry, String clanId, int returnPage) {
        String dot = entry.online ? POSITIVE + "● " : MUTED + "● ";
        String roleLabel = entry.role.getLabel();
        String label = dot + TEXT + entry.name + " " + MUTED + "(" + roleLabel + ")";

        return DialogButton.builder()
                .label(label)
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(p -> {
                    if (ClanDialogGuards.requireMember(p, clanId) != null) {
                        openManage(p, clanId, entry.uuid, returnPage);
                    }
                })
                .build();
    }

    public static void openManage(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        MemberData data = clan.getMemberData(targetUuid);
        if (data == null) {
            notifyError(viewer, ClanMessages.ERR_MEMBER_NOT_IN_CLAN);
            runOnPlayer(viewer, () -> openList(viewer, clanId, returnPage));
            return;
        }

        String targetName = resolveMemberName(targetUuid);
        String roleLabel = ClanRoles.getLabelRole(data.getRole());

        String body = TEXT + targetName + "\n"
                + TEXT + "Cargo: " + MUTED + roleLabel;

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + targetName)
                .multiActionColumns(1);
        dialogBody(dialog, body);

        boolean self = viewer.getUniqueId().equals(targetUuid);
        if (!self) {
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            ClanRoles targetRole = data.getRole();
            if (viewerRole != null && viewerRole.isHigherThan(targetRole)) {
                ClanRoles nextRole = ClanRoles.roleAbove(targetRole);
                if (canShowPromote(viewerRole, targetRole, nextRole)) {
                    dialog.button(button("Promover", POSITIVE, p -> handlePromote(p, clanId, targetUuid, returnPage)));
                }
                if (canShowDemote(viewerRole, targetRole)) {
                    dialog.button(button("Rebaixar", WARNING, p -> handleDemote(p, clanId, targetUuid, returnPage)));
                }
                if (canShowKick(viewerRole, targetRole, targetUuid, clan)) {
                    dialog.button(button("Expulsar", DANGER, p -> openKickConfirm(p, clanId, targetUuid, returnPage)));
                }
            }
        }

        exitBack(dialog, p -> openList(p, clanId, returnPage));
        runOnPlayer(viewer, () -> dialog.show(viewer));
    }

    private static void openKickConfirm(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }
        String targetName = resolveMemberName(targetUuid);

        MineSkyDialog.Builder confirm = MineSkyDialog.builder()
                .title(TITLE_SUB + "Expulsar " + targetName)
                .multiActionColumns(1);
        dialogBody(confirm, MUTED + "Confirmar expulsão de " + TEXT + targetName + MUTED + "?");
        confirm.button(confirmDanger("Confirmar", p -> handleKick(p, clanId, targetUuid, returnPage)));
        confirm.button(button("Cancelar", TEXT, p -> openManage(p, clanId, targetUuid, returnPage)));
        exitBack(confirm, p -> openManage(p, clanId, targetUuid, returnPage));
        runOnPlayer(viewer, () -> confirm.show(viewer));
    }

    private static void handlePromote(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        String targetName = resolveMemberName(targetUuid);
        ClanRoles newRole;

        synchronized (clan) {
            if (!clan.getMembers().containsKey(viewer.getUniqueId()) || !clan.getMembers().containsKey(targetUuid)) {
                notifyError(viewer, ClanMessages.ERR_MENU_EXPIRED);
                return;
            }
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            ClanRoles targetRole = clan.getRole(targetUuid);
            ClanRoles next = ClanRoles.roleAbove(targetRole);
            if (!canShowPromote(viewerRole, targetRole, next) || !ClanRoles.canPromoteTo(viewerRole, targetRole, next)) {
                notifyError(viewer, ClanMessages.ERR_CANNOT_PROMOTE);
                runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
                return;
            }
            clan.getMemberData(targetUuid).setRole(next);
            newRole = next;
        }

        ClanHandler.saveClanImmediately(clan);
        String roleLabel = newRole.getLabel();
        AnarchyClans.l.info("[CLÃS] " + viewer.getName() + " promoveu " + targetName + " para " + roleLabel);
        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_PROMOTED,
                "player", targetName, "role", roleLabel, "actor", viewer.getName()));
        notifySuccess(viewer, ClanMessages.format(ClanMessages.OK_PROMOTED_TARGET, "player", targetName, "role", roleLabel));
        Player targetOnline = Bukkit.getPlayer(targetUuid);
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.OK_PROMOTED_YOU, "role", roleLabel), FeedbackPriority.NORMAL);
            UiSoundsAPI.success(targetOnline);
        }
        runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
    }

    private static void handleDemote(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        String targetName = resolveMemberName(targetUuid);
        ClanRoles newRole;

        synchronized (clan) {
            if (!clan.getMembers().containsKey(viewer.getUniqueId()) || !clan.getMembers().containsKey(targetUuid)) {
                notifyError(viewer, ClanMessages.ERR_MENU_EXPIRED);
                return;
            }
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            ClanRoles targetRole = clan.getRole(targetUuid);
            ClanRoles prev = ClanRoles.roleBelow(targetRole);
            if (!canShowDemote(viewerRole, targetRole) || prev == null) {
                notifyError(viewer, ClanMessages.ERR_CANNOT_DEMOTE);
                runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
                return;
            }
            if (targetRole == ClanRoles.LEADER) {
                notifyError(viewer, ClanMessages.ERR_CANNOT_DEMOTE_LEADER);
                return;
            }
            clan.getMemberData(targetUuid).setRole(prev);
            newRole = prev;
        }

        ClanHandler.saveClanImmediately(clan);
        String roleLabel = newRole.getLabel();
        AnarchyClans.l.info("[CLÃS] " + viewer.getName() + " rebaixou " + targetName + " para " + roleLabel);
        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_DEMOTED,
                "player", targetName, "role", roleLabel, "actor", viewer.getName()));
        notifySuccess(viewer, ClanMessages.format(ClanMessages.OK_DEMOTED_TARGET, "player", targetName, "role", roleLabel));
        Player targetOnline = Bukkit.getPlayer(targetUuid);
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.OK_DEMOTED_YOU, "role", roleLabel), FeedbackPriority.HIGH);
            UiSoundsAPI.error(targetOnline);
        }
        runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
    }

    private static void handleKick(Player viewer, String clanId, UUID targetUuid, int returnPage) {
        Clan clan = ClanDialogGuards.requireMember(viewer, clanId);
        if (clan == null) {
            return;
        }

        String targetName = resolveMemberName(targetUuid);

        synchronized (clan) {
            if (!clan.getMembers().containsKey(viewer.getUniqueId()) || !clan.getMembers().containsKey(targetUuid)) {
                notifyError(viewer, ClanMessages.ERR_MENU_EXPIRED);
                return;
            }
            if (targetUuid.equals(viewer.getUniqueId())) {
                notifyError(viewer, ClanMessages.ERR_CANNOT_KICK_SELF);
                return;
            }
            if (targetUuid.equals(clan.getLeader())) {
                notifyError(viewer, ClanMessages.ERR_CANNOT_KICK_LEADER);
                return;
            }
            ClanRoles viewerRole = clan.getRole(viewer.getUniqueId());
            ClanRoles targetRole = clan.getRole(targetUuid);
            if (!canShowKick(viewerRole, targetRole, targetUuid, clan)) {
                notifyError(viewer, ClanMessages.ERR_CANNOT_KICK_MEMBER);
                runOnPlayer(viewer, () -> openManage(viewer, clanId, targetUuid, returnPage));
                return;
            }
            ClanHandler.removeMember(targetUuid, clan);
        }

        AnarchyClans.l.info("[CLÃS] " + viewer.getName() + " expulsou " + targetName + " do clã " + clan.getName());
        ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_KICKED,
                "player", targetName, "actor", viewer.getName()));
        notifySuccess(viewer, ClanMessages.format(ClanMessages.OK_KICKED_TARGET, "player", targetName));
        Player targetOnline = Bukkit.getPlayer(targetUuid);
        if (targetOnline != null && targetOnline.isOnline()) {
            FeedbackAPI.display(targetOnline, ClanMessages.format(ClanMessages.OK_KICKED_YOU, "clan", clan.getName()), FeedbackPriority.HIGH);
            UiSoundsAPI.error(targetOnline);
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

    private static List<MemberEntry> buildSortedMembers(Clan clan, Player viewer) {
        PlayerDataManager playerData = AnarchyClans.getInstance().getPlayerData();
        List<MemberEntry> list = new ArrayList<>();
        for (Map.Entry<UUID, MemberData> entry : clan.getMembers().entrySet()) {
            UUID uuid = entry.getKey();
            if (!AnarchyVanishHook.isVisibleTo(viewer, uuid)) {
                continue;
            }
            MemberData data = entry.getValue();
            String name = playerData.getNicknameSync(uuid);
            list.add(new MemberEntry(uuid, name, data.getRole(), isMemberVisibleOnline(viewer, uuid)));
        }
        list.sort(Comparator
                .comparingInt((MemberEntry e) -> e.role.ordinal())
                .thenComparing((MemberEntry e) -> !e.online)
                .thenComparing(e -> e.name, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    private static boolean isMemberVisibleOnline(Player viewer, UUID uuid) {
        return AnarchyVanishHook.isVisibleOnlineMember(viewer, uuid);
    }

    private static String resolveMemberName(UUID uuid) {
        return AnarchyClans.getInstance().getPlayerData().getNicknameSync(uuid);
    }

    private record MemberEntry(UUID uuid, String name, ClanRoles role, boolean online) {
    }
}