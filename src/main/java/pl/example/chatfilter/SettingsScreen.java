package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Dźwięk, lista czasów i powody kar. */
public class SettingsScreen extends Screen {
    private final Screen parent;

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

        add(Text.literal("Powody mutów"), x, 68, 148,
            () -> client.setScreen(new ReasonsScreen(this, false)));
        add(Text.literal("Powody bana"), x + 152, 68, 148,
            () -> client.setScreen(new ReasonsScreen(this, true)));

        add(Text.literal(L.t("Komendy")), width / 2 - 105, height - 28, 100,
            () -> client.setScreen(new CommandsScreen(this)));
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
