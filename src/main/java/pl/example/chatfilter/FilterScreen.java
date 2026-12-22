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
    private final List<String> rowNicks = new ArrayList<>(); // nick w każdym widocznym wierszu

    public FilterScreen() {
        super(Text.literal("Filtrowane wiadomości"));
    }

    private int panelWidth() { return Math.min(360, width - 4); }
    private int left() { return (width - panelWidth()) / 2; }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, left(), 4, panelWidth(), height - 8);
        McPanel.slot(context, left() + 8, 22, panelWidth() - 16, height - 74);
    }

    @Override
    protected void init() {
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
        for (ChatFilter.Entry entry : ChatFilter.MESSAGES) {
            for (OrderedText line : textRenderer.wrapLines(entry.text(), panelWidth() - 28)) {
                lines.add(line);
                nicks.add(entry.nick());
            }
        }

        int visible = Math.max(1, (height - 80) / 10);
        scroll = Math.max(0, Math.min(scroll, lines.size() - visible));
        int start = Math.max(0, lines.size() - visible - scroll);
        int end = Math.min(lines.size(), start + visible);

        rowNicks.clear();
        String hint = "Kliknij wiadomość, aby zapisać gracza";
        context.drawText(textRenderer, hint, (width - textRenderer.getWidth(hint)) / 2,
            height - 46, 0xFF404040, false);

        int y = 28;
        for (int i = start; i < end; i++, y += 10) {
            context.drawTextWithShadow(textRenderer, lines.get(i), left() + 14, y, 0xFFFFFFFF);
            rowNicks.add(nicks.get(i));
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int row = (int) Math.floor((click.y() - 28) / 10);
        if (click.button() == 0 && row >= 0 && row < rowNicks.size()) {
            ChatFilter.savePlayer(rowNicks.get(row));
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
