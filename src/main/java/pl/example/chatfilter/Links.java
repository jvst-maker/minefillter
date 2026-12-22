package pl.example.chatfilter;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Wykrywa linki, domeny i adresy IP spoza listy dozwolonych. */
final class Links {
    private static final Pattern LINK = Pattern.compile(
        "(https?://\\S+|discord(app)?\\.com/invite/\\S+|discord\\.gg/\\S+"
        + "|\\b(\\d{1,3}\\.){3}\\d{1,3}(:\\d+)?\\b"
        + "|\\b[a-z0-9-]+(\\.[a-z0-9-]+)*\\.(pl|com|net|org|gg|eu|io|xyz|me)\\b(/\\S*)?)");

    static boolean found(String message, List<String> allowed) {
        var m = LINK.matcher(message.toLowerCase(Locale.ROOT));
        while (m.find()) {
            String link = m.group();
            if (allowed.stream().noneMatch(a -> isAllowed(link, a))) return true;
        }
        return false;
    }

    // dozwolony wpis musi zgadzać się z całą domeną lub jej końcówką, nie z dowolnym fragmentem
    private static boolean isAllowed(String link, String allowed) {
        String a = strip(allowed);
        String l = strip(link);
        if (a.contains("/")) return l.equals(a);
        String host = l.split("[/:]", 2)[0];
        return host.equals(a) || host.endsWith("." + a);
    }

    private static String strip(String s) {
        return s.replaceFirst("^https?://", "").replaceFirst("/+$", "");
    }
}
