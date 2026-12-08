package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.commands.ClanCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyEconomyHook;
import anarchy.minesky.messages.ClanMessages;
import anarchy.minesky.utils.ClanSecurity;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class BankSubCommand extends SubCommand {

    private static final Set<UUID> BANK_IN_FLIGHT = ConcurrentHashMap.newKeySet();

    @Override
    public String getName() {
        return "banco";
    }

    @Override
    public String getDescription() {
        return "Gerencia o banco do clã";
    }

    @Override
    public String getUsage() {
        return "/clan banco <depositar,sacar,saldo> [quantidade]";
    }

    @Override
    public List<String> getAliases() {
        return List.of("bank");
    }

    @Override
    public boolean getAdminCommand() {
        return false;
    }

    @Override
    public void perform(Player player, String[] args) {
        Clan clan = ClanHandler.getClanByPlayer(player.getUniqueId());
        if (clan == null) {
            sendError(player, ClanMessages.ERR_NOT_IN_CLAN);
            return;
        }

        if (args.length < 2 || args[1].equalsIgnoreCase("saldo")) {
            FeedbackAPI.display(player, ClanMessages.format(ClanMessages.INFO_BANK_BALANCE,
                    "amount", ClanMessages.moneyGreen(clan.getBalance())));
            return;
        }

        if (args.length < 3) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return;
        }

        OptionalInt parsed = ClanSecurity.parseBankAmount(args[2]);
        if (parsed.isEmpty()) {
            sendError(player, ClanMessages.ERR_INVALID_VALUE);
            return;
        }
        int value = parsed.getAsInt();

        String action = args[1].toLowerCase();

        switch (action) {
            case "depositar", "deposit" -> handleDeposit(player, clan, value);
            case "sacar", "withdraw" -> handleWithdraw(player, clan, value);
            default -> sendError(player, ClanMessages.ERR_INVALID_OPTION);
        }
    }

    private boolean beginBankTransaction(Player player) {
        UUID id = player.getUniqueId();
        if (!BANK_IN_FLIGHT.add(id)) {
            sendError(player, ClanMessages.ERR_WAIT_TRANSACTION);
            return false;
        }
        if (!ClanSecurity.tryBankAction(id)) {
            BANK_IN_FLIGHT.remove(id);
            sendError(player, ClanMessages.ERR_WAIT_TRANSACTION);
            return false;
        }
        return true;
    }

    private void endBankTransaction(UUID playerId) {
        BANK_IN_FLIGHT.remove(playerId);
    }

    private void handleDeposit(Player player, Clan clan, int value) {
        if (ClanHandler.getClanByPlayer(player.getUniqueId()) != clan) {
            sendError(player, ClanMessages.ERR_NOT_IN_CLAN_ANYMORE);
            return;
        }

        if (!beginBankTransaction(player)) {
            return;
        }

        AnarchyEconomyHook.withdraw(player, value, success -> {
            try {
            if (!success) {
                sendError(player, ClanMessages.ERR_INSUFFICIENT_BALANCE);
                return;
            }

            synchronized (clan) {
                if (!clan.deposit(value)) {
                    AnarchyEconomyHook.deposit(player, value, refunded -> {
                        if (!refunded) {
                            AnarchyClans.l.warning("[CLÃS] Falha ao reembolsar depósito de " + player.getName());
                        }
                    });
                    sendError(player, ClanMessages.ERR_BANK_CREDIT_FAILED);
                    return;
                }
            }
            ClanHandler.saveClanImmediately(clan);
            ClanSecurity.recordBankAction(player.getUniqueId());

            ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_DEPOSIT,
                    "player", player.getName(), "amount", ClanMessages.moneyGreen(value)));
            ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_DEPOSIT,
                    "amount", ClanMessages.moneyGreen(value),
                    "balance", ClanMessages.moneyGreen(clan.getBalance())));
            AnarchyClans.l.info("[CLÃS] " + player.getName() + " depositou $" + value + " no clã " + clan.getName());
            } finally {
                endBankTransaction(player.getUniqueId());
            }
        });
    }

    private void handleWithdraw(Player player, Clan clan, int value) {
        if (!ClanRoles.isLeaders(clan.getRole(player.getUniqueId()))) {
            sendError(player, ClanMessages.ERR_LEADERS_BANK_WITHDRAW);
            return;
        }

        if (ClanHandler.getClanByPlayer(player.getUniqueId()) != clan) {
            sendError(player, ClanMessages.ERR_NOT_IN_CLAN_ANYMORE);
            return;
        }

        if (!beginBankTransaction(player)) {
            return;
        }

        boolean withdrawn;
        synchronized (clan) {
            withdrawn = clan.withdraw(value);
        }
        if (!withdrawn) {
            endBankTransaction(player.getUniqueId());
            sendError(player, ClanMessages.ERR_CLAN_BANK_INSUFFICIENT);
            return;
        }

        AnarchyEconomyHook.deposit(player, value, success -> {
            try {
            if (!success) {
                synchronized (clan) {
                    clan.deposit(value);
                }
                ClanHandler.saveClanImmediately(clan);
                sendError(player, ClanMessages.ERR_BANK_DEPOSIT_FAILED);
                return;
            }

            ClanHandler.saveClanImmediately(clan);
            ClanSecurity.recordBankAction(player.getUniqueId());

            ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.BC_WITHDRAW,
                    "player", player.getName(), "amount", ClanMessages.money(value)));
            ClanCommand.sendSuccess(player, ClanMessages.format(ClanMessages.OK_WITHDRAW,
                    "amount", ClanMessages.money(value),
                    "balance", ClanMessages.moneyGreen(clan.getBalance())));
            AnarchyClans.l.info("[CLÃS] " + player.getName() + " sacou $" + value + " do clã " + clan.getName());
            } finally {
                endBankTransaction(player.getUniqueId());
            }
        });
    }
}