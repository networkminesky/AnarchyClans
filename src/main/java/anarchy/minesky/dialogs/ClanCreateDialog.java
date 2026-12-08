package anarchy.minesky.dialogs;

import anarchy.minesky.builders.ClanBuilder;
import anarchy.minesky.config.Config;
import anarchy.minesky.core.api.dialogapi.DialogResponse;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyEconomyHook;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.ClanSecurity;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanCreateDialog {

    public static void open(Player player) {
        open(player, "", "");
    }

    public static void open(Player player, String currentName, String currentTag) {
        if (ClanHandler.hasClan(player)) {
            notifyError(player, ClanMessages.ERR_ALREADY_IN_CLAN);
            return;
        }
        if (!ClanDialogGuards.requireCreateClanPermission(player)) {
            return;
        }

        double price = Config.ClanPrice;
        String nameHint = Config.NameLimit > 0
                ? " (máx. " + Config.NameLimit + ")"
                : "";
        String tagHint = Config.TagLimit > 0
                ? " (máx. " + Config.TagLimit + ")"
                : "";

        String body = MUTED + "Defina o nome e a tag do seu clã\n"
                + TEXT + "Custo: " + POSITIVE + formatMoney(price);

        MineSkyDialog.Builder create = MineSkyDialog.builder()
                .title(TITLE_SUB + "Criar clã")
                .multiActionColumns(1);
        dialogBody(create, body);
        create.textInput("clan_name", "Nome do clã" + nameHint, "Ex: MineSky", currentName)
                .textInput("clan_tag", "Tag" + tagHint, "Ex: SANC", currentTag)
                .button(confirmPositive("Confirmar", ClanCreateDialog::handleSubmit))
                .button(confirmDanger("Cancelar", ClanDialog::open));
        create.show(player);
    }

    private static void handleSubmit(Player player, DialogResponse response) {
        if (!ClanDialogGuards.requireCreateClanPermission(player)) {
            return;
        }
        if (ClanHandler.hasClan(player)) {
            notifyError(player, ClanMessages.ERR_ALREADY_IN_CLAN);
            return;
        }
        if (!ClanSecurity.tryCreateClan(player.getUniqueId())) {
            notifyError(player, ClanMessages.ERR_WAIT_RETRY);
            return;
        }

        String name = ClanSecurity.sanitizeClanName(response.getText("clan_name"));
        String tag = ClanSecurity.stripFormatting(response.getText("clan_tag") != null ? response.getText("clan_tag").trim() : "");

        if (name.isEmpty() || tag.isEmpty()) {
            notifyError(player, ClanMessages.ERR_NAME_AND_TAG_REQUIRED);
            open(player, name, tag);
            return;
        }

        if (!Utils.isValidClanName(name)) {
            if (name.length() < ClanSecurity.MIN_CLAN_NAME_LENGTH) {
                notifyError(player, ClanMessages.ERR_NAME_AND_TAG_REQUIRED);
            } else if (Config.NameLimit > 0) {
                notifyError(player, ClanMessages.format(ClanMessages.ERR_NAME_MAX, "limit", String.valueOf(Config.NameLimit)));
            } else {
                notifyError(player, ClanMessages.ERR_NAME_AND_TAG_REQUIRED);
            }
            open(player, name, tag);
            return;
        }

        int tagLimit = Config.TagLimit > 0 ? Config.TagLimit : 5;
        if (!Utils.isValidTag(tag)) {
            notifyError(player, ClanMessages.format(ClanMessages.ERR_TAG_MAX, "limit", String.valueOf(tagLimit)));
            open(player, name, tag);
            return;
        }

        String formattedTag = Utils.toSmallCaps(tag);
        String displayTag = Utils.getTag(formattedTag);

        if (ClanHandler.doesClanNameExist(name)) {
            notifyError(player, ClanMessages.format(ClanMessages.ERR_CLAN_NAME_EXISTS, "clan", name));
            open(player, "", tag);
            return;
        }

        if (ClanHandler.doesClanTagExist(formattedTag)) {
            notifyError(player, ClanMessages.format(ClanMessages.ERR_TAG_IN_USE, "tag", displayTag));
            open(player, name, "");
            return;
        }

        double price = Config.ClanPrice;

        if (price > 0) {
            AnarchyEconomyHook.withdraw(player, price, success -> {
                if (!success) {
                    notifyError(player, ClanMessages.format(ClanMessages.ERR_CREATE_COST, "amount", ClanMessages.moneyGreen((long) price)));
                    return;
                }
                finishCreation(player, name, formattedTag, displayTag);
            });
        } else {
            finishCreation(player, name, formattedTag, displayTag);
        }
    }

    private static void finishCreation(Player player, String name, String formattedTag, String displayTag) {
        String id = ClanBuilder.generateId(name);
        ClanHandler.createClan(id, name, formattedTag, player);
        notifySuccess(player, ClanMessages.format(ClanMessages.OK_CLAN_CREATED, "clan", name));
        Bukkit.broadcastMessage(Utils.c(ClanMessages.format(ClanMessages.GLOBAL_CLAN_CREATED,
                "player", player.getName(),
                "clan", ClanMessages.clanLabel(name, displayTag))));
        runOnPlayer(player, () -> ClanDialog.open(player));
    }
}