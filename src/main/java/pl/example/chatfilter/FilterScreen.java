package pl.example.chatfilter;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FilterScreen extends Screen {
    private int scroll = 0; // o ile pikseli przewinięto od dołu
    private ChatFilter.Entry expanded; // wiadomość z rozwiniętym paskiem
    private PunishBar bar = new PunishBar(null, null);
    private TextFieldWidget search;
    private String query = "";
    private String tab = "CZAT"; // CZAT, HELPOP, KONSOLA albo SPRAWDZANIE
    private boolean helpopTab() { return tab.equals("HELPOP"); }
    private final List<Hit> hits = new ArrayList<>();
    private final List<Hit> listHits = new ArrayList<>();

    public FilterScreen() {
        super(Text.literal(L.t("Filtrowane wiadomości")));
    }

    private int panelWidth() { return Math.min(380, width - 4); }
    private int left() { return (width - panelWidth()) / 2; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, left(), 4, panelWidth(), height - 8);
        McPanel.slot(context, left() + 6, 38, panelWidth() - 12, height - 96);
    }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, left() + 7, 21, panelWidth() - 14, 15, title);
        search.setPlaceholder(Text.literal(L.t("Szukaj po nicku lub słowie...")));
        search.setText(query);
        search.setChangedListener(value -> {
            query = value;
            scroll = 0;
            expanded = null;
        });
        addDrawableChild(search);

        button(L.t("Język") + ": " + L.CODES[L.language], left() + panelWidth() - 80, 8, 72, () -> {
            Store.nextLanguage();
            client.setScreen(new FilterScreen());
        });

        // zakładki
        long waiting = ChatFilter.MESSAGES.stream()
            .filter(e -> e.category.equals("HELPOP") && !e.done).count();
        // cztery zakładki dzielą miejsce na lewo od przycisku języka
        int space = panelWidth() - 92;
        int chat = space * 16 / 100, helpop = space * 26 / 100, console = space * 24 / 100;
        int check = space - chat - helpop - console - 6;
        int tx = left() + 8;
        button(tabColor("CZAT") + L.t("Czat"), tx, 8, chat, () -> showTab("CZAT"));
        tx += chat + 2;
        button(tabColor("HELPOP") + "HelpOp (" + waiting + ")", tx, 8, helpop, () -> showTab("HELPOP"));
        tx += helpop + 2;
        button(tabColor("KONSOLA") + L.t("KONSOLA"), tx, 8, console, () -> showTab("KONSOLA"));
        tx += console + 2;
        button(tabColor("SPRAWDZANIE") + "SPRAWDZANIE", tx, 8, check, () -> showTab("SPRAWDZANIE"));

        int w = (panelWidth() - 20) / 3;
        int x = left() + 8;
        button(L.t("Zapisani gracze"), x, height - 52, w, () -> client.setScreen(new SavedPlayersScreen(this)));
        button(L.t("Słowa filtra"), x + w + 2, height - 52, w, () -> client.setScreen(new KeywordsScreen(this)));
        button(L.t("Historia kar"), x + 2 * w + 4, height - 52, w, () -> client.setScreen(new HistoryScreen(this)));
        button(L.t("Ustawienia"), x, height - 30, w, () -> client.setScreen(new SettingsScreen(this)));
        button(L.t("Wyczyść"), x + w + 2, height - 30, w, () -> {
            ChatFilter.clearHistory();
            expanded = null;
            scroll = 0;
        });
        button(L.t("Zamknij"), x + 2 * w + 4, height - 30, w, this::close);
    }

    private String tabColor(String name) { return tab.equals(name) ? "§e" : ""; }

    private void showTab(String name) {
        tab = name;
        expanded = null;
        scroll = 0;
        bar.closeList();
        clearAndInit();
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
            .dimensions(x, y, w, y < 20 ? 12 : 20).build());
    }

    private List<ChatFilter.Entry> visibleEntries() {
        String q = query.toLowerCase(Locale.ROOT);
        return ChatFilter.MESSAGES.stream()
            .filter(e -> tab.equals("CZAT")
                ? !e.category.equals("HELPOP") && !e.category.equals("KONSOLA")
                    && !e.category.equals("SPRAWDZANIE")
                : e.category.equals(tab))
            .filter(e -> q.isEmpty() || e.raw.toLowerCase(Locale.ROOT).contains(q)
                || (e.nick != null && e.nick.toLowerCase(Locale.ROOT).contains(q)))
            .toList();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        hits.clear();
        listHits.clear();

        int x = left() + 10;
        int w = panelWidth() - 20;
        int top = 40;
        int bottom = height - 60;
        List<ChatFilter.Entry> entries = visibleEntries();

        List<List<OrderedText>> wrapped = new ArrayList<>();
        int total = 0;
        for (ChatFilter.Entry entry : entries) {
            List<OrderedText> lines = textRenderer.wrapLines(entry.text, w - (helpopTab() ? 62 : 44));
            wrapped.add(lines);
            total += lines.size() * 10 + 4 + (entry == expanded ? PunishBar.HEIGHT + 12 : 0);
        }
        scroll = Math.max(0, Math.min(scroll, total - (bottom - top)));
        int y = total <= bottom - top ? top : bottom - total + scroll;

        ChatFilter.Entry hovered = null;
        context.enableScissor(left() + 7, top - 1, left() + panelWidth() - 7, bottom + 1);
        for (int i = 0; i < wrapped.size(); i++) {
            ChatFilter.Entry entry = entries.get(i);
            List<OrderedText> lines = wrapped.get(i);

            // [+] stoi zaraz po godzinie
            String raw = entry.text.getString();
            int plus = raw.indexOf("[+]");
            if (plus >= 0 && y >= top && y + 10 <= bottom) {
                int px = x + textRenderer.getWidth(raw.substring(0, plus).replaceAll("§.", ""));
                hits.add(new Hit(px, y, textRenderer.getWidth("[+]"), 10, () -> {
                    Store.savePlayer(entry.nick);
                    client.keyboard.setClipboard(entry.nick); // nick także do schowka
                }));
            }
            // [x] usuwa wiadomość z okna
            int rx = x + w - (helpopTab() ? 56 : 38);
            context.drawTextWithShadow(textRenderer, "§c[x]", rx, y, 0xFFFFFFFF);
            if (y >= top && y + 10 <= bottom) {
                hits.add(new Hit(rx, y, textRenderer.getWidth("[x]"), 10, () -> {
                    ChatFilter.MESSAGES.remove(entry); // Entry porównywane po referencji
                    if (expanded == entry) expanded = null;
                    clearAndInit(); // odświeża licznik HelpOp
                }));
            }
            if (helpopTab()) {
                int dx = x + w - 38;
                context.drawTextWithShadow(textRenderer, entry.done ? "§a[✔]" : "§7[  ]", dx, y, 0xFFFFFFFF);
                if (y >= top && y + 10 <= bottom) {
                    hits.add(new Hit(dx, y, 18, 10, () -> {
                        entry.done = !entry.done;
                        clearAndInit(); // odświeża licznik na zakładce
                    }));
                }
            }
            if (entry.nick != null) {
                int ax = x + w - 18;
                context.drawTextWithShadow(textRenderer, entry == expanded ? "§e[/\\]" : "§e[\\/]",
                    ax, y, 0xFFFFFFFF);
                if (y >= top && y + 10 <= bottom) {
                    hits.add(new Hit(ax, y, 18, 10, () -> {
                        expanded = expanded == entry ? null : entry;
                        bar = new PunishBar(entry.nick, entry.category);
                    }));
                }
            }
            // klik w treść otwiera kontekst (dodany po [+] i [\/], więc ma niższy priorytet)
            int clickTop = Math.max(y, top);
            int clickHeight = Math.min(y + lines.size() * 10, bottom) - clickTop;
            if (clickHeight > 0) {
                hits.add(new Hit(x, clickTop, w - 20, clickHeight,
                    () -> client.setScreen(new ContextScreen(this, entry))));
            }
            if (!entry.links.isEmpty() && mouseX >= x && mouseX < x + w - 40
                    && mouseY >= Math.max(y, top) && mouseY < Math.min(y + lines.size() * 10, bottom)) {
                hovered = entry;
            }
            for (OrderedText line : lines) {
                context.drawTextWithShadow(textRenderer, line, x, y, 0xFFFFFFFF);
                y += 10;
            }
            if (entry == expanded) {
                // linijka widoczna tylko po rozwinięciu strzałką
                context.drawTextWithShadow(textRenderer,
                    "§d" + (Store.punishments(entry.nick) + 1) + L.t(". wykroczenie")
                        + (Store.note(entry.nick).isEmpty() ? "" : " §7| " + Store.note(entry.nick)), x, y + 2, 0xFFFFFFFF);
                y += 12;
                if (y >= top && y + PunishBar.HEIGHT <= bottom) {
                    bar.draw(context, textRenderer, this, entry.nick, x, y + 2, w, hits);
                } else {
                    bar.closeList();
                }
                y += PunishBar.HEIGHT;
            }
            y += 4;
        }
        context.disableScissor();
        if (expanded != null) bar.drawList(context, textRenderer, height, listHits);
        if (hovered != null && !bar.isOpen()) drawLinks(context, hovered.links, mouseX, mouseY);
    }

    // dymek z adresem po najechaniu na wiadomość
    private void drawLinks(DrawContext context, List<String> links, int mouseX, int mouseY) {
        List<OrderedText> lines = new ArrayList<>();
        for (String link : links) lines.addAll(textRenderer.wrapLines(Text.literal(link), Math.min(300, width - 20)));
        int w = 0;
        for (OrderedText line : lines) w = Math.max(w, textRenderer.getWidth(line));
        int h = lines.size() * 10 + 6;
        int x = Math.max(4, Math.min(mouseX + 8, width - w - 10));
        int y = mouseY + 12 + h > height ? Math.max(4, mouseY - h - 4) : mouseY + 12;
        context.fill(x - 1, y - 1, x + w + 7, y + h + 1, 0xFF5000FF);
        context.fill(x, y, x + w + 6, y + h, 0xFF100010);
        for (int i = 0; i < lines.size(); i++) {
            context.drawText(textRenderer, lines.get(i), x + 3, y + 3 + i * 10, 0xFF55FFFF, true);
        }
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
