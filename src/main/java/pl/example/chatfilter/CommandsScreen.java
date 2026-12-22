package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Własne komendy (np. dla różnych serwerów) i wybór aktywnej. */
public class CommandsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget mute, ban;
    private String error = "";
    private int page = 0;

    public CommandsScreen(Screen parent) {
        super(Text.literal(L.t("Komendy")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // przy przebudowie ekranu zostaje to, co już wpisano
        String muteText = mute == null ? "/" + Store.muteCommand : mute.getText();
        String banText = ban == null ? "/" + Store.banCommand : ban.getText();
        mute = field(34, muteText);
        ban = field(64, banText);

        add(Text.literal("§a[+]§r " + L.t("Dodaj")), width / 2 - 155, 88, 100, () -> {
            if (Store.addPreset(mute.getText(), ban.getText())) error = "";
            else error = L.t("Każda komenda musi zawierać {nick}");
            clearAndInit();
        });

        int perPage = Math.max(1, (height - 156) / 22);
        int pages = Math.max(1, (Store.PRESETS.size() + perPage - 1) / perPage);
        page = page % pages;
        int end = Math.min(Store.PRESETS.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String preset = Store.PRESETS.get(i);
            String[] p = preset.split("\\|", 2);
            if (p.length < 2) continue;
            boolean active = p[0].equals(Store.muteCommand) && p[1].equals(Store.banCommand);
            int y = 124 + (i - page * perPage) * 22;
            String label = (active ? "§a✔ " : "") + "/" + p[0].split(" ")[0] + " §7| §r/" + p[1].split(" ")[0];
            add(Text.literal(label), width / 2 - 155, y, 286, () -> {
                Store.setCommands(p[0], p[1]);
                mute = null; // pola pokażą wybraną komendę
                ban = null;
                clearAndInit();
            });
            add(Text.literal("§c[-]"), width / 2 + 133, y, 22, () -> {
                Store.removePreset(preset);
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

    private TextFieldWidget field(int y, String text) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, width / 2 - 155, y, 310, 18, title);
        field.setMaxLength(200);
        field.setText(text);
        return addDrawableChild(field);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 160, 4, 320, height - 8);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int x = width / 2 - 155;
        context.drawText(textRenderer, title, x, 10, 0xFF404040, false);
        context.drawText(textRenderer, "Mute: {nick} {czas} {jednostka} {powod}", x, 24, 0xFF404040, false);
        context.drawText(textRenderer, "Ban: {nick} {czas} {jednostka} {powod}", x, 54, 0xFF404040, false);
        context.drawText(textRenderer, error, x, 112, 0xFFAA0000, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
