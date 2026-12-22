package pl.example.chatfilter;

import java.util.regex.Pattern;

/** Ukrywanie znaczników sektora i rozpoznawanie wiadomości od konsoli. */
final class Clean {
    // [sector_...] razem z kodami kolorów i spacją za nim
    static final Pattern SECTOR = Pattern.compile(
        "\\[(?:§.|\\s)*sector_[^\\]]*\\](?:§.)*[ ]*", Pattern.CASE_INSENSITIVE);

    private static final String NAME = "(?<![\\p{L}0-9_])(?:console|konsol[aiąę])(?![\\p{L}0-9_])";
    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    // na początku wiadomości (po ewentualnych rangach) albo w nawiasie [ ]
    private static final Pattern TAG = Pattern.compile(
        "^\\s*(?:\\[[^\\]]*\\]\\s*)*" + NAME + "|\\[[^\\]]*" + NAME + "[^\\]]*\\]", FLAGS);
    private static final Pattern NAMED = Pattern.compile(NAME, FLAGS);
    private static final Pattern BY = Pattern.compile("(?:przez|by)\\s+" + NAME, FLAGS);

    static String sector(String raw) {
        return SECTOR.matcher(raw).replaceAll("");
    }

    static boolean fromConsole(String raw) {
        String text = sector(raw);
        if (TAG.matcher(text).find()) return true;
        // autor to wszystko przed pierwszym "»", ">" lub ":"; treść gracza się nie liczy
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '»' || c == '>' || c == ':') {
                if (NAMED.matcher(text.substring(0, i)).find()) return true;
                break;
            }
        }
        // np. "zbanowany przez CONSOLE"
        return text.indexOf('»') < 0 && text.indexOf('>') < 0 && BY.matcher(text).find();
    }
}
