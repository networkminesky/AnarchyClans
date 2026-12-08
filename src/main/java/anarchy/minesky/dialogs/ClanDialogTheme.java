package anarchy.minesky.dialogs;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.DialogResponse;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.core.api.feedback.FeedbackAPI;
import anarchy.minesky.core.api.feedback.FeedbackPriority;
import anarchy.minesky.core.api.sounds.UiSoundsAPI;
import anarchy.minesky.data.Clan;
import anarchy.minesky.handlers.ClanHandler;
import anarchy.minesky.utils.Utils;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Tema vanilla (estilo menu Amigos): cores legacy {@code &}, texto natural, sem small-caps.
 */
public final class ClanDialogTheme {

    public static final int BUTTON_WIDTH = 200;
    public static final int WIDE_BUTTON_WIDTH = 200;
    public static final int EXIT_WIDTH = 200;

    public static final String TITLE_MAIN = "&a";
    public static final String TITLE_SUB = "&f";
    public static final String POSITIVE = "&a";
    public static final String DANGER = "&c";
    public static final String MUTED = "&7";
    public static final String DIVIDER = "&8";
    public static final String TEXT = "&f";
    public static final String WARNING = "&e";

    private static final DecimalFormat XP_FORMAT = new DecimalFormat("0.#");
    private static final DecimalFormatSymbols PT_BR = decimalSymbolsPtBr();

    private ClanDialogTheme() {
    }

    private static DecimalFormatSymbols decimalSymbolsPtBr() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.forLanguageTag("pt-BR"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        return symbols;
    }

    public static void notifyError(Player player, String message) {
        FeedbackAPI.display(player, message, FeedbackPriority.HIGH);
        UiSoundsAPI.error(player);
    }

    public static void notifySuccess(Player player, String message) {
        FeedbackAPI.display(player, message, FeedbackPriority.NORMAL);
        UiSoundsAPI.success(player);
    }

    public static String tagBracket(String tag) {
        String safe = tag == null ? "" : Utils.getTag(tag);
        return DIVIDER + "[" + MUTED + safe + DIVIDER + "]";
    }

    public static MineSkyDialog.Builder dialogBody(MineSkyDialog.Builder dialog, String legacyText) {
        return dialog.body(legacyText);
    }

    public static void runOnPlayer(Player player, Runnable action) {
        if (player == null || action == null) {
            return;
        }
        player.getScheduler().run(AnarchyClans.getInstance(), task -> action.run(), null);
    }

    public static String pipe() {
        return " " + DIVIDER + "| ";
    }

    public static String formatMoney(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            return "$0";
        }
        if (amount == Math.rint(amount)) {
            return "$" + formatGrouped((long) amount);
        }
        DecimalFormat df = new DecimalFormat("#,##0.##", PT_BR);
        return "$" + df.format(amount);
    }

    public static String formatMoney(int amount) {
        return formatMoney((double) amount);
    }

    public static String formatCompact(double value) {
        if (value >= 1_000_000) {
            return XP_FORMAT.format(value / 1_000_000) + "M";
        }
        if (value >= 1_000) {
            return XP_FORMAT.format(value / 1_000) + "k";
        }
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        return XP_FORMAT.format(value);
    }

    private static String formatGrouped(long value) {
        DecimalFormat df = new DecimalFormat("#,###", PT_BR);
        return df.format(value);
    }

    public static String membersCount(Clan clan) {
        return clan.getMembers().size() + "/" + clan.getMemberLimit();
    }

    public static String onlineMembersCount(Clan clan) {
        return ClanHandler.getOnlineMembers(clan);
    }

    public static String onlineMembersCount(Clan clan, Player viewer) {
        return ClanHandler.getOnlineMembers(clan, viewer);
    }

    public static String pageTitle(String base, int page, int totalPages) {
        return TITLE_SUB + base + " " + MUTED + "(" + page + "/" + totalPages + ")";
    }

    public static DialogButton button(String label, String color, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(color + label)
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(onClick)
                .build();
    }

    public static DialogButton button(String label, String color, String tooltip, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(color + label)
                .tooltip(tooltip)
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(onClick)
                .build();
    }

    public static DialogButton wideButton(String label, String color, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(color + label)
                .width(WIDE_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton inputWideButton(String label, String color, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(color + label)
                .width(WIDE_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton inputButton(String label, String color, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(color + label)
                .width(BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton confirmPositive(String label, Consumer<Player> onClick) {
        return button(label, POSITIVE, onClick);
    }

    public static DialogButton confirmPositive(String label, BiConsumer<Player, DialogResponse> onClick) {
        return inputButton(label, POSITIVE, onClick);
    }

    public static DialogButton confirmPositiveWide(String label, BiConsumer<Player, DialogResponse> onClick) {
        return inputWideButton(label, POSITIVE, onClick);
    }

    public static DialogButton confirmDanger(String label, Consumer<Player> onClick) {
        return button(label, DANGER, onClick);
    }

    public static DialogButton confirmDanger(String label, BiConsumer<Player, DialogResponse> onClick) {
        return inputButton(label, DANGER, onClick);
    }

    public static DialogButton confirmDangerWide(String label, BiConsumer<Player, DialogResponse> onClick) {
        return inputWideButton(label, DANGER, onClick);
    }

    public static void exitBack(MineSkyDialog.Builder dialog, Consumer<Player> onClick) {
        dialog.button(DialogButton.builder()
                .label(MUTED + "Voltar")
                .width(EXIT_WIDTH)
                .closeOnClick(true)
                .onClick(onClick)
                .build());
    }

    public static void exitClose(MineSkyDialog.Builder dialog, Consumer<Player> onClick) {
        dialog.cancelButton(MUTED + "Fechar", onClick);
    }

    public static DialogButton pagePrev(Consumer<Player> action) {
        return button("Anterior", TEXT, action);
    }

    public static DialogButton pageNext(Consumer<Player> action) {
        return button("Próxima", TEXT, action);
    }
}