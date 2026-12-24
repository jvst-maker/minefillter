package pl.example.chatfilter;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Kary wysłane z moda, najnowsze na górze. */
public class HistoryScreen extends Screen {
    private final Screen parent;
    private int scroll = 0;
    private String status = "";
    private final List<Hit> hits = new ArrayList<>(); // przyciski [x]

    public HistoryScreen(Screen parent) {
        super(Component.literal(L.t("Historia kar (wysłane komendy)")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal(L.t("Wróć")), b -> onClose())
            .bounds(width / 2 + 5, height - 30, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal(L.t("Eksport do pliku")), b -> {
            try {
                status = "chatfilter-export/" + Store.exportHistory();
            } catch (IOException e) {
                status = L.t("Błąd zapisu");
            }
        }).bounds(width / 2 - 105, height - 30, 100, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, 4, 4, width - 8, height - 8);
        McPanel.slot(context, 10, 22, width - 20, height - 66);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.text(font, title, 12, 11, 0xFF404040, false);
        context.text(font, status, 12, height - 41, 0xFF006600, false);
        List<FormattedCharSequence> lines = new ArrayList<>();
        List<Integer> owners = new ArrayList<>(); // numer wpisu dla pierwszej linii, inaczej -1
        for (int i = Store.HISTORY.size() - 1; i >= 0; i--) {
            int before = lines.size();
            lines.addAll(font.split(Component.literal(format(Store.HISTORY.get(i))), width - 52));
            for (int j = before; j < lines.size(); j++) owners.add(j == before ? i : -1);
        }
        int visible = Math.max(1, (height - 74) / 10);
        scroll = Math.max(0, Math.min(scroll, lines.size() - visible));
        hits.clear();
        for (int i = scroll; i < Math.min(lines.size(), scroll + visible); i++) {
            int y = 27 + (i - scroll) * 10;
            int index = owners.get(i);
            if (index >= 0) {
                context.text(font, "§c[x]", 14, y, 0xFFFFFFFF);
                hits.add(new Hit(14, y, font.width("[x]"), 10, () -> Store.removeHistory(index)));
            }
            context.text(font, lines.get(i), 32, y, 0xFFFFFFFF);
        }
    }

    // zapis "yyyy-MM-dd HH:mm|nick|/komenda" w kolorach jak w filtrze
    private static String format(String line) {
        String[] p = line.split("\\|", 3);
        if (p.length < 3) return line;
        String date = p[0].replace(" ", ", ");
        String tag = p[2].split(" ")[0].equals("/" + Store.banCommand.split(" ")[0]) ? "§c[BAN]" : "§6[MUTE]";
        return "§7[" + date + "] " + tag + " §b<" + p[1] + "> §f" + p[2];
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        if (click.button() == 0) {
            for (Hit hit : hits) {
                if (hit.contains(click.x(), click.y())) {
                    hit.action().run();
                    hits.clear(); // numery wpisów się przesunęły
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical) * 3;
        return true;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
