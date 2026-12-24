package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;

/** Wiadomość z kilkoma liniami czatu przed i po. */
public class ContextScreen extends Screen {
    private final Screen parent;
    private final ChatFilter.Entry entry;

    public ContextScreen(Screen parent, ChatFilter.Entry entry) {
        super(Component.literal(L.t("Kontekst wiadomości")));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal(L.t("Kopiuj")),
                b -> minecraft.keyboardHandler.setClipboard(entry.raw))
            .bounds(width / 2 - 155, height - 30, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal(L.t("Kopiuj dowód")), b -> {
            minecraft.keyboardHandler.setClipboard(proof());
            b.setMessage(Component.literal("§a" + L.t("Skopiowano")));
        }).bounds(width / 2 - 50, height - 30, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal(L.t("Wróć")), b -> onClose())
            .bounds(width / 2 + 55, height - 30, 100, 20).build());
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
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, 4, 4, width - 8, height - 8);
        McPanel.slot(context, 10, 22, width - 20, height - 58);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.text(font, title, 12, 11, 0xFF404040, false);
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

    private int line(GuiGraphicsExtractor context, String text, int y, int color) {
        for (FormattedCharSequence part : font.split(Component.literal(text), width - 36)) {
            context.text(font, part, 16, y, color);
            y += 10;
        }
        return y + 3;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
