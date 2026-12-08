package anarchy.minesky.handlers;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.config.Config;
import anarchy.minesky.core.api.dialogapi.DialogAPI;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class InviteHandler {

    private final AnarchyClans plugin;
    private final Map<UUID, Clan> activeInvites = new ConcurrentHashMap<>();
    private final Map<UUID, ScheduledTask> inviteTasks = new ConcurrentHashMap<>();

    public InviteHandler(AnarchyClans plugin) {
        this.plugin = plugin;
    }

    public boolean hasInvite(UUID playerId) {
        return playerId != null && activeInvites.containsKey(playerId);
    }

    public Clan getInviteClan(UUID playerId) {
        return playerId != null ? activeInvites.get(playerId) : null;
    }

    public Clan getInviteGuild(UUID playerId) {
        return getInviteClan(playerId);
    }

    public void removeInvite(UUID playerId) {
        if (playerId == null) return;
        activeInvites.remove(playerId);
        ScheduledTask task = inviteTasks.remove(playerId);
        if (task != null) {
            task.cancel();
        }
    }

    public void clearInvitesForClan(String clanId) {
        if (clanId == null) {
            return;
        }
        activeInvites.entrySet().removeIf(entry -> {
            Clan invitedClan = entry.getValue();
            if (invitedClan != null && clanId.equals(invitedClan.getId())) {
                ScheduledTask task = inviteTasks.remove(entry.getKey());
                if (task != null) {
                    task.cancel();
                }
                return true;
            }
            return false;
        });
    }

    public void sendInvite(Player invited, Clan clan) {
        if (invited == null || clan == null) return;

        removeInvite(invited.getUniqueId());
        activeInvites.put(invited.getUniqueId(), clan);

        AtomicInteger minutes = new AtomicInteger(0);

        ScheduledTask task = invited.getScheduler().runAtFixedRate(plugin, scheduledTask -> {
            if (!invited.isOnline() || minutes.get() >= Config.InviteDuration) {
                ClanHandler.broadcastClanMessage(clan,
                        ClanMessages.broadcast(ClanMessages.BC_INVITE_EXPIRED, "player", invited.getName()));
                removeInvite(invited.getUniqueId());
                scheduledTask.cancel();
                return;
            }

            sendInviteNotification(invited, clan);
            minutes.incrementAndGet();
        }, null, 1L, 20L * 60);

        inviteTasks.put(invited.getUniqueId(), task);
    }

    private void sendInviteNotification(Player invited, Clan clan) {
        String cleanTag = Utils.getTag(clan.getTag());
        String text = ClanMessages.format(ClanMessages.NOTIFY_INVITE,
                "clan", ClanMessages.clanLabel(clan.getName(), cleanTag));

        UiSoundsAPI.tell(invited);

        if (isBedrock(invited)) {
            String body = TEXT + "Clã: " + MUTED + clan.getName() + " " + tagBracket(cleanTag) + "\n"
                    + MUTED + "Deseja aceitar o convite?";
            MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                    .title(TITLE_SUB + "Convite de clã")
                    .multiActionColumns(1);
            dialogBody(dialog, body);
            dialog.button(confirmPositive("Aceitar", p -> p.performCommand("clan aceitar")));
            dialog.button(confirmDanger("Recusar", p -> p.performCommand("clan rejeitar")));
            dialog.show(invited);
            return;
        }

        invited.sendMessage(Utils.c(text));

        Component accept = createOption(ClanMessages.NOTIFY_ACCEPT, ClanMessages.NOTIFY_ACCEPT_INVITE_HOVER, "/clan aceitar");
        Component reject = createOption(ClanMessages.NOTIFY_REJECT, ClanMessages.NOTIFY_REJECT_INVITE_HOVER, "/clan rejeitar");

        Component options = LegacyComponentSerializer.legacySection().deserialize(Utils.c(ClanMessages.NOTIFY_RESPONSE))
                .append(accept)
                .append(Component.text(" "))
                .append(reject)
                .append(Component.text("\n"));

        invited.sendMessage(options);
    }

    private Component createOption(String text, String hoverText, String command) {
        return LegacyComponentSerializer.legacySection().deserialize(Utils.c(text))
                .hoverEvent(HoverEvent.showText(LegacyComponentSerializer.legacySection().deserialize(Utils.c(hoverText))))
                .clickEvent(ClickEvent.runCommand(command));
    }

    private boolean isBedrock(Player player) {
        DialogAPI api = DialogAPI.get();
        if (api != null) {
            return api.isBedrock(player);
        }

        return player.getName().startsWith(".") || player.getName().startsWith("*");
    }
}