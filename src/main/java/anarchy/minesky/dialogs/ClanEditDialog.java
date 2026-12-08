package anarchy.minesky.dialogs;

import anarchy.minesky.config.Config;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.data.MemberData;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.ClanSecurity;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanEditDialog {

    public static void open(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());

        if (clan == null) {
            notifyError(player, ClanMessages.ERR_NOT_IN_CLAN);
            return;
        }

        if (!ClanRoles.isLeaders(clan.getRole(player.getUniqueId()))) {
            notifyError(player, ClanMessages.ERR_LEADERS_EDIT);
            return;
        }

        final String clanId = clan.getId();

        OfflinePlayer leader = Bukkit.getOfflinePlayer(clan.getLeader());
        String leaderName = leader.getName() != null ? leader.getName() : "Desconhecido";
        String description = clan.getDescription();
        String descDisplay = description != null && !description.isBlank() ? description : "Nenhuma";

        String body = TEXT + "Tag: " + MUTED + Utils.getTag(clan.getTag()) + pipe()
                + TEXT + "Líder: " + MUTED + leaderName + "\n"
                + TEXT + "Descrição: " + MUTED + descDisplay;

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Editar clã")
                .multiActionColumns(1);
        dialogBody(dialog, body);

        dialog.button(wideButton("Alterar tag", TEXT, p -> {
            if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                openTagDialog(p, clan);
            }
        }));
        dialog.button(wideButton("Alterar descrição", TEXT, p -> {
            if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                openDescriptionDialog(p, clan);
            }
        }));
        dialog.button(wideButton("Transferir liderança", DANGER, p -> {
            if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                openTransferLeaderDialog(p, clan);
            }
        }));

        exitBack(dialog, ClanInfoDialog::open);
        dialog.show(player);
    }

    private static void openTagDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        String tagHint = Config.TagLimit > 0 ? " (máx. " + Config.TagLimit + ")" : "";

        MineSkyDialog.Builder tagDialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Alterar tag")
                .multiActionColumns(1);
        dialogBody(tagDialog, MUTED + "Nova tag do clã");
        tagDialog.textInput("clan_tag", "Tag" + tagHint, "Ex: SANC", Utils.getTag(clan.getTag()))
                .button(confirmPositiveWide("Confirmar", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }
                    if (!ClanSecurity.tryTagEdit(p.getUniqueId())) {
                        notifyError(p, ClanMessages.ERR_TAG_EDIT_COOLDOWN);
                        return;
                    }

                    String rawTag = ClanSecurity.stripFormatting(
                            response.getText("clan_tag") != null ? response.getText("clan_tag").trim() : "");

                    if (rawTag.isEmpty()) {
                        notifyError(p, ClanMessages.ERR_TAG_INVALID);
                        openTagDialog(p, current);
                        return;
                    }

                    if (!Utils.isValidTag(rawTag)) {
                        notifyError(p, ClanMessages.format(ClanMessages.ERR_TAG_MAX, "limit", String.valueOf(Config.TagLimit)));
                        openTagDialog(p, current);
                        return;
                    }

                    String formattedTag = Utils.toSmallCaps(rawTag);
                    String displayTag = Utils.getTag(formattedTag);

                    if (ClanHandler.doesClanTagExist(formattedTag, current.getId())) {
                        notifyError(p, ClanMessages.format(ClanMessages.ERR_TAG_IN_USE, "tag", displayTag));
                        openTagDialog(p, current);
                        return;
                    }

                    current.setTag(formattedTag);
                    ClanHandler.saveClanImmediately(current);
                    notifySuccess(p, ClanMessages.format(ClanMessages.OK_TAG_CHANGED, "tag", displayTag));
                    open(p);
                }));
        exitBack(tagDialog, ClanEditDialog::open);
        tagDialog.show(player);
    }

    private static void openDescriptionDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        String currentDesc = clan.getDescription() != null ? clan.getDescription() : "";

        MineSkyDialog.Builder descDialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Alterar descrição")
                .multiActionColumns(1);
        dialogBody(descDialog, MUTED + "Nova descrição do clã");
        descDialog.textInput("clan_desc", "Descrição", "Ex: Clã competitivo", currentDesc)
                .button(confirmPositiveWide("Confirmar", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }
                    String desc = ClanSecurity.sanitizeDescription(response.getText("clan_desc"));
                    current.setDescription(desc);
                    ClanHandler.saveClanImmediately(current);
                    notifySuccess(p, ClanMessages.OK_DESC_UPDATED);
                    open(p);
                }))
                .button(confirmDangerWide("Remover", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }
                    current.setDescription(null);
                    ClanHandler.saveClanImmediately(current);
                    notifySuccess(p, ClanMessages.OK_DESC_REMOVED);
                    open(p);
                }));
        exitBack(descDialog, ClanEditDialog::open);
        descDialog.show(player);
    }

    private static void openTransferLeaderDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        if (!clan.getLeader().equals(player.getUniqueId())) {
            notifyError(player, ClanMessages.ERR_TRANSFER_NOT_LEADER);
            return;
        }

        String body = MUTED + "Nick do novo líder.\n" + DANGER + "Esta ação não pode ser desfeita.";

        MineSkyDialog.Builder transferDialog = MineSkyDialog.builder()
                .title(TITLE_SUB + "Transferir liderança")
                .multiActionColumns(1);
        dialogBody(transferDialog, body);
        transferDialog.textInput("new_leader", "Membro", "Nick do jogador", "")
                .button(confirmDangerWide("Confirmar", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }

                    String targetName = response.getText("new_leader") != null
                            ? ClanSecurity.stripFormatting(response.getText("new_leader").trim())
                            : "";

                    if (targetName.isEmpty()) {
                        notifyError(p, ClanMessages.ERR_PLAYER_NAME_REQUIRED);
                        openTransferLeaderDialog(p, current);
                        return;
                    }

                    Player targetOnline = Bukkit.getPlayerExact(targetName);
                    OfflinePlayer target = targetOnline != null ? targetOnline : Bukkit.getOfflinePlayer(targetName);

                    if (!target.hasPlayedBefore() && !target.isOnline()) {
                        notifyError(p, ClanMessages.ERR_PLAYER_OFFLINE);
                        openTransferLeaderDialog(p, current);
                        return;
                    }

                    UUID newLeaderUuid = target.getUniqueId();

                    synchronized (current) {
                        UUID oldLeaderUuid = current.getLeader();

                        if (newLeaderUuid.equals(oldLeaderUuid)) {
                            notifyError(p, ClanMessages.ERR_ALREADY_LEADER);
                            return;
                        }

                        if (!ClanRoles.isLeaders(current.getRole(oldLeaderUuid))
                                || !oldLeaderUuid.equals(p.getUniqueId())) {
                            notifyError(p, ClanMessages.ERR_NOT_LEADER_ANYMORE);
                            return;
                        }

                        MemberData newLeaderData = current.getMemberData(newLeaderUuid);
                        if (newLeaderData == null) {
                            notifyError(p, ClanMessages.ERR_TARGET_NOT_IN_CLAN);
                            openTransferLeaderDialog(p, current);
                            return;
                        }

                        newLeaderData.setRole(ClanRoles.LEADER);

                        MemberData oldData = current.getMemberData(oldLeaderUuid);
                        if (oldData != null) {
                            oldData.setRole(ClanRoles.SUB_LEADER);
                        }

                        current.setLeader(newLeaderUuid);
                    }

                    ClanHandler.saveClanImmediately(current);
                    notifySuccess(p, ClanMessages.format(ClanMessages.OK_LEADERSHIP_TRANSFERRED, "player", target.getName()));
                    ClanHandler.broadcastClanMessage(current, ClanMessages.broadcast(ClanMessages.BC_LEADERSHIP, "player", target.getName()));
                    if (targetOnline != null && targetOnline.isOnline()) {
                        FeedbackAPI.display(targetOnline, ClanMessages.OK_PROMOTED_LEADER, FeedbackPriority.NORMAL);
                        UiSoundsAPI.success(targetOnline);
                    }
                    runOnPlayer(p, () -> open(p));
                }));
        exitBack(transferDialog, ClanEditDialog::open);
        transferDialog.show(player);
    }

    public static void openMainMenu(Player player) {
        open(player);
    }
}