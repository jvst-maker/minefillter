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
        if (ban) return Store.banCommand.replace("{nick}", nick);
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
        if (!ban) { // czas, powód i -h dotyczą tylko muta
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
        String[] options = open == 0 ? Store.VALUES.toArray(String[]::new) : open == 1 ? UNITS
            : Store.REASONS.stream().map(Store::word).toArray(String[]::new);
        Consumer<String> pick = open == 0 ? v -> value = v
            : open == 1 ? v -> unit = v : v -> reason = v;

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
