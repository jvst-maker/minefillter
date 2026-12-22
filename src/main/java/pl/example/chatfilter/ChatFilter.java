package pl.example.chatfilter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class ChatFilter implements ClientModInitializer {
    public static final List<String> KEYWORDS = new ArrayList<>();
    public record Entry(Text text, String nick) {}
    public static final List<Entry> MESSAGES = new ArrayList<>();
    public static final List<String> SAVED = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        ClientReceiveMessageEvents.CHAT.register(
            (msg, signed, sender, params, time) ->
                collect(msg, sender == null ? null : sender.name()));
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> {
            if (!overlay) collect(msg, null);
        });

        loadPlayers();
        loadKeywords();

        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Otwórz filtr czatu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K,
            KeyBinding.Category.create(Identifier.of("chatfilter", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) client.setScreen(new FilterScreen());
        });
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

    private static Path playersFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("chatfilter-players.txt");
    }

    private static void loadPlayers() {
        try {
            if (Files.exists(playersFile())) SAVED.addAll(Files.readAllLines(playersFile()));
        } catch (IOException e) {
            System.err.println("[ChatFilter] Nie udało się wczytać graczy: " + e.getMessage());
        }
    }

    private static void storePlayers() {
        try {
            Files.write(playersFile(), SAVED);
        } catch (IOException e) {
            System.err.println("[ChatFilter] Nie udało się zapisać graczy: " + e.getMessage());
        }
    }

    public static void savePlayer(String nick) {
        if (nick == null || SAVED.contains(nick)) return;
        SAVED.add(nick);
        storePlayers();
    }

    public static void removePlayer(String nick) {
        SAVED.remove(nick);
        storePlayers();
    }

    private static Path keywordsFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("chatfilter-keywords.txt");
    }

    private static void loadKeywords() {
        try {
            if (Files.exists(keywordsFile())) KEYWORDS.addAll(Files.readAllLines(keywordsFile()));
            else KEYWORDS.addAll(List.of("shop", "sklep", "cwel"));
            KEYWORDS.removeIf(String::isBlank);
        } catch (IOException e) {
            System.err.println("[ChatFilter] Nie udało się wczytać słów: " + e.getMessage());
        }
    }

    private static void storeKeywords() {
        try {
            Files.write(keywordsFile(), KEYWORDS);
        } catch (IOException e) {
            System.err.println("[ChatFilter] Nie udało się zapisać słów: " + e.getMessage());
        }
    }

    // można wkleić kilka słów naraz, oddzielonych przecinkami
    public static void addKeywords(String input) {
        for (String part : input.split("[,;\\n]")) {
            String word = part.trim().toLowerCase(Locale.ROOT);
            if (!word.isEmpty() && !KEYWORDS.contains(word)) KEYWORDS.add(word);
        }
        storeKeywords();
    }

    public static void removeKeyword(String word) {
        KEYWORDS.remove(word);
        storeKeywords();
    }

    private static Path logFile() {
        return FabricLoader.getInstance().getGameDir().resolve("logs").resolve("chatfilter.log");
    }

    private static void collect(Text msg, String sender) {
        String raw = msg.getString();
        String text = raw.toLowerCase(Locale.ROOT);
        if (KEYWORDS.stream().noneMatch(text::contains)) return;

        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String nick = sender != null ? sender : findNick(raw);
        String label = nick == null ? "" : " §b<" + nick + ">";
        MESSAGES.add(new Entry(
            Text.literal("§7[" + time + "] §a[+]" + label + " §r").append(msg), nick));
        if (MESSAGES.size() > 500) MESSAGES.remove(0);

        save("[" + LocalDate.now() + " " + time + "] " + (nick == null ? "" : "<" + nick + "> ") + raw.replaceAll("§.", ""));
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
        try {
            Files.deleteIfExists(logFile());
        } catch (IOException e) {
            System.err.println("[ChatFilter] Nie udało się usunąć logu: " + e.getMessage());
        }
    }
}
