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
    private int scroll = 0; // ile linii przewinięto od dołu
    private final List<Boolean> rowFirst = new ArrayList<>(); // czy to pierwsza linia wiadomości
    private final List<String> rowNicks = new ArrayList<>(); // nick w każdym widocznym wierszu

    public FilterScreen() {
        super(Text.literal("Filtrowane wiadomości"));
    }

    private int panelWidth() { return Math.min(360, width - 4); }
    private int left() { return (width - panelWidth()) / 2; }
    private int muteX() { return left() + panelWidth() - 54; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, left(), 4, panelWidth(), height - 8);
        McPanel.slot(context, left() + 8, 22, panelWidth() - 16, height - 74);
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Słowa filtra"),
                b -> client.setScreen(new KeywordsScreen(this)))
            .dimensions(left() + panelWidth() - 88, 6, 80, 14).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Wyczyść"), b -> {
            ChatFilter.clearHistory();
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

        List<OrderedText> lines = new ArrayList<>();
        List<String> nicks = new ArrayList<>();
        List<Boolean> firsts = new ArrayList<>();
        for (ChatFilter.Entry entry : ChatFilter.MESSAGES) {
            boolean first = true;
            for (OrderedText line : textRenderer.wrapLines(entry.text(), panelWidth() - 72)) {
                firsts.add(first);
                first = false;
                lines.add(line);
                nicks.add(entry.nick());
            }
        }

        int visible = Math.max(1, (height - 80) / 10);
        scroll = Math.max(0, Math.min(scroll, lines.size() - visible));
        int start = Math.max(0, lines.size() - visible - scroll);
        int end = Math.min(lines.size(), start + visible);

        rowNicks.clear();
        rowFirst.clear();
        String hint = "Kliknij [+], aby zapisać gracza";
        context.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2,
            height - 46, 0xFF404040, false);

        int y = 28;
        for (int i = start; i < end; i++, y += 10) {
            context.drawTextWithShadow(textRenderer, lines.get(i), left() + 14, y, 0xFFFFFFFF);
            rowNicks.add(nicks.get(i));
            rowFirst.add(firsts.get(i));
            if (firsts.get(i) && nicks.get(i) != null) {
                context.drawTextWithShadow(textRenderer, "§e[M]", muteX(), y, 0xFFFFFFFF);
                context.drawTextWithShadow(textRenderer, "§c[B]", muteX() + 22, y, 0xFFFFFFFF);
            }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int row = (int) Math.floor((click.y() - 28) / 10);
        if (click.button() == 0 && row >= 0 && row < rowNicks.size()) {
            String nick = rowNicks.get(row);
            if (nick != null && rowFirst.get(row) && click.x() >= muteX()) {
                if (click.x() < muteX() + 20) Moderation.mute(this, nick);
                else if (click.x() >= muteX() + 22 && click.x() < muteX() + 42) Moderation.ban(this, nick);
                return true;
            }
            if (nick == null) client.setScreen(new AddPlayerScreen(this));
            else ChatFilter.savePlayer(nick);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll += (int) Math.signum(vertical) * 3;
        return true;
    }
}
