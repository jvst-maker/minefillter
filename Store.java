package pl.example.chatfilter;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Ustawienia i listy zapisywane w folderze config. */
final class Store {
    static final String[] CATEGORIES = {"WULG", "REKLAMA", "INNE", "DOZWOLONE"};

    static final List<String> SAVED = new ArrayList<>();
    static final List<String> KEYWORDS = new ArrayList<>(); // słowo|KATEGORIA
    static final List<String> REASONS = new ArrayList<>();  // SKRÓT|pełne zdanie
    static final List<String> VALUES = new ArrayList<>();
    static final List<String> HISTORY = new ArrayList<>();  // data|nick|komenda
    static final List<String> NOTES = new ArrayList<>();    // nick|notatka
    static final String DEFAULT_MUTE = "mute {nick} {czas} {jednostka} {powod}";
    static final String DEFAULT_BAN = "ban {nick} {czas} {jednostka} {powod}";
    static String muteCommand = DEFAULT_MUTE;
    static String banCommand = DEFAULT_BAN;
    static final List<String> MUTE_COMMANDS = new ArrayList<>();
    static final List<String> BAN_COMMANDS = new ArrayList<>();
    static boolean hideShop = false; // ukrywanie ogłoszeń o zakupach
    static boolean privateMessages = false; // czytanie prywatnych, domyślnie wyłączone
    static boolean privateFilter = true; // czy prywatne muszą mieć słowo z listy
    static final List<String> BAN_REASONS = new ArrayList<>(); // SKRÓT|pełne zdanie
    static boolean sound = true;
    static boolean links = false; // łapanie linków, domyślnie wyłączone

    static final List<String> BLOCKED = new ArrayList<>(); // blokowane strony
    static boolean hideBlocked = true; // czy ukrywać je w czacie gry

    static boolean addBlocked(String input) {
        boolean added = false;
        for (String part : input.split("[,; |\\n]+")) {
            String site = Links.domain(part);
            if (!site.contains(".")) continue;
            if (!BLOCKED.contains(site)) BLOCKED.add(site);
            added = true;
        }
        if (added) write("blocked", BLOCKED);
        return added;
    }

    static void removeBlocked(String site) {
        BLOCKED.remove(site);
        write("blocked", BLOCKED);
    }

    static void toggleHideBlocked() {
        hideBlocked = !hideBlocked;
        saveOptions();
    }

    static final List<String> LIMITS = new ArrayList<>(); // strona|sekundy
    static final String DEFAULT_AUTO_MUTE = "mute {nick} 10 m reklamowanie na chacie";
    static String autoMuteCommand = DEFAULT_AUTO_MUTE;
    static boolean autoMute = false; // domyślnie wyłączone

    /** "30", "30s", "2m", "2 min", "1h" -> sekundy; 0 gdy nie da się odczytać. */
    static int seconds(String input) {
        var m = java.util.regex.Pattern.compile("([0-9]{1,4}) *(s|sek|m|min|h)?")
            .matcher(input.trim().toLowerCase(Locale.ROOT));
        if (!m.matches()) return 0;
        String unit = m.group(2) == null ? "s" : m.group(2);
        int factor = unit.equals("h") ? 3600 : unit.startsWith("m") ? 60 : 1;
        return Integer.parseInt(m.group(1)) * factor;
    }

    /** Wpis z kropką i bez spacji to strona, reszta to słowo lub zwrot. */
    static boolean isSite(String entry) {
        return entry.contains(".") && !entry.contains(" ");
    }

    static boolean addLimit(String input, String time) {
        String typed = input.trim().toLowerCase(Locale.ROOT);
        String site = isSite(typed) ? Links.domain(typed) : typed;
        int s = seconds(time);
        if (site.isEmpty() || site.contains("|") || (s <= 0 && !time.isBlank() && !time.trim().equals("0"))) return false;
        LIMITS.removeIf(line -> word(line).equals(site));
        LIMITS.add(site + "|" + s);
        write("limits", LIMITS);
        return true;
    }

    static void removeLimit(String line) {
        LIMITS.remove(line);
        write("limits", LIMITS);
    }

    static boolean setAutoMuteCommand(String input) {
        String c = input.trim().replaceFirst("^/+", "");
        if (!c.contains("{nick}")) return false;
        autoMuteCommand = c;
        write("automutecommand", List.of(c));
        return true;
    }

    static void toggleAutoMute() {
        autoMute = !autoMute;
        saveOptions();
    }

    static final List<String> EXEMPT = new ArrayList<>(); // nicki bez auto-muta

    static boolean isExempt(String nick) {
        return EXEMPT.stream().anyMatch(n -> n.equalsIgnoreCase(nick));
    }

    static boolean addExempt(String input) {
        String nick = input.trim();
        if (!nick.matches("\\.?[A-Za-z0-9_]{1,16}")) return false;
        if (!isExempt(nick)) {
            EXEMPT.add(nick);
            write("exempt", EXEMPT);
        }
        return true;
    }

    static void removeExempt(String nick) {
        EXEMPT.remove(nick);
        write("exempt", EXEMPT);
    }

    static final List<String> MEDIA = new ArrayList<>(); // nicki z rangą media
    static boolean mediaOn = true;
    static int mediaSeconds = 30;

    static boolean isMedia(String nick) {
        return MEDIA.stream().anyMatch(n -> n.equalsIgnoreCase(nick));
    }

    static boolean addMedia(String input) {
        String nick = input.trim();
        if (!nick.matches("\\.?[A-Za-z0-9_]{1,16}")) return false;
        if (!isMedia(nick)) {
            MEDIA.add(nick);
            write("media", MEDIA);
        }
        return true;
    }

    static void removeMedia(String nick) {
        MEDIA.remove(nick);
        write("media", MEDIA);
    }

    static boolean setMediaTime(String input) {
        int s = seconds(input);
        if (s <= 0) return false;
        mediaSeconds = s;
        write("mediatime", List.of(String.valueOf(s)));
        return true;
    }

    static void toggleMedia() {
        mediaOn = !mediaOn;
        saveOptions();
    }

    static final List<String> NOTE_COLORS = new ArrayList<>(); // nick|kod koloru

    static String noteColor(String nick) {
        for (String line : NOTE_COLORS) {
            String[] p = line.split("\\|", 2);
            if (p.length == 2 && p[0].equalsIgnoreCase(nick)) return p[1];
        }
        return "e"; // domyślnie żółty
    }

    static void setNoteColor(String nick, String code) {
        NOTE_COLORS.removeIf(line -> word(line).equalsIgnoreCase(nick));
        NOTE_COLORS.add(nick + "|" + code);
        write("notecolors", NOTE_COLORS);
    }

    static void load() {
        read("notecolors", NOTE_COLORS, List.of());
        read("media", MEDIA, List.of());
        List<String> time = new ArrayList<>();
        read("mediatime", time, List.of("30"));
        if (!time.isEmpty() && seconds(time.get(0)) > 0) mediaSeconds = seconds(time.get(0));
        read("exempt", EXEMPT, List.of());
        read("limits", LIMITS, List.of());
        List<String> auto = new ArrayList<>();
        read("automutecommand", auto, List.of(DEFAULT_AUTO_MUTE));
        if (!auto.isEmpty()) autoMuteCommand = auto.get(0);
        read("blocked", BLOCKED, List.of());
        read("players", SAVED, List.of());
        read("keywords", KEYWORDS, List.of("shop|REKLAMA", "sklep|REKLAMA", "cwel|WULG"));
        read("reasons", REASONS, List.of(
            "VC|nieodpowiednie zachowanie na chacie głosowym",
            "CHAT|nieodpowiednie zachowanie na chacie",
            "REKLAMA|reklamowanie na chacie"));
        read("values", VALUES, List.of("1", "2", "3", "6", "10", "12", "20", "24", "30"));
        read("punishments", HISTORY, List.of());
        read("notes", NOTES, List.of());
        List<String> commands = new ArrayList<>();
        read("commands", commands, List.of(DEFAULT_MUTE, DEFAULT_BAN));
        if (commands.size() == 2) {
            muteCommand = commands.get(0);
            banCommand = commands.get(1);
        }
        // stary ban bez {powod} dostaje czas i powód z paska
        if (!banCommand.contains("{powod}")) {
            banCommand = banCommand.split(" ")[0] + " {nick} {czas} {jednostka} {powod}";
        }
        read("mutecommands", MUTE_COMMANDS, List.of(muteCommand));
        if (!MUTE_COMMANDS.contains(muteCommand)) MUTE_COMMANDS.add(muteCommand);
        read("bancommands", BAN_COMMANDS, List.of(banCommand));
        if (!BAN_COMMANDS.contains(banCommand)) BAN_COMMANDS.add(banCommand);
        read("banreasons", BAN_REASONS, List.of(
            "CHEATY|cheaty", "REKLAMA|reklamowanie innego serwera"));
        List<String> options = new ArrayList<>();
        read("options", options, List.of("sound=true"));
        sound = !options.contains("sound=false");
        autoMute = options.contains("autoMute=true");
        mediaOn = !options.contains("media=false");
        hideBlocked = !options.contains("hideBlocked=false");
        links = options.contains("links=true");
        hideShop = options.contains("hideShop=true");
        privateMessages = options.contains("private=true");
        privateFilter = !options.contains("privateFilter=false");
        for (int i = 0; i < L.CODES.length; i++) {
            if (options.contains("language=" + L.CODES[i])) L.language = i;
        }
    }

    private static Path file(String name) {
        return FabricLoader.getInstance().getConfigDir().resolve("chatfilter-" + name + ".txt");
    }

    private static void read(String name, List<String> into, List<String> defaults) {
        into.clear();
        try {
            into.addAll(Files.exists(file(name)) ? Files.readAllLines(file(name)) : defaults);
            into.removeIf(String::isBlank);
        } catch (IOException e) {
            System.err.println("[ChatFilter] Błąd odczytu " + name + ": " + e.getMessage());
        }
    }

    private static void write(String name, List<String> lines) {
        try {
            Files.write(file(name), lines);
        } catch (IOException e) {
            System.err.println("[ChatFilter] Błąd zapisu " + name + ": " + e.getMessage());
        }
    }

    static void savePlayer(String nick) {
        if (nick == null || SAVED.contains(nick)) return;
        SAVED.add(nick);
        write("players", SAVED);
    }

    static void removePlayer(String nick) {
        SAVED.remove(nick);
        write("players", SAVED);
    }

    static String word(String line) { return line.split("\\|", 2)[0]; }

    static String category(String line) {
        String[] p = line.split("\\|", 2);
        return p.length > 1 ? p[1] : "INNE";
    }

    static void addKeywords(String input, String category) {
        for (String part : input.split("[,;|\\n]")) {
            String w = part.trim().toLowerCase(Locale.ROOT);
            if (w.isEmpty() || Arrays.asList(CATEGORIES).contains(w.toUpperCase(Locale.ROOT))) continue;
            KEYWORDS.removeIf(line -> word(line).equals(w));
            KEYWORDS.add(w + "|" + category);
        }
        write("keywords", KEYWORDS);
    }

    static void removeKeyword(String line) {
        KEYWORDS.remove(line);
        write("keywords", KEYWORDS);
    }

    static void addReason(String shortName, String text) {
        String s = shortName.trim().replace("|", "").toUpperCase(Locale.ROOT);
        String t = text.trim().replace("|", "");
        if (s.isEmpty() || t.isEmpty()) return;
        REASONS.removeIf(line -> word(line).equals(s));
        REASONS.add(s + "|" + t);
        write("reasons", REASONS);
    }

    static void removeReason(String line) {
        if (REASONS.size() > 1) REASONS.remove(line);
        write("reasons", REASONS);
    }

    static void setValues(String input) {
        List<String> values = new ArrayList<>();
        for (String part : input.split("[,; ]+")) {
            if (part.matches("[1-9][0-9]{0,2}") && values.size() < 10) values.add(part);
        }
        if (values.isEmpty()) return;
        VALUES.clear();
        VALUES.addAll(values);
        write("values", VALUES);
    }

    static void toggleSound() {
        sound = !sound;
        saveOptions();
    }

    static void toggleHideShop() {
        hideShop = !hideShop;
        saveOptions();
    }

    static void togglePrivate() {
        privateMessages = !privateMessages;
        saveOptions();
    }

    static void togglePrivateFilter() {
        privateFilter = !privateFilter;
        saveOptions();
    }

    static void toggleLinks() {
        links = !links;
        saveOptions();
    }

    /** Sama nazwa ("tempmute") dostaje komplet pól; można też wpisać własny układ. */
    static boolean addCommand(boolean ban, String input) {
        String c = input.trim().replaceFirst("^/+", "").trim();
        if (c.isEmpty()) return false;
        if (!c.contains(" ")) {
            c += " {nick} {czas} {jednostka} {powod}";
        } else {
            // "nick czas jednostka powod" bez klamer też działa
            c = c.replaceAll("(?<![{\\p{L}])nick(?![}\\p{L}])", "{nick}")
                .replaceAll("(?<![{\\p{L}])(czas|wartosc|wartość)(?![}\\p{L}])", "{czas}")
                .replaceAll("(?<![{\\p{L}])jednostka(?![}\\p{L}])", "{jednostka}")
                .replaceAll("(?<![{\\p{L}])(powod|powód)(?![}\\p{L}])", "{powod}");
        }
        if (!c.contains("{nick}")) return false;
        List<String> list = ban ? BAN_COMMANDS : MUTE_COMMANDS;
        if (!list.contains(c)) list.add(c);
        write(ban ? "bancommands" : "mutecommands", list);
        selectCommand(ban, c);
        return true;
    }

    static void selectCommand(boolean ban, String command) {
        if (ban) banCommand = command;
        else muteCommand = command;
        write("commands", List.of(muteCommand, banCommand));
    }

    static void removeCommand(boolean ban, String command) {
        // aktywnej nie można usunąć
        if (command.equals(ban ? banCommand : muteCommand)) return;
        List<String> list = ban ? BAN_COMMANDS : MUTE_COMMANDS;
        list.remove(command);
        write(ban ? "bancommands" : "mutecommands", list);
    }

    static boolean addBanReason(String shortName, String sentence) {
        String s = shortName.trim().replace("|", "").toUpperCase(Locale.ROOT);
        String t = sentence.trim().replace("|", "");
        if (s.isEmpty() || t.isEmpty()) return false;
        BAN_REASONS.removeIf(line -> word(line).equals(s));
        BAN_REASONS.add(s + "|" + t);
        write("banreasons", BAN_REASONS);
        return true;
    }

    static void removeBanReason(String line) {
        if (BAN_REASONS.size() > 1) BAN_REASONS.remove(line); // zawsze zostaje jeden
        write("banreasons", BAN_REASONS);
    }

    static void nextLanguage() {
        L.language = (L.language + 1) % L.CODES.length;
        saveOptions();
    }

    private static void saveOptions() {
        write("options", List.of("sound=" + sound, "links=" + links, "hideShop=" + hideShop, "private=" + privateMessages, "privateFilter=" + privateFilter, "language=" + L.CODES[L.language], "hideBlocked=" + hideBlocked, "autoMute=" + autoMute, "media=" + mediaOn));
    }

    static void addHistory(String nick, String command) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        HISTORY.add(date + "|" + nick + "|/" + command);
        write("punishments", HISTORY);
    }

    static void removeHistory(int index) {
        if (index < 0 || index >= HISTORY.size()) return;
        HISTORY.remove(index);
        write("punishments", HISTORY);
    }

    static String note(String nick) {
        return NOTES.stream().filter(l -> word(l).equalsIgnoreCase(nick))
            .map(l -> l.split("\\|", 2)).filter(p -> p.length == 2)
            .map(p -> p[1]).findFirst().orElse("");
    }

    static void setNote(String nick, String note) {
        NOTES.removeIf(l -> word(l).equalsIgnoreCase(nick));
        if (!note.isBlank()) NOTES.add(nick + "|" + note.trim());
        write("notes", NOTES);
    }

    /** Zapisuje historię kar do pliku w folderze gry i zwraca jego nazwę. */
    static String exportHistory() throws IOException {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        Path dir = FabricLoader.getInstance().getGameDir().resolve("chatfilter-export");
        Files.createDirectories(dir);
        String name = "historia-" + stamp + ".txt";
        Files.write(dir.resolve(name), HISTORY.stream().map(l -> l.replace("|", "  ")).toList());
        return name;
    }

    static long punishments(String nick) {
        return HISTORY.stream().map(l -> l.split("\\|", 3))
            .filter(p -> p.length == 3 && p[1].equalsIgnoreCase(nick)).count();
    }
}
