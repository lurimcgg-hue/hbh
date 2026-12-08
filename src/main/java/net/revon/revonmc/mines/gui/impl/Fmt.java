package net.revon.revonmc.mines.gui.impl;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small text helpers for the menus. */
public final class Fmt {

    private static final Pattern TIME_PART = Pattern.compile("(\\d{1,9})([smhd]?)", Pattern.CASE_INSENSITIVE);

    private Fmt() {
    }

    /** 3725 -> "1h 2m 5s". Negative means "no timer". */
    public static String duration(long seconds) {
        if (seconds < 0) {
            return "disabled";
        }
        if (seconds == 0) {
            return "0s";
        }
        long d = seconds / 86400;
        long h = (seconds % 86400) / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) {
            sb.append(d).append("d ");
        }
        if (h > 0) {
            sb.append(h).append("h ");
        }
        if (m > 0) {
            sb.append(m).append("m ");
        }
        if (s > 0) {
            sb.append(s).append("s");
        }
        return sb.toString().trim();
    }

    /**
     * "90", "30s", "5m", "2h", "1d" or a mix like "1h30m" -> seconds. A bare number means seconds.
     *
     * @return the seconds, or -1 when the text is not a valid time (or is 0)
     */
    public static int parseSeconds(String input) {
        if (input == null) {
            return -1;
        }
        String text = input.replace(" ", "");
        if (text.isEmpty()) {
            return -1;
        }
        Matcher matcher = TIME_PART.matcher(text);
        long total = 0;
        int end = 0;
        while (matcher.find()) {
            if (matcher.start() != end) {
                return -1;
            }
            end = matcher.end();
            long amount = Long.parseLong(matcher.group(1));
            long multiplier = switch (matcher.group(2).toLowerCase(Locale.ROOT)) {
                case "m" -> 60L;
                case "h" -> 3600L;
                case "d" -> 86400L;
                default -> 1L;
            };
            total += amount * multiplier;
            if (total > Integer.MAX_VALUE) {
                return -1;
            }
        }
        if (end != text.length() || total < 1) {
            return -1;
        }
        return (int) total;
    }

    /** "25", "25%" or "12.5" -> 0..100, or null when invalid. */
    public static Double parsePercent(String input) {
        if (input == null) {
            return null;
        }
        String text = input.replace("%", "").replace(',', '.').trim();
        if (text.isEmpty() || text.length() > 12) {
            return null;
        }
        try {
            double value = Double.parseDouble(text);
            if (Double.isNaN(value) || Double.isInfinite(value) || value < 0 || value > 100) {
                return null;
            }
            return value;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /** A number as the commands expect it (dot as decimal separator, no exponent). */
    public static String number(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /** "diamond_ore" -> "Diamond Ore". */
    public static String pretty(String raw) {
        String[] words = raw.toLowerCase(Locale.ROOT).replace("minecraft:", "").split("[_\\s]+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }
}
