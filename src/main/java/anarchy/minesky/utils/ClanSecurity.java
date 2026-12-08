package anarchy.minesky.utils;

import anarchy.minesky.config.Config;

import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Sanitização de texto, validação de valores e rate-limit para ações sensíveis.
 */
public final class ClanSecurity {

    public static final int MAX_CHAT_LENGTH = 256;
    public static final int MIN_CLAN_NAME_LENGTH = 2;
    public static final int MAX_DESCRIPTION_LENGTH = 120;
    public static final int MAX_BANK_AMOUNT = 100_000_000;

    public static final long BANK_ACTION_COOLDOWN_MS = 500L;
    public static final long CLAN_CREATE_COOLDOWN_MS = 3_000L;
    public static final long CLAN_TAG_EDIT_COOLDOWN_MS = 2_000L;

    private static final Pattern MINIMESSAGE_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern CONTROL_CHARS = Pattern.compile("\\p{C}");

    private static final ConcurrentHashMap<UUID, Long> LAST_BANK = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Long> LAST_CREATE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Long> LAST_TAG_EDIT = new ConcurrentHashMap<>();

    private ClanSecurity() {
    }

    public static boolean tryRateLimit(ConcurrentHashMap<UUID, Long> map, UUID playerId, long cooldownMs) {
        long now = System.currentTimeMillis();
        Long last = map.get(playerId);
        if (last != null && now - last < cooldownMs) {
            return false;
        }
        map.put(playerId, now);
        return true;
    }

    public static boolean isBankActionAllowed(UUID playerId) {
        Long last = LAST_BANK.get(playerId);
        if (last == null) {
            return true;
        }
        return System.currentTimeMillis() - last >= BANK_ACTION_COOLDOWN_MS;
    }

    public static void recordBankAction(UUID playerId) {
        LAST_BANK.put(playerId, System.currentTimeMillis());
    }

    /**
     * Verifica cooldown bancário sem gravar timestamp.
     * Gravar apenas com {@link #recordBankAction} após transação concluída com sucesso
     * (nunca em bloqueio, validação falha ou tentativa abortada).
     */
    public static boolean tryBankAction(UUID playerId) {
        return isBankActionAllowed(playerId);
    }

    public static boolean tryCreateClan(UUID playerId) {
        return tryRateLimit(LAST_CREATE, playerId, CLAN_CREATE_COOLDOWN_MS);
    }

    public static boolean tryTagEdit(UUID playerId) {
        return tryRateLimit(LAST_TAG_EDIT, playerId, CLAN_TAG_EDIT_COOLDOWN_MS);
    }

    public static String sanitizeChatMessage(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String stripped = stripFormatting(raw.trim());
        stripped = CONTROL_CHARS.matcher(stripped).replaceAll("");
        stripped = MINIMESSAGE_TAG.matcher(stripped).replaceAll("");
        if (stripped.length() > MAX_CHAT_LENGTH) {
            stripped = stripped.substring(0, MAX_CHAT_LENGTH);
        }
        return stripped;
    }

    public static String sanitizeClanName(String raw) {
        if (raw == null) {
            return "";
        }
        String name = stripFormatting(raw.trim());
        name = CONTROL_CHARS.matcher(name).replaceAll("");
        name = MINIMESSAGE_TAG.matcher(name).replaceAll("");
        name = name.replaceAll("\\s+", " ");
        if (Config.NameLimit > 0 && name.length() > Config.NameLimit) {
            name = name.substring(0, Config.NameLimit);
        }
        return name;
    }

    public static String sanitizeDescription(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String desc = stripFormatting(raw.trim());
        desc = CONTROL_CHARS.matcher(desc).replaceAll("");
        desc = MINIMESSAGE_TAG.matcher(desc).replaceAll("");
        if (desc.length() > MAX_DESCRIPTION_LENGTH) {
            desc = desc.substring(0, MAX_DESCRIPTION_LENGTH);
        }
        return desc.isBlank() ? null : desc;
    }

    public static String stripFormatting(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        return Utils.stripColor(input.replace('&', '§'));
    }

    public static OptionalInt parseBankAmount(String raw) {
        if (raw == null || raw.isBlank()) {
            return OptionalInt.empty();
        }
        String clean = raw.trim().replace(",", "").replace(".", "");
        if (clean.isEmpty() || !clean.matches("\\d+")) {
            return OptionalInt.empty();
        }
        try {
            long value = Long.parseLong(clean);
            if (value <= 0 || value > MAX_BANK_AMOUNT) {
                return OptionalInt.empty();
            }
            if (value > Integer.MAX_VALUE) {
                return OptionalInt.empty();
            }
            return OptionalInt.of((int) value);
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }
}