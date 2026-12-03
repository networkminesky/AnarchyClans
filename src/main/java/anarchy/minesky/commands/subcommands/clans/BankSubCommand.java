package anarchy.minesky.commands.subcommands.clans;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.enums.ClanRoles;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.hooks.AnarchyEconomyHook;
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
            sendError(player, "&cVocê não pertence a um clã.");
            return;
        }

        if (args.length < 2 || args[1].equalsIgnoreCase("saldo")) {
            FeedbackAPI.display(player, "&7Saldo do clã: &a$" + clan.getBalance());
            return;
        }

        if (args.length < 3) {
            sendError(player, "&cUso: " + getUsage());
            return;
        }

        OptionalInt parsed = ClanSecurity.parseBankAmount(args[2]);
        if (parsed.isEmpty()) {
            sendError(player, "&cValor inválido.");
            return;
        }
        int value = parsed.getAsInt();

        String action = args[1].toLowerCase();

        switch (action) {
            case "depositar", "deposit" -> handleDeposit(player, clan, value);
            case "sacar", "withdraw" -> handleWithdraw(player, clan, value);
            default -> sendError(player, "&cOpção inválida. Use /clan banco <depositar,sacar,saldo> [quantidade]");
        }
    }

    private boolean beginBankTransaction(Player player) {
        UUID id = player.getUniqueId();
        if (!BANK_IN_FLIGHT.add(id)) {
            sendError(player, "&cAguarde um momento antes de outra transação.");
            return false;
        }
        if (!ClanSecurity.tryBankAction(id)) {
            BANK_IN_FLIGHT.remove(id);
            sendError(player, "&cAguarde um momento antes de outra transação.");
            return false;
        }
        return true;
    }

    private void endBankTransaction(UUID playerId) {
        BANK_IN_FLIGHT.remove(playerId);
    }

    private void handleDeposit(Player player, Clan clan, int value) {
        if (ClanHandler.getClanByPlayer(player.getUniqueId()) != clan) {
            sendError(player, "&cVocê não pertence mais a este clã.");
            return;
        }

        if (!beginBankTransaction(player)) {
            return;
        }

        AnarchyEconomyHook.withdraw(player, value, success -> {
            try {
            if (!success) {
                sendError(player, "&cVocê não possui saldo suficiente.");
                return;
            }

            synchronized (clan) {
                if (!clan.deposit(value)) {
                    AnarchyEconomyHook.deposit(player, value, refunded -> {
                        if (!refunded) {
                            AnarchyClans.l.warning("[CLÃS] Falha ao reembolsar depósito de " + player.getName());
                        }
                    });
                    sendError(player, "&cNão foi possível creditar o banco do clã.");
                    return;
                }
            }
            ClanHandler.saveClanImmediately(clan);
            ClanSecurity.recordBankAction(player.getUniqueId());

            ClanHandler.broadcastClanMessage(clan, "&f" + player.getName() + " &7depositou &a$" + value + " &7no banco do clã.");
            FeedbackAPI.display(player, "&aVocê depositou &f$" + value + " &ano banco do clã. &7Saldo atual: &a$" + clan.getBalance() + ".");
            AnarchyClans.l.info("[CLÃS] " + player.getName() + " depositou $" + value + " no clã " + clan.getName());
            } finally {
                endBankTransaction(player.getUniqueId());
            }
        });
    }

    private void handleWithdraw(Player player, Clan clan, int value) {
        if (!ClanRoles.isLeaders(clan.getRole(player.getUniqueId()))) {
            sendError(player, "&cApenas líderes podem sacar do banco do clã.");
            return;
        }

        if (ClanHandler.getClanByPlayer(player.getUniqueId()) != clan) {
            sendError(player, "&cVocê não pertence mais a este clã.");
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
            sendError(player, "&cO clã não possui saldo suficiente.");
            return;
        }

        AnarchyEconomyHook.deposit(player, value, success -> {
            try {
            if (!success) {
                synchronized (clan) {
                    clan.deposit(value);
                }
                ClanHandler.saveClanImmediately(clan);
                sendError(player, "&cErro ao depositar em sua conta.");
                return;
            }

            ClanHandler.saveClanImmediately(clan);
            ClanSecurity.recordBankAction(player.getUniqueId());

            ClanHandler.broadcastClanMessage(clan, "&f" + player.getName() + " &7sacou &c$" + value + " &7do banco do clã.");
            FeedbackAPI.display(player, "&aVocê sacou &f$" + value + " &ado banco do clã. &7Saldo atual: &a$" + clan.getBalance() + ".");
            AnarchyClans.l.info("[CLÃS] " + player.getName() + " sacou $" + value + " do clã " + clan.getName());
            } finally {
                endBankTransaction(player.getUniqueId());
            }
        });
    }
}