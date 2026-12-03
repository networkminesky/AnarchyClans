package anarchy.minesky.dialogs;

import anarchy.minesky.builders.ClanBuilder;
import anarchy.minesky.config.Config;
import anarchy.minesky.core.api.dialogapi.DialogResponse;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyEconomyHook;
import anarchy.minesky.utils.ClanSecurity;
import anarchy.minesky.utils.Utils;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

public class ClanCreateDialog {

    public static void open(Player player) {
        open(player, "", "");
    }

    public static void open(Player player, String currentName, String currentTag) {
        if (ClanHandler.hasClan(player)) {
            FeedbackAPI.display(player, "&cVocê já pertence a um clã.", FeedbackPriority.HIGH);
            return;
        }
        if (!ClanDialogGuards.requireCreateClanPermission(player)) {
            return;
        }

        double price = Config.ClanPrice;
        String tagLabel = Config.TagLimit > 0
                ? sc(TEXT, "Tag") + c(MUTED, " (") + sc(MUTED, "máx. ") + c(MUTED, String.valueOf(Config.TagLimit) + ")")
                : sc(TEXT, "Tag");

        String body = sc(MUTED, "Defina o nome e a tag do seu clã")
                + "\n"
                + sc(MUTED, "Custo: ") + c(POSITIVE, formatMoney(price));

        MineSkyDialog.Builder create = MineSkyDialog.builder()
                .title(sc(TEXT, "Fundar Clã"));
        dialogBody(create, body);
        create.textInput("name", sc(TEXT, "Nome do Clã"), "Ex: Anarchy", currentName)
                .textInput("tag", tagLabel, "Ex: ANA", currentTag)
                .button(confirmPositive("Confirmar", ClanCreateDialog::handleSubmit))
                .button(confirmDanger("Cancelar", p -> p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1)));
        create.show(player);
    }

    private static void handleSubmit(Player player, DialogResponse response) {
        if (!ClanDialogGuards.requireCreateClanPermission(player)) {
            return;
        }
        if (ClanHandler.hasClan(player)) {
            FeedbackAPI.display(player, "&cVocê já pertence a um clã.", FeedbackPriority.HIGH);
            return;
        }
        if (!ClanSecurity.tryCreateClan(player.getUniqueId())) {
            FeedbackAPI.display(player, "&cAguarde antes de tentar novamente.", FeedbackPriority.HIGH);
            return;
        }

        String name = ClanSecurity.sanitizeClanName(response.getText("name"));
        String tag = ClanSecurity.stripFormatting(response.getText("tag") != null ? response.getText("tag").trim() : "");

        if (name.length() < ClanSecurity.MIN_CLAN_NAME_LENGTH || name.isEmpty() || tag.isEmpty()) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
            FeedbackAPI.display(player, "&cDefina um nome e uma tag para o clã.", FeedbackPriority.HIGH);
            open(player, name, tag);
            return;
        }

        int tagLimit = Config.TagLimit > 0 ? Config.TagLimit : 5;
        if (!Utils.isValidTag(tag)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
            FeedbackAPI.display(player, "&cA tag pode ter no máximo &f" + tagLimit + " &cletras.", FeedbackPriority.HIGH);
            open(player, name, tag);
            return;
        }

        String formattedTag = Utils.toSmallCaps(tag);

        if (ClanHandler.doesClanNameExist(name)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
            FeedbackAPI.display(player, "&cJá existe um clã com o nome &f" + name + "&c.", FeedbackPriority.HIGH);
            open(player, "", tag);
            return;
        }

        if (ClanHandler.doesClanTagExist(formattedTag)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
            FeedbackAPI.display(player, "&cA tag &f" + formattedTag + " &cjá está em uso.", FeedbackPriority.HIGH);
            open(player, name, "");
            return;
        }

        double price = Config.ClanPrice;

        if (price > 0) {
            AnarchyEconomyHook.withdraw(player, price, success -> {
                if (!success) {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1, 1);
                    FeedbackAPI.display(player, "&cVocê precisa de &a$" + price + " &cpara fundar um clã.", FeedbackPriority.HIGH);
                    return;
                }
                finishCreation(player, name, formattedTag);
            });
        } else {
            finishCreation(player, name, formattedTag);
        }
    }

    private static void finishCreation(Player player, String name, String formattedTag) {
        String id = ClanBuilder.generateId(name);

        ClanHandler.createClan(id, name, formattedTag, player);

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        FeedbackAPI.display(player, "&aVocê fundou o clã &f" + name + "&a com sucesso!");
        Bukkit.broadcastMessage(Utils.c("&f" + player.getName() + " &7fundou o clã &f" + name + " &8[" + formattedTag + "&8]"));
    }
}