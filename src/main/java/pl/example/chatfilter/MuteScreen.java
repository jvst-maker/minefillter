package pl.example.chatfilter;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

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
        super(Component.literal(L.t("Kara: ") + nick));
        this.parent = parent;
        this.nick = nick;
        this.bar = new PunishBar(nick, null);
    }

    void startWithBan() { bar.startWithBan(); }

    private int panelWidth() { return Math.min(360, width - 4); }
    private int left() { return (width - panelWidth()) / 2; }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal(L.t("Wróć")), b -> onClose())
            .bounds(width / 2 - 50, height / 2 + 30, 100, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, left(), height / 2 - 40, panelWidth(), 96);
        McPanel.slot(context, left() + 6, height / 2 - 24, panelWidth() - 12, 50);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.text(font, title, left() + 8, height / 2 - 34, 0xFF404040, false);
        hits.clear();
        listHits.clear();
        bar.draw(context, font, this, nick, left() + 10, height / 2 - 19,
            panelWidth() - 20, hits);
        bar.drawList(context, font, height, listHits);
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
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
