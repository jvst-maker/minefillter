package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Kary wysłane z moda, najnowsze na górze. */
public class HistoryScreen extends Screen {
    private final Screen parent;
    private int scroll = 0;

    public HistoryScreen(Screen parent) {
        super(Text.literal("Historia kar (wysłane komendy)"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Wróć"), b -> close())
            .dimensions(width / 2 - 50, height - 30, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, 4, 4, width - 8, height - 8);
        McPanel.slot(context, 10, 22, width - 20, height - 58);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, 12, 11, 0xFF404040, false);
        List<OrderedText> lines = new ArrayList<>();
        for (int i = Store.HISTORY.size() - 1; i >= 0; i--) {
            lines.addAll(textRenderer.wrapLines(Text.literal(format(Store.HISTORY.get(i))), width - 36));
        }
        int visible = Math.max(1, (height - 66) / 10);
        scroll = Math.max(0, Math.min(scroll, lines.size() - visible));
        for (int i = scroll; i < Math.min(lines.size(), scroll + visible); i++) {
            context.drawTextWithShadow(textRenderer, lines.get(i), 16, 27 + (i - scroll) * 10, 0xFFFFFFFF);
        }
    }

    // zapis "yyyy-MM-dd HH:mm|nick|/komenda" w kolorach jak w filtrze
    private static String format(String line) {
        String[] p = line.split("\\|", 3);
        if (p.length < 3) return line;
        String date = p[0].replace(" ", ", ");
        String tag = p[2].startsWith("/ban") ? "§c[BAN]" : "§6[MUTE]";
        return "§7[" + date + "] " + tag + " §b<" + p[1] + "> §f" + p[2];
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical) * 3;
        return true;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
