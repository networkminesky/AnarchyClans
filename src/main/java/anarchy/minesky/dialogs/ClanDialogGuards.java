package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.utils.Utils;
import org.bukkit.entity.Player;

import java.util.function.Predicate;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;

/**
 * Revalidação em callbacks de Dialog (stale menu / replay).
 */
public final class ClanDialogGuards {

    public static final String CREATE_CLAN_PERMISSION = "anarchyclans.command.criar";

    private ClanDialogGuards() {
    }

    public static boolean canCreateClan(Player player) {
        return player.hasPermission(CREATE_CLAN_PERMISSION);
    }

    public static boolean requireCreateClanPermission(Player player) {
        if (canCreateClan(player)) {
            return true;
        }
        denyCreateClan(player);
        return false;
    }

    public static void denyCreateClan(Player player) {
        player.sendMessage(Utils.c(sc(DANGER, "Sem permissão") + divider() + sc(MUTED, "Apenas VIP+ pode criar clãs.")));
    }

    public static Clan requireMember(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());
        if (clan == null) {
            FeedbackAPI.display(player, "&cVocê não pertence mais a este clã.", FeedbackPriority.HIGH);
            return null;
        }
        return clan;
    }

    public static Clan requireMember(Player player, String expectedClanId) {
        Clan clan = requireMember(player);
        if (clan == null) {
            return null;
        }
        if (expectedClanId != null && !clan.getId().equals(expectedClanId)) {
            FeedbackAPI.display(player, "&cO contexto deste menu expirou.", FeedbackPriority.HIGH);
            return null;
        }
        if (ClanHandler.getClanByID(expectedClanId) == null) {
            FeedbackAPI.display(player, "&cEste clã não existe mais.", FeedbackPriority.HIGH);
            return null;
        }
        return clan;
    }

    public static Clan requireLeader(Player player, String expectedClanId) {
        Clan clan = requireMember(player, expectedClanId);
        if (clan == null) {
            return null;
        }
        if (!requireRole(player, clan, role -> ClanRoles.isLeaders(role))) {
            return null;
        }
        return clan;
    }

    public static boolean requireRole(Player player, Clan clan, Predicate<ClanRoles> allowed) {
        if (clan == null || !clan.getMembers().containsKey(player.getUniqueId())) {
            FeedbackAPI.display(player, "&cVocê não pertence mais a este clã.", FeedbackPriority.HIGH);
            return false;
        }
        ClanRoles role = clan.getRole(player.getUniqueId());
        if (!allowed.test(role)) {
            FeedbackAPI.display(player, "&cVocê não tem mais permissão para esta ação.", FeedbackPriority.HIGH);
            return false;
        }
        return true;
    }
}