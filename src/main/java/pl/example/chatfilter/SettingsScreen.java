package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Dźwięk, lista czasów i powody kar. */
public class SettingsScreen extends Screen {
    private final Screen parent;
    private int page = 0;

    public SettingsScreen(Screen parent) {
        super(Text.literal(L.t("Ustawienia")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;

        add(Text.literal(L.t("Dźwięk: ") + (Store.sound ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x, 22, 98, () -> {
            Store.toggleSound();
            clearAndInit();
        });

        add(Text.literal(L.t("Łapanie linków: ") + (Store.links ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))),
                x + 101, 22, 98, () -> {
            Store.toggleLinks();
            clearAndInit();
        });

        add(Text.literal(L.t("Ukryj zakupy: ") + (Store.hideShop ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))),
                x + 202, 22, 98, () -> {
            Store.toggleHideShop();
            clearAndInit();
        });

        add(Text.literal(L.t("Wiadomości prywatne: ")
                + (Store.privateMessages ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x, 44, 184, () -> {
            Store.togglePrivate();
            clearAndInit();
        });

        add(Text.literal(L.t("Filtr prywatnych: ")
                + (Store.privateFilter ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x + 188, 44, 112, () -> {
            Store.togglePrivateFilter();
            clearAndInit();
        });

        add(Text.literal("Powody bana"), x + 200, 5, 100,
            () -> client.setScreen(new BanReasonsScreen(this)));

        TextFieldWidget values = field(x, 68, 236, L.t("Czasy, np. 1,5,10,30"));
        values.setText(String.join(",", Store.VALUES));
        add(Text.literal(L.t("Zapisz")), x + 240, 68, 60, () -> {
            Store.setValues(values.getText());
            clearAndInit();
        });

        TextFieldWidget shortName = field(x, 92, 56, L.t("Skrót"));
        shortName.setMaxLength(10);
        TextFieldWidget text = field(x + 60, 92, 176, L.t("Pełne zdanie powodu"));
        add(Text.literal("§a[+]§r " + L.t("Dodaj")), x + 240, 92, 60, () -> {
            Store.addReason(shortName.getText(), text.getText());
            clearAndInit();
        });

        int perPage = Math.max(1, (height - 150) / 22);
        int pages = Math.max(1, (Store.REASONS.size() + perPage - 1) / perPage);
        page = page % pages;
        int end = Math.min(Store.REASONS.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String line = Store.REASONS.get(i);
            String label = "§c[-]§r " + Store.word(line) + ": " + Store.category(line);
            add(Text.literal(label), x, 118 + (i - page * perPage) * 22, 300, () -> {
                Store.removeReason(line);
                clearAndInit();
            });
        }

        add(Text.literal(L.t("Następna strona")), width / 2 - 155, height - 28, 100, () -> {
            page++;
            clearAndInit();
        });
        add(Text.literal(L.t("Komendy")), width / 2 - 50, height - 28, 100,
            () -> client.setScreen(new CommandsScreen(this)));
        add(Text.literal(L.t("Wróć")), width / 2 + 55, height - 28, 100, this::close);
    }

    private TextFieldWidget field(int x, int y, int w, String hint) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, w, 20, Text.literal(hint));
        field.setMaxLength(100);
        field.setPlaceholder(Text.literal(hint));
        return addDrawableChild(field);
    }

    private void add(Text label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(label, b -> action.run()).dimensions(x, y, w, y < 10 ? 16 : 20).build());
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
