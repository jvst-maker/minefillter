package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Limity linków (strona i odstęp) oraz komenda automatycznego muta. */
public class AutoMuteScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget command, site, time;
    private int page = 0;
    private String error = "";

    public AutoMuteScreen(Screen parent) {
        super(Text.literal("Auto-mute"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        button("Auto-mute: " + (Store.autoMute ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ")), x, 22, 300, () -> {
            Store.toggleAutoMute();
            clearAndInit();
        });

        command = field(x, 56, 236, 200, command == null ? Store.autoMuteCommand : command.getText(), "mute {nick} 10 m powod");
        button(L.t("Zapisz"), x + 240, 56, 60, () -> {
            error = Store.setAutoMuteCommand(command.getText()) ? "" : L.t("Każda komenda musi zawierać {nick}");
            clearAndInit();
        });

        site = field(x, 90, 170, 100, site == null ? "" : site.getText(), "youtube.com / (link)");
        time = field(x + 174, 90, 62, 10, time == null ? "" : time.getText(), "30s / 2m");
        button("§a[+]§r " + L.t("Dodaj"), x + 240, 90, 60, () -> {
            if (Store.addLimit(site.getText(), time.getText())) {
                site.setText("");
                time.setText("");
                error = "";
            } else {
                error = "Czas: 30s, 2m albo puste = od razu";
            }
            clearAndInit();
        });

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Wyjątki")),
                b -> client.setScreen(new ExemptScreen(this)))
            .dimensions(width / 2 + 70, 5, 80, 16).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Media"),
                b -> client.setScreen(new MediaScreen(this)))
            .dimensions(width / 2 - 14, 5, 80, 16).build());

        int perPage = Math.max(1, (height - 154) / 22);
        int pages = Math.max(1, (Store.LIMITS.size() + perPage - 1) / perPage);
        page = page % pages;
        int end = Math.min(Store.LIMITS.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String line = Store.LIMITS.get(i);
            button("§c[-]§r " + Store.word(line) + " §7| §r" + (Store.category(line).equals("0") ? "od razu" : Store.category(line) + " s"),
                x, 124 + (i - page * perPage) * 22, 300, () -> {
                    Store.removeLimit(line);
                    clearAndInit();
                });
        }

        button(L.t("Następna strona"), width / 2 - 105, height - 28, 100, () -> {
            page++;
            clearAndInit();
        });
        button(L.t("Wróć"), width / 2 + 5, height - 28, 100, this::close);
    }

    private TextFieldWidget field(int x, int y, int w, int max, String value, String hint) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, w, 20, Text.literal(hint));
        field.setMaxLength(max);
        field.setPlaceholder(Text.literal(hint));
        field.setText(value);
        return addDrawableChild(field);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
            .dimensions(x, y, w, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 158, 4, 316, height - 8);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int x = width / 2 - 150;
        context.drawText(textRenderer, title, x, 10, 0xFF404040, false);
        context.drawText(textRenderer, "Mute:", x, 45, 0xFF404040, false);
        context.drawText(textRenderer, "Link lub słowo / czas:", x, 79, 0xFF404040, false);
        context.drawText(textRenderer, error, x, 113, 0xFFAA0000, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
