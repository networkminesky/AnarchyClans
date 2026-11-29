package anarchy.minesky.dialogs;

import anarchy.minesky.core.api.dialogapi.DialogButton;
import anarchy.minesky.core.api.dialogapi.DialogResponse;
import anarchy.minesky.core.api.dialogapi.MineSkyDialog;
import anarchy.minesky.AnarchyClans;
import anarchy.minesky.data.Clan;
import anarchy.minesky.utils.ClanSecurity;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.Normalizer;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Tema Vanilla Clean + DonutSMP: paleta hex, {@link #tiny(String)} em rótulos/tags, helpers de botão.
 */
public final class ClanDialogTheme {

    public static final int BUTTON_WIDTH = 150;
    public static final int WIDE_BUTTON_WIDTH = 200;
    public static final int GRID_BUTTON_WIDTH = 108;
    public static final int EXIT_WIDTH = 150;

    public static final String ACCENT = "38BDF8";
    public static final String POSITIVE = "4ADE80";
    public static final String DANGER = "F87171";
    public static final String MUTED = "9CA3AF";
    public static final String DIVIDER = "4B5563";
    public static final String TEXT = "FFFFFF";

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

    public static String c(String hex, String content) {
        if (content == null) {
            content = "";
        }
        return "&#" + hex + content;
    }

    /**
     * Tiny letters (small caps). Usar em rótulos estáticos, botões, tooltips e tags de clã.
     * Não usar em nicks, nome completo do clã, números ou valores monetários.
     */
    public static String tiny(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD);
        String stripped = normalized.replaceAll("\\p{M}+", "");
        StringBuilder out = new StringBuilder(stripped.length() + 8);

        for (int i = 0; i < stripped.length(); i++) {
            char mapped = mapLetter(stripped.charAt(i));
            out.append(mapped);
        }
        return out.toString();
    }

  /** @deprecated usar {@link #tiny(String)} */
    @Deprecated
    public static String toSmallCaps(String text) {
        return tiny(text);
    }

    private static char mapLetter(char c) {
        return switch (Character.toLowerCase(c)) {
            case 'a' -> 'ᴀ';
            case 'b' -> 'ʙ';
            case 'c' -> 'ᴄ';
            case 'd' -> 'ᴅ';
            case 'e' -> 'ᴇ';
            case 'f' -> 'ꜰ';
            case 'g' -> 'ɢ';
            case 'h' -> 'ʜ';
            case 'i' -> 'ɪ';
            case 'j' -> 'ᴊ';
            case 'k' -> 'ᴋ';
            case 'l' -> 'ʟ';
            case 'm' -> 'ᴍ';
            case 'n' -> 'ɴ';
            case 'o' -> 'ᴏ';
            case 'p' -> 'ᴘ';
            case 'q' -> 'ǫ';
            case 'r' -> 'ʀ';
            case 's' -> 's';
            case 't' -> 'ᴛ';
            case 'u' -> 'ᴜ';
            case 'v' -> 'ᴠ';
            case 'w' -> 'ᴡ';
            case 'x' -> 'x';
            case 'y' -> 'ʏ';
            case 'z' -> 'ᴢ';
            default -> c;
        };
    }

    /** Tag de clã entre colchetes com tiny letters + cor ACCENT. */
    public static String tagBracket(String tag) {
        String safe = tag == null ? "" : ClanSecurity.stripFormatting(tag);
        return c(ACCENT, "[" + tiny(safe) + "]");
    }

    /**
     * Corpo do dialog (legacy hex → {@code Component} via {@link MineSkyDialog.Builder#body(String)}).
     * Largura de quebra ~200px no renderer; mantenha linhas curtas (ver layouts nos dialogs).
     */
    public static MineSkyDialog.Builder dialogBody(MineSkyDialog.Builder dialog, String legacyText) {
        return dialog.body(legacyText);
    }

    /** Agenda abertura/UI na thread da entidade (Folia-safe). */
    public static void runOnPlayer(Player player, Runnable action) {
        if (player == null || action == null) {
            return;
        }
        player.getScheduler().run(AnarchyClans.getInstance(), task -> action.run(), null);
    }

    public static String sc(String hex, String staticPortuguese) {
        return c(hex, tiny(staticPortuguese));
    }

    public static String divider() {
        return c(DIVIDER, "  •  ");
    }

    public static String pipe() {
        return c(DIVIDER, "  |  ");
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

    public static String formatXp(double xp) {
        if (xp == Math.rint(xp)) {
            return String.valueOf((long) xp);
        }
        return XP_FORMAT.format(xp);
    }

    /** Valores grandes em forma compacta (ex: 2500 → 2.5k). */
    public static String formatCompact(double value) {
        if (value >= 1_000_000) {
            return XP_FORMAT.format(value / 1_000_000) + "M";
        }
        if (value >= 1_000) {
            return XP_FORMAT.format(value / 1_000) + "k";
        }
        return formatXp(value);
    }

    private static String formatGrouped(long value) {
        DecimalFormat df = new DecimalFormat("#,###", PT_BR);
        return df.format(value);
    }

    public static String membersCount(Clan clan) {
        return clan.getMembers().size() + "/" + clan.getMemberLimit();
    }

    public static String pageTitle(String staticBase, int page, int totalPages) {
        return c(TEXT, tiny(staticBase) + " (" + page + "/" + totalPages + ")");
    }

    public static DialogButton button(String staticLabel, String color, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(sc(color, staticLabel))
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(onClick)
                .build();
    }

    public static DialogButton button(String staticLabel, String color, String tooltip, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(sc(color, staticLabel))
                .tooltip(tooltip)
                .width(BUTTON_WIDTH)
                .closeOnClick(false)
                .onClick(onClick)
                .build();
    }

    public static DialogButton wideButton(String staticLabel, String color, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(sc(color, staticLabel))
                .width(WIDE_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton inputWideButton(String staticLabel, String color, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(sc(color, staticLabel))
                .width(WIDE_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton confirmPositiveWide(String staticLabel, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(sc(POSITIVE, staticLabel))
                .width(WIDE_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton confirmDangerWide(String staticLabel, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(sc(DANGER, staticLabel))
                .width(WIDE_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton gridButton(String staticLabel, String color, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(sc(color, staticLabel))
                .width(GRID_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton gridButton(String legacyLabel, int width, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(legacyLabel)
                .width(width)
                .onClick(onClick)
                .build();
    }

    public static DialogButton inputButton(String staticLabel, String color, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(sc(color, staticLabel))
                .width(BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton inputGridButton(String staticLabel, String color, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(sc(color, staticLabel))
                .width(GRID_BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    /** Rodapé centralizado (exit); não usar {@link #button} na grade para Voltar. */
    public static void exitBack(MineSkyDialog.Builder dialog, Consumer<Player> onClick) {
        dialog.button(DialogButton.builder()
                .label(sc(DANGER, "Voltar"))
                .width(EXIT_WIDTH)
                .closeOnClick(true)
                .onClick(onClick)
                .build());
    }

    public static void exitClose(MineSkyDialog.Builder dialog, Consumer<Player> onClick) {
        dialog.cancelButton(sc(DANGER, "Fechar"), onClick);
    }

    public static DialogButton confirmPositive(String staticLabel, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(sc(POSITIVE, staticLabel))
                .width(BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton confirmPositive(String staticLabel, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(sc(POSITIVE, staticLabel))
                .width(BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton confirmDanger(String staticLabel, Consumer<Player> onClick) {
        return DialogButton.builder()
                .label(sc(DANGER, staticLabel))
                .width(BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton confirmDanger(String staticLabel, BiConsumer<Player, DialogResponse> onClick) {
        return DialogButton.builder()
                .label(sc(DANGER, staticLabel))
                .width(BUTTON_WIDTH)
                .onClick(onClick)
                .build();
    }

    public static DialogButton pagePrev(Consumer<Player> action) {
        return button("← Anterior", MUTED, action);
    }

    public static DialogButton pageNext(Consumer<Player> action) {
        return button("Próxima →", MUTED, action);
    }
}