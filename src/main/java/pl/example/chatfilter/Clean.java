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

    private static final String WHO = "(?<![\\p{L}0-9_])";
    private static final String END = "(?![\\p{L}0-9_])";
    // nadanie albo zdjęcie bana, muta, kicka
    private static final Pattern PUNISH = Pattern.compile(WHO + "(?:"
        + "(?:z|od|za)?banowa(?:ł|ła|ny|na|no)"
        + "|(?:z|od)mutowa(?:ł|ła|ny|na|no)"
        + "|(?:wy|od)ciszy(?:ł|ła|łeś|łaś)|(?:wy|od)ciszon(?:y|a|o)"
        + "|wyrzuci(?:ł|ła|łeś|łaś)\\s+(?:\\S+\\s+){0,2}z\\s+serwera|wyrzucon(?:y|a|o)"
        + "|(?:wy|z)kickowa(?:ł|ła|ny|na|no)"
        + "|(?:nadał|nadała|nadałeś|nadałaś|nadano|dostał|dostała|otrzymał|otrzymała)\\s+(?:\\S+\\s+){0,3}(?:ban|bana|mute|muta|kick|kicka|warn|warna)"
        + "|(?:temp|un|ip)?-?(?:banned|muted)|kicked"
        + ")" + END, FLAGS);
    // nagłówki serwera, po których może stać "»" (to nie jest nick gracza)
    private static final Pattern SYSTEM = Pattern.compile(
        "\\s*(?:ban|mute|kick|kara|kary|system|konsola|console)\\s*", FLAGS);

    private static final Pattern DETAIL = Pattern.compile(
        "\\s*(?:[└├╚╠]|(?:L\\s+)?(?:Powód|Wygasa|Czas trwania)\\s*:).*", FLAGS | Pattern.DOTALL);

    /** Linia ze szczegółami kary. */
    static boolean detail(String raw) {
        return DETAIL.matcher(raw).matches();
    }

    static boolean punishment(String raw) {
        String text = sector(raw).replaceAll("\\[[^\\]]*\\]", " ");
        int arrow = text.indexOf('»');
        if (arrow < 0) arrow = text.indexOf('>');
        if (arrow >= 0) {
            if (!SYSTEM.matcher(text.substring(0, arrow)).matches()) return false;
            text = text.substring(arrow + 1);
        }
        // słowo musi stać przed ":", inaczej to zwykła wypowiedź "Nick: ..."
        int colon = text.indexOf(':');
        return PUNISH.matcher(colon < 0 ? text : text.substring(0, colon)).find();
    }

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
