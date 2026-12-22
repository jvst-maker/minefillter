package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

/** Wiadomość z kilkoma liniami czatu przed i po. */
public class ContextScreen extends Screen {
    private final Screen parent;
    private final ChatFilter.Entry entry;

    public ContextScreen(Screen parent, ChatFilter.Entry entry) {
        super(Text.literal("Kontekst wiadomości"));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Kopiuj"),
                b -> client.keyboard.setClipboard(entry.raw))
            .dimensions(width / 2 - 105, height - 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Wróć"), b -> close())
            .dimensions(width / 2 + 5, height - 30, 100, 20).build());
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
        context.enableScissor(11, 23, width - 11, height - 37);
        int y = 28;
        for (String line : entry.before) y = line(context, line, y, 0xFF999999);
        y = line(context, entry.raw, y, 0xFFFFFF55);
        for (String line : entry.after) y = line(context, line, y, 0xFF999999);
        context.disableScissor();
    }

    private int line(DrawContext context, String text, int y, int color) {
        for (OrderedText part : textRenderer.wrapLines(Text.literal(text), width - 36)) {
            context.drawTextWithShadow(textRenderer, part, 16, y, color);
            y += 10;
        }
        return y + 3;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
