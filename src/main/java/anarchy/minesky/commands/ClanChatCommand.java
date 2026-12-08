package anarchy.minesky.commands;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanChatType;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.ClanSecurity;
import anarchy.minesky.utils.Utils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ClanChatCommand implements CommandExecutor, TabCompleter {

    private final AnarchyClans plugin;
    private final ClanChatType type;

    public ClanChatCommand(AnarchyClans plugin, ClanChatType type) {
        this.plugin = plugin;
        this.type = type;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (!(s instanceof Player player)) {
            s.sendMessage(Utils.c(ClanMessages.ERR_PLAYER_ONLY));
            return true;
        }

        if (args.length == 0) {
            ClanCommand.sendError(player, ClanMessages.format(ClanMessages.ERR_CHAT_USAGE, "cmd", label));
            return true;
        }

        Clan guild = ClanHandler.getClanByPlayer(player.getUniqueId());
        if (guild == null) {
            ClanCommand.sendError(player, ClanMessages.ERR_NOT_IN_CLAN);
            return true;
        }

        if (type == ClanChatType.ALLY && guild.getRole(player.getUniqueId()) == ClanRoles.RECRUIT) {
            ClanCommand.sendError(player, ClanMessages.ERR_CHAT_RECRUIT);
            return true;
        }

        String message = ClanSecurity.sanitizeChatMessage(String.join(" ", args));
        if (message.isBlank()) {
            ClanCommand.sendError(player, ClanMessages.ERR_CHAT_EMPTY);
            return true;
        }

        switch (type) {
            case CLAN -> ClanHandler.broadcastClanChat(player, guild, message, false);
            case ALLY -> ClanHandler.broadcastClanChat(player, guild, message, true);
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String lbl, @NotNull String[] args) {
        return Utils.getOnlinePlayerNames();
    }
}