package anarchy.minesky.hooks;

import anarchy.minesky.api.vanish.VanishAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class AnarchyVanishHook {

    public static boolean isAvailable() {
        return Bukkit.getPluginManager().isPluginEnabled("AnarchyVanish");
    }

    public static boolean isPlayerVanished(Player player) {
        if (player == null) return false;
        try {
            return VanishAPI.isInvisible(player);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isPlayerVanished(UUID uuid) {
        if (uuid == null) return false;
        try {
            return VanishAPI.getAllInvisiblePlayers().contains(uuid);
        } catch (Throwable ignored) {
            return false;
        }
    }

  /**
     * Se o alvo deve aparecer em listagens para o visualizador (respeita {@link VanishAPI#canSee}).
     */
    public static boolean isVisibleTo(Player viewer, UUID targetUuid) {
        if (targetUuid == null) {
            return false;
        }

        Player target = Bukkit.getPlayer(targetUuid);
        if (target != null && target.isOnline()) {
            if (!isPlayerVanished(target)) {
                return true;
            }
            if (viewer != null && viewer.getUniqueId().equals(targetUuid)) {
                return true;
            }
            if (viewer == null) {
                return false;
            }
            try {
                return VanishAPI.canSee(viewer, target);
            } catch (Throwable ignored) {
                return false;
            }
        }

        try {
            if (VanishAPI.isInvisibleOffline(targetUuid)) {
                return viewer != null && viewer.getUniqueId().equals(targetUuid);
            }
        } catch (Throwable ignored) {
            return true;
        }
        return true;
    }

    public static boolean isVisibleOnlineMember(Player viewer, UUID uuid) {
        Player online = Bukkit.getPlayer(uuid);
        if (online == null || !online.isOnline()) {
            return false;
        }
        return isVisibleTo(viewer, uuid);
    }
}
