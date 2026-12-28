package pl.example.chatfilter;

import java.util.Locale;

/** Dopasowanie słów odporne na proste obejścia: "s k l e p", "skl3p", "skleeep". */
final class Matcher2 {
    static boolean matches(String message, String keyword) {
        String key = normalize(keyword).replace(" ", "");
        if (key.isEmpty()) return false;
        if (message.toLowerCase(Locale.ROOT).contains(keyword.toLowerCase(Locale.ROOT))) return true;

        StringBuilder spelled = new StringBuilder(); // litery pisane osobno
        for (String token : normalize(message).split(" +")) {
            if (token.length() == 1) {
                spelled.append(token);
                if (squeeze(spelled.toString()).contains(key)) return true;
            } else {
                spelled.setLength(0);
                if (squeeze(token).contains(key)) return true;
            }
        }
        return false;
    }

    // 3 i więcej takich samych znaków z rzędu zamienia na jeden
    private static String squeeze(String s) {
        return s.replaceAll("(.)\\1{2,}", "$1");
    }

    private static String normalize(String s) {
        StringBuilder out = new StringBuilder();
        for (char c : s.toLowerCase(Locale.ROOT).toCharArray()) {
            int i = "ąćęłńóśźż013457@$".indexOf(c);
            if (i >= 0) c = "acelnoszzoieastas".charAt(i);
            out.append(Character.isLetterOrDigit(c) ? c : ' ');
        }
        return out.toString().trim();
    }
}
