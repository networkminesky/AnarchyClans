package anarchy.minesky.handlers.requests;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.config.Config;
import anarchy.minesky.core.api.dialogapi.DialogAPI;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;

import static anarchy.minesky.dialogs.ClanDialogTheme.*;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.EnumSet;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ClanRequestHandler {

    private final AnarchyClans plugin;
    private final ClanRequestType type;
    private final Map<String, Player> requesters = new ConcurrentHashMap<>();
    private final Map<String, Clan> pendingRequests = new ConcurrentHashMap<>();
    private final Map<String, ScheduledTask> tasks = new ConcurrentHashMap<>();

    public ClanRequestHandler(AnarchyClans plugin, ClanRequestType type) {
        this.plugin = plugin;
        this.type = type;
    }

    public boolean hasRequest(Clan target) {
        return target != null && pendingRequests.containsKey(target.getId());
    }

    public Clan getRequestClan(Clan target) {
        return target != null ? pendingRequests.get(target.getId()) : null;
    }

    public Player getRequester(Clan target) {
        return target != null ? requesters.get(target.getId()) : null;
    }

    public void removeRequest(Clan target) {
        if (target == null) return;
        String id = target.getId();
        pendingRequests.remove(id);
        requesters.remove(id);
        ScheduledTask task = tasks.remove(id);
        if (task != null) {
            task.cancel();
        }
    }

    public void sendRequest(Clan requester, Clan target, Player sender) {
        if (target == null || requester == null) return;

        String id = target.getId();
        pendingRequests.put(id, requester);

        if (sender != null) {
            requesters.put(id, sender);
        } else {
            requesters.remove(id);
        }

        AtomicInteger count = new AtomicInteger(0);
        String actionName = getTypeName();

        ScheduledTask task = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, scheduledTask -> {
            if (count.getAndIncrement() >= Config.InviteDuration || !notifyTargetClan(target, requester)) {
                removeRequest(target);
                ClanHandler.broadcastClanMessage(requester,
                        ClanMessages.broadcast(ClanMessages.BC_REQUEST_EXPIRED, "action", actionName, "clan", target.getName()));
                scheduledTask.cancel();
            }
        }, 1L, 20L * 60);

        ScheduledTask old = tasks.put(id, task);
        if (old != null) old.cancel();
    }

    private boolean notifyTargetClan(Clan target, Clan requester) {
        boolean notified = false;

        for (UUID uuid : target.getMembers().keySet()) {
            Player targetPlayer = Bukkit.getPlayer(uuid);
            if (targetPlayer == null || !targetPlayer.isOnline()) continue;

            if (!EnumSet.of(ClanRoles.LEADER, ClanRoles.SUB_LEADER).contains(target.getRole(uuid))) continue;

            notifyTargetPlayer(targetPlayer, target, requester);
            notified = true;
        }

        return notified;
    }

    private void notifyTargetPlayer(Player player, Clan target, Clan requester) {
        String cleanTag = Utils.getTag(requester.getTag());
        String acceptCmd = "/clan aceitar";
        String rejectCmd = "/clan rejeitar";
        String actionName = getTypeName();
        String text = ClanMessages.format(ClanMessages.NOTIFY_REQUEST,
                "clan", ClanMessages.clanLabel(requester.getName(), cleanTag),
                "action", actionName);

        player.getScheduler().run(plugin, task -> {
            UiSoundsAPI.tell(player);

            if (isBedrock(player)) {
                String body = TEXT + "Pedido de " + MUTED + actionName + "\n"
                        + TEXT + requester.getName() + " " + tagBracket(cleanTag);
                MineSkyDialog.Builder dialog = MineSkyDialog.builder()
                        .title(TITLE_SUB + "Pedido de " + actionName)
                        .multiActionColumns(1);
                dialogBody(dialog, body);
                dialog.button(confirmPositive("Aceitar", p -> p.performCommand("clan aceitar")));
                dialog.button(confirmDanger("Recusar", p -> p.performCommand("clan rejeitar")));
                dialog.show(player);
                return;
            }

            player.sendMessage(Utils.c(text));
            player.sendMessage(buildOptions(acceptCmd, rejectCmd));

        }, null);
    }

    private Component buildOptions(String acceptCmd, String rejectCmd) {
        Component accept = createOption(ClanMessages.NOTIFY_ACCEPT, ClanMessages.NOTIFY_ACCEPT_HOVER, acceptCmd);
        Component reject = createOption(ClanMessages.NOTIFY_REJECT, ClanMessages.NOTIFY_REJECT_HOVER, rejectCmd);

        return LegacyComponentSerializer.legacySection().deserialize(Utils.c(ClanMessages.NOTIFY_RESPONSE))
                .append(accept)
                .append(Component.text(" "))
                .append(reject);
    }

    private Component createOption(String text, String hover, String command) {
        return LegacyComponentSerializer.legacySection().deserialize(Utils.c(text))
                .hoverEvent(HoverEvent.showText(LegacyComponentSerializer.legacySection().deserialize(Utils.c(hover))))
                .clickEvent(ClickEvent.runCommand(command));
    }

    private String getTypeName() {
        return type == ClanRequestType.ALLY ? "aliança" : "paz";
    }

    public void handleLogin(Player player, Clan clan) {
        if (clan == null || !EnumSet.of(ClanRoles.LEADER, ClanRoles.SUB_LEADER).contains(clan.getRole(player.getUniqueId()))) {
            return;
        }

        String id = clan.getId();
        if (pendingRequests.containsKey(id)) {
            Clan requester = pendingRequests.get(id);
            notifyTargetPlayer(player, clan, requester);
        }
    }

    private boolean isBedrock(Player player) {
        DialogAPI api = DialogAPI.get();
        if (api != null) {
            return api.isBedrock(player);
        }

        return player.getName().startsWith(".") || player.getName().startsWith("*");
    }
}