package pl.example.chatfilter;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class FilterScreen extends Screen {
    private int scroll = 0; // o ile pikseli przewinięto od dołu
    private ChatFilter.Entry expanded; // wiadomość z rozwiniętym paskiem
    private PunishBar bar = new PunishBar();
    private final List<Hit> hits = new ArrayList<>();
    private final List<Hit> listHits = new ArrayList<>();

    public FilterScreen() {
        super(Text.literal("Filtrowane wiadomości"));
    }

    private int panelWidth() { return Math.min(380, width - 4); }
    private int left() { return (width - panelWidth()) / 2; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, left(), 4, panelWidth(), height - 8);
        McPanel.slot(context, left() + 6, 22, panelWidth() - 12, height - 58);
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Słowa filtra"),
                b -> client.setScreen(new KeywordsScreen(this)))
            .dimensions(left() + panelWidth() - 88, 6, 80, 14).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Wyczyść"), b -> {
            ChatFilter.clearHistory();
            expanded = null;
            scroll = 0;
        }).dimensions(width / 2 - 155, height - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Zapisani gracze"),
                b -> client.setScreen(new SavedPlayersScreen(this)))
            .dimensions(width / 2 - 50, height - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Zamknij"), b -> close())
            .dimensions(width / 2 + 55, height - 30, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, left() + 8, 11, 0xFF404040, false);
        hits.clear();
        listHits.clear();

        int x = left() + 10;
        int w = panelWidth() - 20;
        int top = 24;
        int bottom = height - 38;

        List<List<OrderedText>> wrapped = new ArrayList<>();
        int total = 0;
        for (ChatFilter.Entry entry : ChatFilter.MESSAGES) {
            List<OrderedText> lines = textRenderer.wrapLines(entry.text(), w - 22);
            wrapped.add(lines);
            total += lines.size() * 10 + 4 + (entry == expanded ? PunishBar.HEIGHT : 0);
        }
        scroll = Math.max(0, Math.min(scroll, total - (bottom - top)));
        int y = total <= bottom - top ? top : bottom - total + scroll;

        context.enableScissor(left() + 7, top - 1, left() + panelWidth() - 7, bottom + 1);
        for (int i = 0; i < wrapped.size(); i++) {
            ChatFilter.Entry entry = ChatFilter.MESSAGES.get(i);
            List<OrderedText> lines = wrapped.get(i);

            // [+] stoi zaraz po godzinie
            String raw = entry.text().getString();
            int plus = raw.indexOf("[+]");
            if (plus >= 0 && y >= top && y + 10 <= bottom) {
                int px = x + textRenderer.getWidth(raw.substring(0, plus).replaceAll("§.", ""));
                hits.add(new Hit(px, y, textRenderer.getWidth("[+]"), 10, () -> {
                    if (entry.nick() == null) client.setScreen(new AddPlayerScreen(this));
                    else ChatFilter.savePlayer(entry.nick());
                }));
            }
            if (entry.nick() != null) {
                int ax = x + w - 18;
                context.drawTextWithShadow(textRenderer, entry == expanded ? "§e[/\\]" : "§e[\\/]",
                    ax, y, 0xFFFFFFFF);
                if (y >= top && y + 10 <= bottom) {
                    hits.add(new Hit(ax, y, 18, 10, () -> {
                        expanded = expanded == entry ? null : entry;
                        bar = new PunishBar();
                    }));
                }
            }
            for (OrderedText line : lines) {
                context.drawTextWithShadow(textRenderer, line, x, y, 0xFFFFFFFF);
                y += 10;
            }
            if (entry == expanded) {
                if (y >= top && y + PunishBar.HEIGHT <= bottom) {
                    bar.draw(context, textRenderer, this, entry.nick(), x, y + 2, w, hits);
                } else {
                    bar.closeList();
                }
                y += PunishBar.HEIGHT;
            }
            y += 4;
        }
        context.disableScissor();
        if (expanded != null) bar.drawList(context, textRenderer, height, listHits);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            for (Hit hit : listHits) {
                if (hit.contains(click.x(), click.y())) { hit.action().run(); return true; }
            }
            if (bar.isOpen()) { bar.closeList(); return true; }
            for (Hit hit : hits) {
                if (hit.contains(click.x(), click.y())) { hit.action().run(); return true; }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        bar.closeList();
        scroll += (int) Math.signum(vertical) * 20;
        return true;
    }
}
