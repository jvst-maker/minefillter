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
    private static final String[] VALUES = {"1", "2", "3", "6", "10", "12", "20", "24", "30"};
    private static final String[] UNITS = {"m", "h", "d"};
    private static final String[] REASONS = {"VC", "CHAT"};

    private String value = "1";
    private String unit = "m";
    private String reason = "CHAT";
    private boolean silent = true;

    private int open = -1; // która lista jest rozwinięta
    private int boxX, boxY, boxW;

    boolean isOpen() { return open >= 0; }
    void closeList() { open = -1; }

    private String command(String nick) {
        String text = reason.equals("VC")
            ? "nieodpowiednie zachowanie na chacie głosowym"
            : "nieodpowiednie zachowanie na chacie";
        return "mute " + nick + " " + value + " " + unit + " " + text + (silent ? " -h" : "");
    }

    void draw(DrawContext c, TextRenderer font, Screen parent, String nick,
              int x, int y, int width, List<Hit> hits) {
        String start = "/mute " + nick;
        c.drawTextWithShadow(font, start, x, y + 4, 0xFFFFFFFF);
        int bx = x + font.getWidth(start) + 4;
        bx = box(c, font, value + " ▼", bx, y, 30, 0, hits);
        bx = box(c, font, unit + " ▼", bx, y, 24, 1, hits);
        bx = box(c, font, reason + " ▼", bx, y, 42, 2, hits);
        button(c, font, silent ? "§a✔ -h" : "§7✘ -h", bx, y, 28, () -> silent = !silent, hits);
        bx += 30;
        button(c, font, "§aWYŚLIJ", bx, y, 44,
            () -> Moderation.confirm(parent, nick, command(nick)), hits);

        button(c, font, "§cBAN", x + width - 30, y + 18, 30, () -> Moderation.ban(parent, nick), hits);
        List<OrderedText> preview = font.wrapLines(Text.literal("/" + command(nick)), width - 36);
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
        String[] options = open == 0 ? VALUES : open == 1 ? UNITS : REASONS;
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
