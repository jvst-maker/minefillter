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
        super(Text.literal(L.t("Kontekst wiadomości")));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Kopiuj")),
                b -> client.keyboard.setClipboard(entry.raw))
            .dimensions(width / 2 - 155, height - 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Kopiuj dowód")), b -> {
            client.keyboard.setClipboard(proof());
            b.setMessage(Text.literal("§a" + L.t("Skopiowano")));
        }).dimensions(width / 2 - 50, height - 30, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Wróć")), b -> close())
            .dimensions(width / 2 + 55, height - 30, 100, 20).build());
    }

    // tekst gotowy do wklejenia na Discorda
    private String proof() {
        String time = entry.text.getString().replaceAll("§.", "").substring(1, 9);
        StringBuilder out = new StringBuilder("**" + L.t("Gracz") + ":** ")
            .append(entry.nick == null ? L.t("nieznany") : "`" + entry.nick + "`")
            .append("\n**" + L.t("Data") + ":** ").append(entry.date).append(", ").append(time)
            .append("\n**" + L.t("Wiadomość") + ":**\n```\n").append(entry.raw.replace("```", "")).append("\n```");
        if (entry.nick != null) {
            for (int i = Store.HISTORY.size() - 1; i >= 0; i--) {
                String[] p = Store.HISTORY.get(i).split("\\|", 3);
                if (p.length == 3 && p[1].equalsIgnoreCase(entry.nick)) {
                    out.append("\n**" + L.t("Ostatnia kara") + " (").append(p[0]).append("):** `").append(p[2]).append("`");
                    break;
                }
            }
        }
        return out.toString();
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
        for (String line : entry.before) y = line(context, shown(line), y, 0xFF999999);
        y = line(context, entry.raw, y, 0xFFFFFF55);
        for (String line : entry.after) y = line(context, shown(line), y, 0xFF999999);
        context.disableScissor();
    }

    private String shown(String line) {
        return entry.category.equals("HELPOP") ? Clean.sector(line) : line;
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
