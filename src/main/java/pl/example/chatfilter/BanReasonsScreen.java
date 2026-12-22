package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Tabelka powodów bana: skrót i pełne zdanie. */
public class BanReasonsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget shortName, sentence;
    private int page = 0;

    public BanReasonsScreen(Screen parent) {
        super(Text.literal("Powody bana"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        shortName = field(x, 56, "Skrót", 10, shortName);
        sentence = field(x + 60, 176, "Pełne zdanie powodu", 150, sentence);
        add(Text.literal("§a[+]§r " + L.t("Dodaj")), x + 240, 24, 60, () -> {
            if (Store.addBanReason(shortName.getText(), sentence.getText())) {
                shortName.setText("");
                sentence.setText("");
            }
            clearAndInit();
        });

        int perPage = Math.max(1, (height - 90) / 22);
        int pages = Math.max(1, (Store.BAN_REASONS.size() + perPage - 1) / perPage);
        page = page % pages;
        int end = Math.min(Store.BAN_REASONS.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String line = Store.BAN_REASONS.get(i);
            String label = "§c[-]§r " + Store.word(line) + " §7| §r" + Store.category(line);
            add(Text.literal(label), x, 52 + (i - page * perPage) * 22, 300, () -> {
                Store.removeBanReason(line);
                clearAndInit();
            });
        }

        add(Text.literal(L.t("Następna strona")), width / 2 - 105, height - 28, 100, () -> {
            page++;
            clearAndInit();
        });
        add(Text.literal(L.t("Wróć")), width / 2 + 5, height - 28, 100, this::close);
    }

    // przy przebudowie ekranu zostaje wpisany tekst
    private TextFieldWidget field(int x, int w, String hint, int max, TextFieldWidget old) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, 24, w, 20, Text.literal(L.t(hint)));
        field.setMaxLength(max);
        field.setPlaceholder(Text.literal(L.t(hint)));
        if (old != null) field.setText(old.getText());
        return addDrawableChild(field);
    }

    private void add(Text label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(label, b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 158, 4, 316, height - 8);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, width / 2 - 150, 10, 0xFF404040, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
