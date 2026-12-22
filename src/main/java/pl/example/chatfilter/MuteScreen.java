package pl.example.chatfilter;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Mute z listy zapisanych graczy. */
public class MuteScreen extends Screen {
    private final Screen parent;
    private final String nick;
    private final PunishBar bar;
    private final List<Hit> hits = new ArrayList<>();
    private final List<Hit> listHits = new ArrayList<>();

    public MuteScreen(Screen parent, String nick) {
        super(Text.literal(L.t("Kara: ") + nick));
        this.parent = parent;
        this.nick = nick;
        this.bar = new PunishBar(nick, null);
    }

    void startWithBan() { bar.startWithBan(); }

    private int panelWidth() { return Math.min(360, width - 4); }
    private int left() { return (width - panelWidth()) / 2; }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Wróć")), b -> close())
            .dimensions(width / 2 - 50, height / 2 + 30, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, left(), height / 2 - 40, panelWidth(), 96);
        McPanel.slot(context, left() + 6, height / 2 - 24, panelWidth() - 12, 50);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, left() + 8, height / 2 - 34, 0xFF404040, false);
        hits.clear();
        listHits.clear();
        bar.draw(context, textRenderer, this, nick, left() + 10, height / 2 - 19,
            panelWidth() - 20, hits);
        bar.drawList(context, textRenderer, height, listHits);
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
    public void close() {
        client.setScreen(parent);
    }
}
