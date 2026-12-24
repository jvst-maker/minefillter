package pl.example.chatfilter;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FilterScreen extends Screen {
    private int scroll = 0; // o ile pikseli przewinięto od dołu
    private ChatFilter.Entry expanded; // wiadomość z rozwiniętym paskiem
    private PunishBar bar = new PunishBar(null, null);
    private EditBox search;
    private String query = "";
    private String tab = "CZAT"; // CZAT, HELPOP, KONSOLA albo SPRAWDZANIE
    private boolean helpopTab() { return tab.equals("HELPOP"); }
    private final List<Hit> hits = new ArrayList<>();
    private final List<Hit> listHits = new ArrayList<>();

    public FilterScreen() {
        super(Component.literal(L.t("Filtrowane wiadomości")));
    }

    private int panelWidth() { return Math.min(380, width - 4); }
    private int left() { return (width - panelWidth()) / 2; }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, left(), 4, panelWidth(), height - 8);
        McPanel.slot(context, left() + 6, 38, panelWidth() - 12, height - 96);
    }

    @Override
    protected void init() {
        search = new EditBox(font, left() + 7, 21, panelWidth() - 14, 15, title);
        search.setHint(Component.literal(L.t("Szukaj po nicku lub słowie...")));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            scroll = 0;
            expanded = null;
        });
        addRenderableWidget(search);

        button(L.t("Język") + ": " + L.CODES[L.language], left() + panelWidth() - 80, 8, 72, () -> {
            Store.nextLanguage();
            minecraft.gui.setScreen(new FilterScreen());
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
        button(L.t("Zapisani gracze"), x, height - 52, w, () -> minecraft.gui.setScreen(new SavedPlayersScreen(this)));
        button(L.t("Słowa filtra"), x + w + 2, height - 52, w, () -> minecraft.gui.setScreen(new KeywordsScreen(this)));
        button(L.t("Historia kar"), x + 2 * w + 4, height - 52, w, () -> minecraft.gui.setScreen(new HistoryScreen(this)));
        button(L.t("Ustawienia"), x, height - 30, w, () -> minecraft.gui.setScreen(new SettingsScreen(this)));
        button(L.t("Wyczyść"), x + w + 2, height - 30, w, () -> {
            ChatFilter.clearHistory();
            expanded = null;
            scroll = 0;
        });
        button(L.t("Zamknij"), x + 2 * w + 4, height - 30, w, this::onClose);
    }

    private String tabColor(String name) { return tab.equals(name) ? "§e" : ""; }

    private void showTab(String name) {
        tab = name;
        expanded = null;
        scroll = 0;
        bar.closeList();
        rebuildWidgets();
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
            .bounds(x, y, w, y < 20 ? 12 : 20).build());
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
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        hits.clear();
        listHits.clear();

        int x = left() + 10;
        int w = panelWidth() - 20;
        int top = 40;
        int bottom = height - 60;
        List<ChatFilter.Entry> entries = visibleEntries();

        List<List<FormattedCharSequence>> wrapped = new ArrayList<>();
        int total = 0;
        for (ChatFilter.Entry entry : entries) {
            List<FormattedCharSequence> lines = font.split(entry.text, w - (helpopTab() ? 62 : 44));
            wrapped.add(lines);
            total += lines.size() * 10 + 4 + (entry == expanded ? PunishBar.HEIGHT + 12 : 0);
        }
        scroll = Math.max(0, Math.min(scroll, total - (bottom - top)));
        int y = total <= bottom - top ? top : bottom - total + scroll;

        context.enableScissor(left() + 7, top - 1, left() + panelWidth() - 7, bottom + 1);
        for (int i = 0; i < wrapped.size(); i++) {
            ChatFilter.Entry entry = entries.get(i);
            List<FormattedCharSequence> lines = wrapped.get(i);

            // [+] stoi zaraz po godzinie
            String raw = entry.text.getString();
            int plus = raw.indexOf("[+]");
            if (plus >= 0 && y >= top && y + 10 <= bottom) {
                int px = x + font.width(raw.substring(0, plus).replaceAll("§.", ""));
                hits.add(new Hit(px, y, font.width("[+]"), 10, () -> {
                    Store.savePlayer(entry.nick);
                    minecraft.keyboardHandler.setClipboard(entry.nick); // nick także do schowka
                }));
            }
            // [x] usuwa wiadomość z okna
            int rx = x + w - (helpopTab() ? 56 : 38);
            context.text(font, "§c[x]", rx, y, 0xFFFFFFFF);
            if (y >= top && y + 10 <= bottom) {
                hits.add(new Hit(rx, y, font.width("[x]"), 10, () -> {
                    ChatFilter.MESSAGES.remove(entry); // Entry porównywane po referencji
                    if (expanded == entry) expanded = null;
                    rebuildWidgets(); // odświeża licznik HelpOp
                }));
            }
            if (helpopTab()) {
                int dx = x + w - 38;
                context.text(font, entry.done ? "§a[✔]" : "§7[  ]", dx, y, 0xFFFFFFFF);
                if (y >= top && y + 10 <= bottom) {
                    hits.add(new Hit(dx, y, 18, 10, () -> {
                        entry.done = !entry.done;
                        rebuildWidgets(); // odświeża licznik na zakładce
                    }));
                }
            }
            if (entry.nick != null) {
                int ax = x + w - 18;
                context.text(font, entry == expanded ? "§e[/\\]" : "§e[\\/]",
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
                    () -> minecraft.gui.setScreen(new ContextScreen(this, entry))));
            }
            for (FormattedCharSequence line : lines) {
                context.text(font, line, x, y, 0xFFFFFFFF);
                y += 10;
            }
            if (entry == expanded) {
                // linijka widoczna tylko po rozwinięciu strzałką
                context.text(font,
                    "§d" + (Store.punishments(entry.nick) + 1) + L.t(". wykroczenie")
                        + (Store.note(entry.nick).isEmpty() ? "" : " §7| " + Store.note(entry.nick)), x, y + 2, 0xFFFFFFFF);
                y += 12;
                if (y >= top && y + PunishBar.HEIGHT <= bottom) {
                    bar.draw(context, font, this, entry.nick, x, y + 2, w, hits);
                } else {
                    bar.closeList();
                }
                y += PunishBar.HEIGHT;
            }
            y += 4;
        }
        context.disableScissor();
        if (expanded != null) bar.drawList(context, font, height, listHits);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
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
