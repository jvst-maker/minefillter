package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** Limity linków (strona i odstęp) oraz komenda automatycznego muta. */
public class AutoMuteScreen extends Screen {
    private final Screen parent;
    private EditBox command, site, time;
    private int page = 0;
    private String error = "";

    public AutoMuteScreen(Screen parent) {
        super(Component.literal("Auto-mute"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        button("Auto-mute: " + (Store.autoMute ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ")), x, 22, 300, () -> {
            Store.toggleAutoMute();
            rebuildWidgets();
        });

        command = field(x, 56, 236, 200, command == null ? Store.autoMuteCommand : command.getValue(), "mute {nick} 10 m powod");
        button(L.t("Zapisz"), x + 240, 56, 60, () -> {
            error = Store.setAutoMuteCommand(command.getValue()) ? "" : L.t("Każda komenda musi zawierać {nick}");
            rebuildWidgets();
        });

        site = field(x, 90, 170, 100, site == null ? "" : site.getValue(), "youtube.com");
        time = field(x + 174, 90, 62, 10, time == null ? "" : time.getValue(), "30s / 2m");
        button("§a[+]§r " + L.t("Dodaj"), x + 240, 90, 60, () -> {
            if (Store.addLimit(site.getValue(), time.getValue())) {
                site.setValue("");
                time.setValue("");
                error = "";
            } else {
                error = "youtube.com + 30s / 2m";
            }
            rebuildWidgets();
        });

        int perPage = Math.max(1, (height - 154) / 22);
        int pages = Math.max(1, (Store.LIMITS.size() + perPage - 1) / perPage);
        page = page % pages;
        int end = Math.min(Store.LIMITS.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String line = Store.LIMITS.get(i);
            button("§c[-]§r " + Store.word(line) + " §7| §r" + Store.category(line) + " s",
                x, 124 + (i - page * perPage) * 22, 300, () -> {
                    Store.removeLimit(line);
                    rebuildWidgets();
                });
        }

        button(L.t("Następna strona"), width / 2 - 105, height - 28, 100, () -> {
            page++;
            rebuildWidgets();
        });
        button(L.t("Wróć"), width / 2 + 5, height - 28, 100, this::onClose);
    }

    private EditBox field(int x, int y, int w, int max, String value, String hint) {
        EditBox field = new EditBox(font, x, y, w, 20, Component.literal(hint));
        field.setMaxLength(max);
        field.setHint(Component.literal(hint));
        field.setValue(value);
        return addRenderableWidget(field);
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
            .bounds(x, y, w, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 158, 4, 316, height - 8);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        int x = width / 2 - 150;
        context.text(font, title, x, 10, 0xFF404040, false);
        context.text(font, "Mute:", x, 45, 0xFF404040, false);
        context.text(font, "Link / czas:", x, 79, 0xFF404040, false);
        context.text(font, error, x, 113, 0xFFAA0000, false);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
