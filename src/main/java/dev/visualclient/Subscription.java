package dev.visualclient;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Срок подписки. Лаунчер передаёт -Djude.subUntil (миллисекунды Unix, -1 = бессрочно) и -Djude.uid.
 * Без лаунчера берётся значение, заданное командой .sub.
 */
public final class Subscription {
    /** Свойство JVM, а если его нет, переменная окружения от лаунчера. */
    private static String fromLauncher(String property, String env) {
        String v = System.getProperty(property, "");
        if (!v.isEmpty()) return v;
        String e = System.getenv(env);
        return e == null ? "" : e;
    }

    /** UID аккаунта из лаунчера или пустая строка. */
    public static String uid() {
        return fromLauncher("jude.uid", "JUDE_UID");
    }

    public static boolean forever() {
        return "-1".equals(fromLauncher("jude.subUntil", "JUDE_SUB_UNTIL"));
    }

    private static LocalDateTime end() {
        String until = fromLauncher("jude.subUntil", "JUDE_SUB_UNTIL");
        if (until.matches("\\d{1,15}"))
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(Long.parseLong(until)), ZoneId.systemDefault());
        String v = Config.subEnd;
        try {
            return v.length() > 10 ? LocalDateTime.parse(v) : LocalDate.parse(v).atStartOfDay();
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Полных часов до конца; -1, если срок не задан. */
    public static long hoursLeft() {
        LocalDateTime e = end();
        return e == null ? -1 : Math.max(0, Duration.between(LocalDateTime.now(), e).toHours());
    }

    public static boolean expired() {
        LocalDateTime e = end();
        return e != null && !e.isAfter(LocalDateTime.now());
    }

    public static String left() {
        if (forever()) return "бессрочно";
        long h = hoursLeft();
        if (h < 0) return "не задана (.sub)";
        return expired() ? "закончилась" : h / 24 + " дн. " + h % 24 + " ч.";
    }

    /** Принимает число дней или дату ГГГГ-ММ-ДД. false, если разобрать не удалось. */
    public static boolean set(String value) {
        if (!fromLauncher("jude.subUntil", "JUDE_SUB_UNTIL").isEmpty()) return true; // срок задаёт лаунчер
        try {
            LocalDateTime end = value.matches("\\d{1,5}")
                    ? LocalDateTime.now().plusDays(Integer.parseInt(value)).truncatedTo(ChronoUnit.MINUTES)
                    : LocalDate.parse(value).atStartOfDay();
            Config.subEnd = end.toString();
            Config.save();
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
