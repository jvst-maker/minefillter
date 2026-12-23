package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Strony wpisane przez użytkownika: wykrywane w czacie, opcjonalnie ukrywane. */
public class BlockedScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;
    private int page = 0;

    public BlockedScreen(Screen parent) {
        super(Text.literal("Blokowane strony"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        String typed = field == null ? "" : field.getText();
        field = new TextFieldWidget(textRenderer, x, 24, 236, 20, title);
        field.setMaxLength(500);
        field.setPlaceholder(Text.literal("np. youtube.com, tiktok.com"));
        field.setText(typed);
        addDrawableChild(field);

        add(Text.literal("§a[+]§r " + L.t("Dodaj")), x + 240, 24, 60, () -> {
            Store.addBlocked(field.getText());
            field.setText("");
            clearAndInit();
        });
        add(Text.literal("Ukrywaj z czatu: " + (Store.hideBlocked ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))),
                x, 46, 300, () -> {
            Store.toggleHideBlocked();
            clearAndInit();
        });

        int perPage = Math.max(1, (height - 102) / 22);
        int pages = Math.max(1, (Store.BLOCKED.size() + perPage - 1) / perPage);
        page = page % pages;
        int end = Math.min(Store.BLOCKED.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String site = Store.BLOCKED.get(i);
            add(Text.literal("§c[-]§r " + site), x, 70 + (i - page * perPage) * 22, 300, () -> {
                Store.removeBlocked(site);
                clearAndInit();
            });
        }

        add(Text.literal(L.t("Następna strona")), width / 2 - 105, height - 28, 100, () -> {
            page++;
            clearAndInit();
        });
        add(Text.literal(L.t("Wróć")), width / 2 + 5, height - 28, 100, this::close);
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
