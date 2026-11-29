package anarchy.minesky.dialogs;

import anarchy.minesky.config.Config;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.data.Clan;
import anarchy.minesky.data.MemberData;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.utils.ClanSecurity;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.UUID;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanEditDialog {

    public static void open(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());

        if (clan == null) {
            FeedbackAPI.display(player, "&cVocê não pertence a um clã.", FeedbackPriority.HIGH);
            return;
        }

        if (!ClanRoles.isLeaders(clan.getRole(player.getUniqueId()))) {
            FeedbackAPI.display(player, "&cApenas líderes podem editar o clã.", FeedbackPriority.HIGH);
            return;
        }

        final String clanId = clan.getId();

        OfflinePlayer leader = Bukkit.getOfflinePlayer(clan.getLeader());
        String leaderName = leader.getName() != null ? leader.getName() : "Desconhecido";
        String description = clan.getDescription();

        String line1 = sc(MUTED, "Tag ") + tagBracket(clan.getTag())
                + pipe()
                + sc(MUTED, "Líder ") + c(TEXT, leaderName);

        String line2 = sc(MUTED, "Descrição: ");
        if (description != null && !description.isBlank()) {
            line2 += c(TEXT, description);
        } else {
            line2 += sc(MUTED, "Nenhuma");
        }

        String body = line1 + "\n" + line2;

        MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                .title(sc(TEXT, "Editar Clã ") + tagBracket(clan.getTag()))
                .multiActionColumns(1);
        dialogBody(dialog, body);

        dialog.button(wideButton("Alterar Tag", TEXT, p -> {
            if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                openTagDialog(p, clan);
            }
        }));
        dialog.button(wideButton("Alterar Descrição", TEXT, p -> {
            if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                openDescriptionDialog(p, clan);
            }
        }));
        dialog.button(wideButton("Transferir Liderança", DANGER, p -> {
            if (ClanDialogGuards.requireLeader(p, clanId) != null) {
                openTransferLeaderDialog(p, clan);
            }
        }));

        exitBack(dialog, ClanInfoDialog::open);
        dialog.show(player);
    }

    private static void openTagDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        String tagLabel = Config.TagLimit > 0
                ? sc(TEXT, "Tag") + c(MUTED, " (") + sc(MUTED, "máx. ") + c(MUTED, String.valueOf(Config.TagLimit) + ")")
                : sc(TEXT, "Tag");

        String body = sc(MUTED, "Nova tag do clã.");

        MineSkyDialog.Builder tagDialog = MineSkyDialog.builder()
                .title(sc(TEXT, "Alterar Tag"))
                .multiActionColumns(1);
        dialogBody(tagDialog, body);
        tagDialog.textInput("tag", tagLabel, "Ex: ANA", clan.getTag())
                .button(confirmPositiveWide("Confirmar", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }
                    if (!ClanSecurity.tryTagEdit(p.getUniqueId())) {
                        FeedbackAPI.display(p, "&cAguarde antes de editar a tag novamente.", FeedbackPriority.HIGH);
                        return;
                    }

                    String rawTag = ClanSecurity.stripFormatting(
                            response.getText("tag") != null ? response.getText("tag").trim() : "");

                    if (rawTag.isEmpty()) {
                        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                        FeedbackAPI.display(p, "&cDigite uma tag válida.", FeedbackPriority.HIGH);
                        openTagDialog(p, current);
                        return;
                    }

                    if (!Utils.isValidTag(rawTag)) {
                        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                        FeedbackAPI.display(p, "&cA tag pode ter no máximo &f" + Config.TagLimit + " &cletras.", FeedbackPriority.HIGH);
                        openTagDialog(p, current);
                        return;
                    }

                    String formattedTag = Utils.toSmallCaps(rawTag);

                    if (ClanHandler.doesClanTagExist(formattedTag, current.getId())) {
                        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                        FeedbackAPI.display(p, "&cA tag &f" + formattedTag + " &cjá está em uso.", FeedbackPriority.HIGH);
                        openTagDialog(p, current);
                        return;
                    }

                    current.setTag(formattedTag);
                    ClanHandler.saveClanImmediately(current);

                    p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1);
                    FeedbackAPI.display(p, "&aTag alterada para &f" + formattedTag + "&a!");
                    open(p);
                }));
        exitBack(tagDialog, ClanEditDialog::open);
        tagDialog.show(player);
    }

    private static void openDescriptionDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        String currentDesc = clan.getDescription() != null ? clan.getDescription() : "";

        MineSkyDialog.Builder descDialog = MineSkyDialog.builder()
                .title(sc(TEXT, "Alterar Descrição"))
                .multiActionColumns(1);
        dialogBody(descDialog, sc(MUTED, "Nova descrição do clã."));
        descDialog.textInput("description", sc(TEXT, "Descrição"), "Ex: Clã competitivo", currentDesc)
                .button(confirmPositiveWide("Confirmar", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }
                    String desc = ClanSecurity.sanitizeDescription(response.getText("description"));
                    current.setDescription(desc);
                    ClanHandler.saveClanImmediately(current);
                    p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1);
                    FeedbackAPI.display(p, "&aDescrição do clã atualizada!");
                    open(p);
                }))
                .button(confirmDangerWide("Remover", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }
                    current.setDescription(null);
                    ClanHandler.saveClanImmediately(current);
                    p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1);
                    FeedbackAPI.display(p, "&aDescrição removida.");
                    open(p);
                }));
        exitBack(descDialog, ClanEditDialog::open);
        descDialog.show(player);
    }

    private static void openTransferLeaderDialog(Player player, Clan clan) {
        final String clanId = clan.getId();
        if (!clan.getLeader().equals(player.getUniqueId())) {
            FeedbackAPI.display(player, "&cVocê não pode transferir a liderança.", FeedbackPriority.HIGH);
            return;
        }

        String body = sc(MUTED, "Nick do novo líder.")
                + "\n" + sc(DANGER, "Esta ação não pode ser desfeita.");

        MineSkyDialog.Builder transferDialog = MineSkyDialog.builder()
                .title(sc(DANGER, "Transferir Liderança"))
                .multiActionColumns(1);
        dialogBody(transferDialog, body);
        transferDialog.textInput("target", sc(TEXT, "Membro"), "Nick do jogador", "")
                .button(confirmDangerWide("Confirmar", (p, response) -> {
                    Clan current = ClanDialogGuards.requireLeader(p, clanId);
                    if (current == null) {
                        return;
                    }

                    String targetName = response.getText("target") != null
                            ? ClanSecurity.stripFormatting(response.getText("target").trim())
                            : "";

                    if (targetName.isEmpty()) {
                        FeedbackAPI.display(p, "&cDigite o nome de um jogador.", FeedbackPriority.HIGH);
                        openTransferLeaderDialog(p, current);
                        return;
                    }

                    Player targetOnline = Bukkit.getPlayerExact(targetName);
                    OfflinePlayer target = targetOnline != null ? targetOnline : Bukkit.getOfflinePlayer(targetName);

                    if (!target.hasPlayedBefore() && !target.isOnline()) {
                        p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                        FeedbackAPI.display(p, "&cJogador não encontrado no servidor.", FeedbackPriority.HIGH);
                        openTransferLeaderDialog(p, current);
                        return;
                    }

                    UUID newLeaderUuid = target.getUniqueId();

                    synchronized (current) {
                        UUID oldLeaderUuid = current.getLeader();

                        if (newLeaderUuid.equals(oldLeaderUuid)) {
                            FeedbackAPI.display(p, "&cVocê já é o líder do clã.", FeedbackPriority.HIGH);
                            return;
                        }

                        if (!ClanRoles.isLeaders(current.getRole(oldLeaderUuid))
                                || !oldLeaderUuid.equals(p.getUniqueId())) {
                            FeedbackAPI.display(p, "&cVocê não é mais o líder do clã.", FeedbackPriority.HIGH);
                            return;
                        }

                        MemberData newLeaderData = current.getMemberData(newLeaderUuid);
                        if (newLeaderData == null) {
                            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                            FeedbackAPI.display(p, "&cEste jogador não pertence ao seu clã.", FeedbackPriority.HIGH);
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

                    p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_YES, 1, 1);
                    FeedbackAPI.display(p, "&aLiderança transferida para &f" + target.getName() + "&a!");

                    ClanHandler.broadcastClanMessage(current, "&f" + target.getName() + " assumiu a liderança do clã.");
                    if (targetOnline != null && targetOnline.isOnline()) {
                        FeedbackAPI.display(targetOnline, "&aVocê foi promovido a líder do clã!");
                    }
                }));
        exitBack(transferDialog, ClanEditDialog::open);
        transferDialog.show(player);
    }

    public static void openMainMenu(Player player) {
        open(player);
    }
}