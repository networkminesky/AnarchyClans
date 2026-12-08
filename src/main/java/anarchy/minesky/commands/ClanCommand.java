package anarchy.minesky.commands;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.commands.subcommands.clans.CreateSubCommand;
import anarchy.minesky.commands.subcommands.clans.*;
import anarchy.minesky.commands.subcommands.clans.admin.*;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.dialogs.ClanDialog;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.Utils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ClanCommand implements CommandExecutor {

    private final Set<SubCommand> subCommands = new HashSet<>();

    public ClanCommand(AnarchyClans plugin) {
        register(
                new AcceptSubCommand(),
                new AllySubCommand(),
                new BankSubCommand(),
                new BannerSubCommand(),
                new CreateSubCommand(),
                new DemoteSubCommand(),
                new DisbandSubCommand(),
                new EditSubCommand(),
                new InviteSubCommand(),
                new KickSubCommand(),
                new LeaveSubCommand(),
                new MembersSubCommand(),
                new PromoteSubCommand(),
                new RejectSubCommand(),
                new RivalSubCommand(),
                new BankAdminSubCommand(),
                new DemoteAdminSubCommand(),
                new ForceJoinSubCommand(),
                new PromoteAdminSubCommand(),
                new ReloadSubCommand(),
                new SpySubCommand(),
                new isconnectedSubCommand(),
                new DadosAdminSubCommand(),
                new TrustSubCommand()
        );
    }

    private void register(SubCommand... commands) {
        Collections.addAll(this.subCommands, commands);
    }

    public Set<SubCommand> getSubCommands() {
        return Collections.unmodifiableSet(subCommands);
    }

    public Optional<SubCommand> getSubCommand(String name) {
        return resolveSubCommand(name, false);
    }

    public Optional<SubCommand> getAdminSubCommand(String name) {
        return resolveSubCommand(name, true).filter(SubCommand::getAdminCommand);
    }

    private Optional<SubCommand> resolveSubCommand(String name, boolean preferAdmin) {
        List<SubCommand> matches = subCommands.stream().filter(cmd -> cmd.matches(name)).toList();
        if (matches.isEmpty()) return Optional.empty();
        if (matches.size() == 1) return Optional.of(matches.getFirst());

        Optional<SubCommand> preferred = matches.stream()
                .filter(cmd -> cmd.getAdminCommand() == preferAdmin)
                .findFirst();
        return preferred.isPresent() ? preferred : Optional.of(matches.getFirst());
    }

    @Override
    public boolean onCommand(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String lbl, @NotNull String[] args) {
        if (!(s instanceof Player player)) {
            s.sendMessage(Utils.c(ClanMessages.ERR_PLAYER_ONLY));
            return true;
        }

        if (args.length == 0) {
            ClanDialog.open(player);
            return true;
        }

        String subName = args[0].toLowerCase();

        if (subName.equals("help") || subName.equals("ajuda")) {
            commandList(player);
            return true;
        }

        if (subName.equals("admin")) {
            if (!player.hasPermission("anarchyclans.admin")) {
                sendError(player, ClanMessages.ERR_NO_PERMISSION);
                return true;
            }

            if (args.length < 2) {
                sendError(player, ClanMessages.ERR_ADMIN_USAGE);
                return true;
            }

            String adminCmd = args[1];
            Optional<SubCommand> sub = getAdminSubCommand(adminCmd);

            if (sub.isEmpty()) {
                sendError(player, ClanMessages.ERR_ADMIN_SUB_NOT_FOUND);
                return true;
            }

            sub.get().perform(player, Arrays.copyOfRange(args, 1, args.length));
            return true;
        }

        getSubCommand(subName).ifPresentOrElse(sub -> {
            if (sub.getAdminCommand()) {
                sendError(player, ClanMessages.ERR_COMMAND_NOT_FOUND);
                return;
            }
            if (!canUse(player, sub)) {
                sendError(player, ClanMessages.ERR_NO_PERMISSION);
                return;
            }
            sub.perform(player, args);
        }, () -> sendError(player, ClanMessages.ERR_COMMAND_NOT_FOUND));

        return true;
    }

    public void commandList(CommandSender s) {
        s.sendMessage(Utils.c(ClanMessages.LIST_HELP_HEADER));
        s.sendMessage(Utils.c(ClanMessages.LIST_HELP_DIVIDER));
        subCommands.stream()
                .filter(sub -> canUse(s, sub))
                .forEach(sub -> s.sendMessage(Utils.c(ClanMessages.format(
                        ClanMessages.LIST_HELP_LINE,
                        "usage", sub.getUsage(),
                        "description", sub.getDescription()))));
        s.sendMessage(Utils.c(ClanMessages.LIST_HELP_DIVIDER));
    }

    public static boolean canUse(CommandSender sender, SubCommand sub) {
        if (sub.getAdminCommand()) {
            return sender.hasPermission("anarchyclans.admin");
        }
        String permission = sub.getPermission();
        return permission == null || sender.hasPermission(permission);
    }

    public static void sendError(Player player, String message) {
        FeedbackAPI.display(player, message, FeedbackPriority.HIGH);
        UiSoundsAPI.error(player);
    }

    public static void sendSuccess(Player player, String message) {
        FeedbackAPI.display(player, message, FeedbackPriority.NORMAL);
        UiSoundsAPI.success(player);
    }
}