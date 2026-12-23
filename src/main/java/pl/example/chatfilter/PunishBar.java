package pl.example.chatfilter;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.List;
import java.util.function.Consumer;

/** Poziomy pasek: /mute nick [wartość] [jednostka] [powód] [-h] [WYŚLIJ] */
final class PunishBar {
    static final int HEIGHT = 40;
    private static final String[] UNITS = {"m", "h", "d"};

    private String value = "10";
    private String unit = "m";
    private String reason = "CHAT";
    private boolean silent = true;
    private boolean ban = false; // /mute albo /ban
    private static final String[] BAN_VALUES = {"1", "3", "7", "14", "21", "30", "90", "PERM"};
    private String banValue = "14";
    private String banUnit = "d";
    private String banReason = "CHEATY"; // skrót z tabelki w ustawieniach

    void startWithBan() { ban = true; }

    private int open = -1; // która lista jest rozwinięta
    private int boxX, boxY, boxW;

    /** Czas rośnie z liczbą kar, powód wynika z kategorii. */
    PunishBar(String nick, String category) {
        long count = nick == null ? 0 : Store.punishments(nick);
        if (count == 1) value = "30";
        if (count == 2) { value = "1"; unit = "h"; }
        if (count >= 3) { value = "6"; unit = "h"; }
        if ("REKLAMA".equals(category)) reason = "REKLAMA";
    }

    boolean isOpen() { return open >= 0; }
    void closeList() { open = -1; }

    private String command(String nick) {
        if (ban) {
            String template = Store.banCommand;
            String reasonLine = Store.BAN_REASONS.stream()
                .filter(r -> Store.word(r).equals(banReason))
                .findFirst().orElse(Store.BAN_REASONS.get(0));
            if (banValue.equals("PERM")) { // na zawsze: bez wartości i jednostki
                template = template.replace("{czas}", "").replace("{jednostka}", "")
                    .replaceAll(" {2,}", " ");
            }
            return template.replace("{czas}", banValue).replace("{jednostka}", banUnit)
                .replace("{powod}", Store.category(reasonLine)).replace("{nick}", nick).trim();
        }
        String line = Store.REASONS.stream().filter(r -> Store.word(r).equals(reason))
            .findFirst().orElse(Store.REASONS.get(0));
        String text = Store.category(line); // część po "|" to pełne zdanie
        return Store.muteCommand.replace("{czas}", value).replace("{jednostka}", unit)
            .replace("{powod}", text).replace("{nick}", nick) + (silent ? " -h" : "");
    }

    void draw(DrawContext c, TextRenderer font, Screen parent, String nick,
              int x, int y, int width, List<Hit> hits) {
        // przełącznik /mute <-> /ban, za nim nick
        button(c, font, ban ? "§c/ban" : "§e/mute", x, y, 34, () -> {
            ban = !ban;
            open = -1;
        }, hits);
        c.drawTextWithShadow(font, nick, x + 37, y + 4, 0xFFFFFFFF);
        int bx = x + 37 + font.getWidth(nick) + 4;
        if (ban) {
            boolean perm = banValue.equals("PERM");
            bx = box(c, font, banValue + " ▼", bx, y, perm ? 42 : 30, 3, hits);
            if (!perm) bx = box(c, font, banUnit + " ▼", bx, y, 24, 4, hits);
            String shown = Store.BAN_REASONS.stream().anyMatch(r -> Store.word(r).equals(banReason))
                ? banReason : Store.word(Store.BAN_REASONS.get(0));
            bx = box(c, font, (shown.length() > 6 ? shown.substring(0, 6) : shown) + " ▼", bx, y, 50, 5, hits);
        } else {
            bx = box(c, font, value + " ▼", bx, y, 30, 0, hits);
            bx = box(c, font, unit + " ▼", bx, y, 24, 1, hits);
            bx = box(c, font, (reason.length() > 6 ? reason.substring(0, 6) : reason) + " ▼", bx, y, 46, 2, hits);
            button(c, font, silent ? "§a✔ -h" : "§7✘ -h", bx, y, 28, () -> silent = !silent, hits);
            bx += 30;
        }
        button(c, font, "§a" + L.t("WYŚLIJ"), bx, y, 44,
            () -> Moderation.confirm(parent, nick, command(nick)), hits);

        List<OrderedText> preview = font.wrapLines(Text.literal("/" + command(nick)), width);
        for (int i = 0; i < Math.min(2, preview.size()); i++) {
            c.drawTextWithShadow(font, preview.get(i), x, y + 19 + i * 10, 0xFFAAAAAA);
        }
    }

    private int box(DrawContext c, TextRenderer font, String label, int x, int y, int w,
                    int id, List<Hit> hits) {
        button(c, font, label, x, y, w, () -> open = open == id ? -1 : id, hits);
        if (open == id) {
            boxX = x;
            boxY = y;
            boxW = w;
        }
        return x + w + 2;
    }

    private static void button(DrawContext c, TextRenderer font, String label, int x, int y, int w,
                               Runnable action, List<Hit> hits) {
        c.fill(x, y, x + w, y + 16, 0xFF000000);
        c.fill(x + 1, y + 1, x + w - 1, y + 15, 0xFF6F6F6F);
        c.fill(x + 1, y + 1, x + w - 1, y + 2, 0xFFAAAAAA);
        c.drawCenteredTextWithShadow(font, label, x + w / 2, y + 4, 0xFFFFFFFF);
        hits.add(new Hit(x, y, w, 16, action));
    }

    /** Rysowana na końcu, żeby była nad resztą okna. */
    void drawList(DrawContext c, TextRenderer font, int screenHeight, List<Hit> hits) {
        if (open < 0) return;
        String[] options = switch (open) {
            case 0 -> Store.VALUES.toArray(String[]::new);
            case 1, 4 -> UNITS;
            case 3 -> BAN_VALUES;
            case 5 -> Store.BAN_REASONS.stream().map(Store::word).toArray(String[]::new);
            default -> Store.REASONS.stream().map(Store::word).toArray(String[]::new);
        };
        int which = open;
        Consumer<String> pick = v -> {
            switch (which) {
                case 0 -> value = v;
                case 1 -> unit = v;
                case 3 -> banValue = v;
                case 4 -> banUnit = v;
                case 5 -> banReason = v;
                default -> reason = v;
            }
        };

        int h = options.length * 14;
        int y = boxY + 16 + h <= screenHeight ? boxY + 16 : Math.max(0, boxY - h);
        for (String option : options) {
            button(c, font, option, boxX, y, boxW, () -> {
                pick.accept(option);
                open = -1;
            }, hits);
            y += 14;
        }
    }
}
