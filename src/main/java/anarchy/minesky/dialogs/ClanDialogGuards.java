package anarchy.minesky.dialogs;

import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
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
        notifyError(player, ClanMessages.ERR_VIP_CREATE);
    }

    public static Clan requireMember(Player player) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());
        if (clan == null) {
            notifyError(player, ClanMessages.ERR_NOT_IN_CLAN_ANYMORE);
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
            notifyError(player, ClanMessages.ERR_MENU_EXPIRED);
            return null;
        }
        if (ClanHandler.getClanByID(expectedClanId) == null) {
            notifyError(player, ClanMessages.ERR_CLAN_GONE);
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
            notifyError(player, ClanMessages.ERR_NOT_IN_CLAN_ANYMORE);
            return false;
        }
        ClanRoles role = clan.getRole(player.getUniqueId());
        if (!allowed.test(role)) {
            notifyError(player, ClanMessages.ERR_NO_PERMISSION_ACTION);
            return false;
        }
        return true;
    }
}