package anarchy.minesky.commands.subcommands.clans.admin;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.commands.subcommands.SubCommand;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.messages.ClanMessages;
import org.bukkit.entity.Player;

import java.util.List;

import static anarchy.minesky.commands.ClanCommand.sendError;

public class BankAdminSubCommand extends SubCommand {

    @Override
    public String getName() {
        return "banco-admin";
    }

    @Override
    public String getDescription() {
        return "Gerenciar banco de um clã";
    }

    @Override
    public String getUsage() {
        return "/clan admin banco-admin <dar,tirar,resetar,saldo,setar> <tag> [quantidade]";
    }

    @Override
    public List<String> getAliases() {
        return List.of("bank-admin");
    }

    @Override
    public boolean getAdminCommand() {
        return true;
    }

    @Override
    public void perform(Player player, String[] args) {
        if (args.length < 3) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return;
        }

        String action = args[1].toLowerCase();
        String tag = args[2];

        Clan clan = ClanHandler.getClanByTag(tag);
        if (clan == null) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_CLAN_TAG_NOT_FOUND, "tag", tag));
            return;
        }

        switch (action) {
            case "saldo" -> FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_BANK_INFO,
                    "clan", clan.getName(), "amount", ClanMessages.moneyGreen(clan.getBalance())));

            case "dar" -> {
                Integer amount = parsePositiveAmount(player, args, 3);
                if (amount == null) return;

                clan.deposit(amount);
                ClanHandler.saveClan(clan);

                ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.ADMIN_BANK_BC_ADD,
                        "amount", ClanMessages.moneyGreen(amount)));
                FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_BANK_ADD,
                        "amount", ClanMessages.moneyGreen(amount), "clan", clan.getName()));
                AnarchyClans.l.info("[ADMIN] " + player.getName() + " depositou $" + amount + " no clã " + clan.getName());
            }

            case "tirar" -> {
                Integer amount = parsePositiveAmount(player, args, 3);
                if (amount == null) return;

                if (!clan.withdraw(amount)) {
                    sendError(player, ClanMessages.ERR_CLAN_BANK_INSUFFICIENT);
                    return;
                }
                ClanHandler.saveClan(clan);

                ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.ADMIN_BANK_BC_REMOVE,
                        "amount", ClanMessages.money(amount)));
                FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_BANK_REMOVE,
                        "amount", ClanMessages.money(amount), "clan", clan.getName()));
                AnarchyClans.l.info("[ADMIN] " + player.getName() + " retirou $" + amount + " do clã " + clan.getName());
            }

            case "setar" -> {
                Integer amount = parsePositiveAmount(player, args, 3);
                if (amount == null) return;

                clan.setBalance(amount);
                ClanHandler.saveClan(clan);

                ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.ADMIN_BANK_BC_SET,
                        "amount", ClanMessages.moneyGreen(amount)));
                FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_BANK_SET,
                        "clan", clan.getName(), "amount", ClanMessages.moneyGreen(amount)));
                AnarchyClans.l.info("[ADMIN] " + player.getName() + " definiu o banco do clã " + clan.getName() + " para $" + amount);
            }

            case "resetar" -> {
                clan.setBalance(0);
                ClanHandler.saveClan(clan);

                ClanHandler.broadcastClanMessage(clan, ClanMessages.broadcast(ClanMessages.ADMIN_BANK_BC_RESET));
                FeedbackAPI.display(player, ClanMessages.format(ClanMessages.ADMIN_BANK_RESET, "clan", clan.getName()));
                AnarchyClans.l.info("[ADMIN] " + player.getName() + " resetou o banco do clã " + clan.getName());
            }

            default -> sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
        }
    }

    private Integer parsePositiveAmount(Player player, String[] args, int index) {
        if (args.length <= index) {
            sendError(player, ClanMessages.format(ClanMessages.ERR_USAGE, "usage", getUsage()));
            return null;
        }

        try {
            int value = Integer.parseInt(args[index]);
            if (value < 0) {
                sendError(player, ClanMessages.ERR_ADMIN_NEGATIVE);
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            sendError(player, ClanMessages.ERR_ADMIN_QUANTITY);
            return null;
        }
    }
}