package pl.example.chatfilter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public class ChatFilter implements ClientModInitializer {
    public static final class Entry {
        Text text; // kara dostaje kolejne linie (Powód, Wygasa)
        String raw;
        final String nick, category;
        final LocalDate date = LocalDate.now();
        boolean done; // helpop załatwiony
        final List<String> before = new ArrayList<>();
        final List<String> after = new ArrayList<>();

        final List<Text> links; // dymek spod (LINK), z kolorami serwera

        Entry(Text text, String nick, String raw, String category) {
            this.links = linkTooltip(text);
            this.text = text;
            this.nick = nick;
            this.raw = raw;
            this.category = category;
        }
    }

    public static final List<Entry> MESSAGES = new ArrayList<>();
    private static final List<String> RECENT = new ArrayList<>(); // ostatnie linie czatu
    private static Entry punishEntry; // ostatnia kara, do której dochodzą szczegóły
    private static long punishTime;
    private static final List<Entry> WAITING = new ArrayList<>(); // czekają na dalsze linie

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.CHAT.register(
            (msg, signed, sender, params, time) ->
                collect(msg, sender == null ? null : sender.name()));
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> {
            if (!overlay) collect(msg, null);
        });

        // blokowane strony: wiadomość nie trafia do czatu gry, ale zostaje w oknie filtra
        ClientReceiveMessageEvents.ALLOW_CHAT.register(
            (msg, signed, sender, params, time) -> !hidden(msg));
        ClientReceiveMessageEvents.ALLOW_GAME.register(
            (msg, overlay) -> overlay || !hidden(msg));
        ClientReceiveMessageEvents.CHAT_CANCELED.register(
            (msg, signed, sender, params, time) -> {
                if (hidden(msg)) collect(msg, sender == null ? null : sender.name());
            });
        ClientReceiveMessageEvents.GAME_CANCELED.register((msg, overlay) -> {
            if (!overlay && hidden(msg)) collect(msg, null);
        });

        Store.load();
        NoteTag.register();

        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Otwórz filtr czatu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K,
            KeyBinding.Category.create(Identifier.of("chatfilter", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) client.setScreen(new FilterScreen());
        });
    }

    // HelpOp, konsola, sprawdzanie i nieczytane prywatne zawsze zostają w czacie
    private static boolean hidden(Text msg) {
        if (!Store.hideBlocked) return false;
        String raw = msg.getString().replaceAll("§.", "");
        if (!Store.privateMessages && PRIVATE.matcher(raw).find()) return false;
        if (raw.toLowerCase(Locale.ROOT).contains("helpop") || CHECK.matcher(Clean.sector(raw)).find()
                || Clean.fromConsole(raw) || Clean.punishment(raw)) return false;
        return Links.blocked(withLinks(raw, msg), Store.BLOCKED);
    }

    private static final Map<String, Long> LAST_LINK = new HashMap<>(); // nick|strona
    private static final Map<String, Long> LAST_MUTE = new HashMap<>(); // nick

    // ten sam gracz wysłał link do tej samej strony przed upływem ustawionego czasu
    private static boolean autoMute(String raw, String full, String sender) {
        if (!Store.autoMute) return false;
        var client = MinecraftClient.getInstance();
        var network = client.getNetworkHandler();
        if (network == null || client.player == null) return false;
        // zgłoszenia, kary, konsola i prywatne nigdy nie dają muta
        if (PRIVATE.matcher(raw).find() || raw.toLowerCase(Locale.ROOT).contains("helpop")
                || CHECK.matcher(Clean.sector(raw)).find()
                || Clean.fromConsole(raw) || Clean.punishment(raw)) return false;
        String nick = sender != null ? sender : chatAuthor(raw);
        if (nick != null && Store.isExempt(nick)) return false; // lista wyjątków
        // nigdy ja sam
        if (nick == null || nick.equalsIgnoreCase(client.player.getGameProfile().name())) return false;
        // TAB na serwerach z sektorami nie zawsze ma wszystkich, więc wystarczy format "Nick » treść";
        // bez wpisu w TAB odpadają nagłówki serwera (WIELKIE litery, nazwa serwera)
        boolean online = network.getPlayerList().stream()
            .anyMatch(p -> p.getProfile().name().equalsIgnoreCase(nick));
        if (!online && (!raw.contains("»") || nick.equals(nick.toUpperCase(Locale.ROOT))
                || nick.equalsIgnoreCase("BananSMP"))) return false;

        long now = System.currentTimeMillis();
        boolean tooSoon = false;
        for (String line : Store.LIMITS) {
            String site = Store.word(line);
            if (!limitHit(raw, full, site)) continue;
            Long last = LAST_LINK.put(nick + "|" + site, now);
            int seconds = Store.mediaOn && Store.isMedia(nick) // ranga media ma własny czas
                ? Store.mediaSeconds : Store.seconds(Store.category(line)); // 0 = mute od razu
            if (seconds == 0 || (last != null && now - last < seconds * 1000L)) tooSoon = true;
        }
        // jeden mute na minutę, żeby seria wiadomości nie wysłała kilku komend
        if (!tooSoon || now - LAST_MUTE.getOrDefault(nick, 0L) < 60_000) return false;
        if (!nick.matches("\\.?[A-Za-z0-9_]{1,16}")) return false;
        LAST_MUTE.put(nick, now);
        String command = Store.autoMuteCommand.replace("{nick}", nick);
        client.execute(() -> {
            if (client.getNetworkHandler() == null || client.player == null) return;
            client.getNetworkHandler().sendChatCommand(command);
            Store.addHistory(nick, command);
            client.player.sendMessage(Text.literal("§c[Auto-mute] " + nick), false);
        });
        return true;
    }

    // strona: szukana też w schowanych adresach; słowo: tylko w treści, bez rangi i nicku
    private static boolean limitHit(String raw, String full, String entry) {
        if (Store.isSite(entry)) return Links.blocked(full, List.of(entry));
        String text = Clean.sector(raw).replaceAll("(?i)\\[(?!link\\])[^\\]]*\\]", " ");
        int start = text.indexOf('»');
        if (start < 0) start = text.indexOf('>');
        if (start < 0) start = text.indexOf(':');
        return Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(entry) + "(?![\\p{L}\\p{N}])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(text.substring(start + 1)).find();
    }

    // autor zwykłej wiadomości: słowo przed "»" / ">", a bez strzałki przed ":"
    private static String chatAuthor(String raw) {
        String text = Clean.sector(raw);
        if (text.indexOf('»') >= 0 || text.indexOf('>') >= 0) return authorBeforeArrow(text);
        var m = Pattern.compile("^[^:]*?([A-Za-z0-9_]{3,16})\\s*:")
            .matcher(text.replaceAll("\\[[^\\]]*\\]", " "));
        return m.find() ? m.group(1) : null;
    }

    private static final Pattern LINK_PART =
        Pattern.compile("(?i)link|https?://|[a-z0-9-]+\\.[a-z]{2,}");

    /** Adresy spod kliknięcia lub najechania, tylko z fragmentów, które są linkiem. */
    static List<String> hiddenLinks(Text msg) {
        List<String> out = new ArrayList<>();
        msg.visit((style, part) -> {
            if (!LINK_PART.matcher(part).find()) return Optional.empty();
            String click = null;
            if (style.getClickEvent() instanceof ClickEvent.OpenUrl e) click = e.uri().toString();
            else if (style.getClickEvent() instanceof ClickEvent.RunCommand e) click = e.command();
            else if (style.getClickEvent() instanceof ClickEvent.SuggestCommand e) click = e.command();
            else if (style.getClickEvent() instanceof ClickEvent.CopyToClipboard e) click = e.value();
            if (click != null && !out.contains(click)) out.add(click);
            if (style.getHoverEvent() instanceof HoverEvent.ShowText e) {
                String hover = e.value().getString().replaceAll("§.", "").trim();
                if (!hover.isEmpty() && !out.contains(hover)) out.add(hover);
            }
            return Optional.empty();
        }, Style.EMPTY);
        return out;
    }

    /** To samo co hiddenLinks, ale do wyświetlenia: z zachowanymi kolorami. */
    static List<Text> linkTooltip(Text msg) {
        List<String> seen = new ArrayList<>();
        List<Text> out = new ArrayList<>();
        msg.visit((style, part) -> {
            if (!LINK_PART.matcher(part).find()) return Optional.empty();
            if (style.getClickEvent() instanceof ClickEvent.OpenUrl e && !seen.contains(e.uri().toString())) {
                seen.add(e.uri().toString());
                out.add(Text.literal("§b" + e.uri()));
            }
            if (style.getHoverEvent() instanceof HoverEvent.ShowText e && !seen.contains(e.value().getString())) {
                seen.add(e.value().getString());
                out.add(e.value());
            }
            return Optional.empty();
        }, Style.EMPTY);
        // sama komenda bez dymka i adresu: pokaż chociaż ją
        if (out.isEmpty()) hiddenLinks(msg).forEach(s -> out.add(Text.literal(s)));
        return out;
    }

    // wiadomość razem ze schowanymi adresami, do dopasowania stron
    private static String withLinks(String raw, Text msg) {
        return raw + " " + String.join(" ", hiddenLinks(msg));
    }

    // Dla czatu z pluginów: pierwszy nick gracza online, który pada w wiadomości
    private static String findNick(String raw) {
        var network = MinecraftClient.getInstance().getNetworkHandler();
        if (network == null) return null;
        String best = null;
        int bestPos = Integer.MAX_VALUE;
        for (var player : network.getPlayerList()) {
            String name = player.getProfile().name();
            var m = Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(name)
                + "(?![A-Za-z0-9_])").matcher(raw);
            if (m.find() && m.start() < bestPos) {
                best = name;
                bestPos = m.start();
            }
        }
        return best;
    }

    // słowo stojące tuż przed pierwszym ">" lub "»", po usunięciu rang w [ ]
    private static String authorBeforeArrow(String raw) {
        String text = raw.replaceAll("\\[[^\\]]*\\]", " ");
        int end = -1;
        for (int i = 0; i < text.length() && end < 0; i++) {
            if (text.charAt(i) == '>' || text.charAt(i) == '»') end = i;
        }
        if (end < 0) return null;
        var m = Pattern.compile("([A-Za-z0-9_]{3,16})\\s*$").matcher(text.substring(0, end));
        if (!m.find()) return null;
        // "SPRAWDZANIE » Nick: ..." to nagłówek kanału, autor stoi za strzałką
        if (m.group(1).equalsIgnoreCase("SPRAWDZANIE")) {
            var after = Pattern.compile("^\\s*([A-Za-z0-9_]{3,16})\\s*:").matcher(text.substring(end + 1));
            return after.find() ? after.group(1) : null;
        }
        return m.group(1);
    }

    // Gdy nicku nie ma na liście: ostatnie słowo przed ":", "»" lub ">", z pominięciem rang w [ ]
    private static String guessNick(String raw) {
        String text = raw.replaceAll("§.", "").replaceAll("\\[[^\\]]*\\]", " ");
        var m = Pattern.compile("([A-Za-z0-9_]{3,16})\\s*[:»>]").matcher(text);
        return m.find() ? m.group(1) : null;
    }

    private static Path logFile() {
        return FabricLoader.getInstance().getGameDir().resolve("logs").resolve("chatfilter.log");
    }

    private static void collect(Text msg, String sender) {
        String raw = msg.getString().replaceAll("§.", "");

        // prywatne pomijane w całości: także w kontekście i w logu
        if (!Store.privateMessages && PRIVATE.matcher(raw).find()) return;

        String full = withLinks(raw, msg);
        boolean muted = autoMute(raw, full, sender);

        WAITING.forEach(e -> e.after.add(raw));
        WAITING.removeIf(e -> e.after.size() >= 3);
        List<String> before = new ArrayList<>(RECENT.subList(Math.max(0, RECENT.size() - 3), RECENT.size()));
        RECENT.add(raw);
        if (RECENT.size() > 20) RECENT.remove(0);

        // "└ Powód: ..." i "└ Wygasa: ..." należą do kary powyżej, nie są osobnym wpisem
        if (sender == null && punishEntry != null && System.currentTimeMillis() - punishTime < 2000
                && Clean.detail(raw)) {
            if (!punishEntry.after.isEmpty()) punishEntry.after.remove(punishEntry.after.size() - 1);
            punishEntry.text = punishEntry.text.copy().append("\n").append(msg);
            punishEntry.raw += "\n" + raw;
            save(raw);
            return;
        }
        punishEntry = null; // inna wiadomość kończy blok kary

        // ogłoszenia serwera o zakupach; wiadomości graczy (z "»") nigdy nie są pomijane
        if (Store.hideShop && sender == null && !raw.contains("»") && isShopMessage(raw)) return;

        // własne ogłoszenia serwera z adresem BananSMP.pl; czat graczy (z "»") zostaje
        String lower = raw.toLowerCase(Locale.ROOT);
        if (sender == null && !raw.contains("»") && !lower.contains("helpop")
                && Links.blocked(raw, List.of("banansmp.pl")) && !Clean.punishment(raw)
                && !Clean.fromConsole(raw)) return;

        // tylko helpop i słowa z listy filtra
        String found = null;
        // konsola: tylko wiadomości serwera, nigdy czat podpisany przez gracza
        // nagłówek "SPRAWDZANIE »" na początku linii; tylko wiadomości serwera
        if (sender == null && CHECK.matcher(Clean.sector(raw)).find()) {
            found = "SPRAWDZANIE";
        } else if (sender == null && (Clean.fromConsole(raw) || Clean.punishment(raw))) {
            found = "KONSOLA";
        } else if (raw.toLowerCase(Locale.ROOT).contains("helpop")) {
            found = "HELPOP";
        } else if (Links.blocked(full, Store.BLOCKED)
                || muted) {
            found = "REKLAMA";
        } else if (Store.links && (raw.toLowerCase(Locale.ROOT).contains("(link)") || Links.found(full, Store.KEYWORDS.stream()
                .filter(l -> Store.category(l).equals("DOZWOLONE")).map(Store::word).toList()))) {
            found = "REKLAMA";
        } else {
            for (String line : Store.KEYWORDS) {
                if (!Store.category(line).equals("DOZWOLONE") && Matcher2.matches(raw, Store.word(line))) {
                    found = Store.category(line);
                    break;
                }
            }
        }
        // filtr prywatnych wyłączony: pokazuj każdą prywatną, także bez słów z listy
        if (found == null && Store.privateMessages && !Store.privateFilter
                && PRIVATE.matcher(raw).find()) {
            found = "PW";
        }
        if (found == null) return;

        // autor: nadawca z gry, potem słowo przed ">" lub "»"; nicki z treści się nie liczą
        String nick = sender;
        if (nick == null && !found.equals("KONSOLA")) {
            if (raw.indexOf('>') >= 0 || raw.indexOf('»') >= 0) {
                nick = authorBeforeArrow(raw);
            } else {
                nick = findNick(raw);
                if (nick == null) nick = guessNick(raw);
            }
        }
        String category = found;
        String color = category.equals("WULG") ? "§c" : category.equals("REKLAMA") ? "§6"
            : category.equals("HELPOP") ? "§d"
            : category.equals("PW") ? "§b" : category.equals("SPRAWDZANIE") ? "§9" : category.equals("KONSOLA") ? "§3" : "§e";
        // na HelpOpie nie pokazujemy [sector_...]
        if (category.equals("HELPOP")) {
            msg = withoutSector(msg);
        }
        String text = category.equals("HELPOP") ? Clean.sector(raw) : raw;
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        String head = "§7[" + time + "]" + (nick == null ? "" : " §a[+]")
            + (category.equals("SPRAWDZANIE") ? "" : " " + color + "[" + category + "]") + (nick == null || text.contains(nick) ? "" : " §b<" + nick + ">") + " §r"
            + (category.equals("KONSOLA") ? "\n" : ""); // blok jak na czacie
        Entry entry = new Entry(Text.literal(head).append(msg), nick, text, category);
        entry.before.addAll(before);
        MESSAGES.add(entry);
        WAITING.add(entry);
        if (category.equals("KONSOLA") && Clean.punishment(raw)) {
            punishEntry = entry;
            punishTime = System.currentTimeMillis();
        }
        // konsola ma własny limit, żeby nie wypychała HelpOpów i czatu
        boolean console = category.equals("KONSOLA");
        var same = MESSAGES.stream().filter(e -> e.category.equals("KONSOLA") == console).toList();
        if (same.size() > (console ? 200 : 500)) MESSAGES.remove(same.get(0));

        var player = MinecraftClient.getInstance().player;
        if (player != null && Store.sound && !console) {
            player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 1f, 1f);
            player.sendMessage(Text.literal(color + "[" + L.t("Filtr") + "] " + category
                + (nick == null ? "" : ": " + nick)), true);
        }

        save("[" + LocalDate.now() + " " + time + "] " + (nick == null ? "" : "<" + nick + "> ") + text);
    }

    // usuwa [sector_...] z tekstu, zachowując kolory i kliknięcia reszty
    private static Text withoutSector(Text msg) {
        List<String> parts = new ArrayList<>();
        List<Style> styles = new ArrayList<>();
        msg.visit((style, part) -> {
            styles.add(style);
            parts.add(part);
            return Optional.empty();
        }, Style.EMPTY);
        String full = String.join("", parts);
        boolean[] cut = new boolean[full.length()];
        var m = Clean.SECTOR.matcher(full);
        while (m.find()) {
            for (int i = m.start(); i < m.end(); i++) cut[i] = true;
        }
        MutableText out = Text.empty();
        int pos = 0;
        for (int p = 0; p < parts.size(); p++) {
            StringBuilder kept = new StringBuilder();
            for (int i = 0; i < parts.get(p).length(); i++, pos++) {
                if (!cut[pos]) kept.append(full.charAt(pos));
            }
            if (!kept.isEmpty()) out.append(Text.literal(kept.toString()).setStyle(styles.get(p)));
        }
        return out;
    }

    private static final Pattern CHECK = Pattern.compile(
        "^\\s*(\\[[^\\]]*\\]\\s*)*SPRAWDZANIE\\s*[»>]", Pattern.CASE_INSENSITIVE);

    private static final Pattern PRIVATE = Pattern.compile(
        "\\[[^\\]]*(->|➜|→)[^\\]]*\\]"
        + "|\\b(ja|ty|me|you)\\s*(->|➜|→)|(->|➜|→)\\s*(ja|ty|me|you)\\b"
        + "|whispers to you|you whisper to|szepcze do|szepczesz do",
        Pattern.CASE_INSENSITIVE);

    private static boolean isShopMessage(String raw) {
        String text = raw.toLowerCase(Locale.ROOT);
        return List.of("zakup w /sklep", "link do sklepu", "zakupił", "zakupil").stream()
            .anyMatch(text::contains);
    }

    private static void save(String line) {
        Path file = logFile();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, line + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("[ChatFilter] Nie udało się zapisać logu: " + e.getMessage());
        }
    }

    public static void clearHistory() {
        MESSAGES.clear();
        WAITING.clear();
        try {
            Files.deleteIfExists(logFile());
        } catch (IOException e) {
            System.err.println("[ChatFilter] Nie udało się usunąć logu: " + e.getMessage());
        }
    }
}
