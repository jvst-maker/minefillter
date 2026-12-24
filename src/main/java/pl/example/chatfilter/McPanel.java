package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Panel i wgłębione pole w stylu ekwipunku z gry. */
final class McPanel {
    static void panel(GuiGraphicsExtractor c, int x, int y, int w, int h) {
        c.fill(x + 2, y, x + w - 2, y + h, 0xFF000000);
        c.fill(x, y + 2, x + w, y + h - 2, 0xFF000000);
        c.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000);
        c.fill(x + 2, y + 1, x + w - 2, y + h - 1, 0xFFC6C6C6);
        c.fill(x + 1, y + 2, x + w - 1, y + h - 2, 0xFFC6C6C6);
        c.fill(x + 2, y + 1, x + w - 3, y + 3, 0xFFFFFFFF);
        c.fill(x + 1, y + 2, x + 3, y + h - 3, 0xFFFFFFFF);
        c.fill(x + 3, y + h - 3, x + w - 2, y + h - 1, 0xFF555555);
        c.fill(x + w - 3, y + 3, x + w - 1, y + h - 2, 0xFF555555);
    }

    static void slot(GuiGraphicsExtractor c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, 0xFFFFFFFF);
        c.fill(x, y, x + w - 1, y + h - 1, 0xFF373737);
        c.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF1E1E1E);
    }
}
