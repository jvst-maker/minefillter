package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Gracze z rangą media i ich osobny limit czasu. */
public class MediaScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field, time;
    private int page = 0;

    public MediaScreen(Screen parent) {
        super(Text.literal(L.t("Ranga media")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        String typed = field == null ? "" : field.getText();
        field = new TextFieldWidget(textRenderer, width / 2 - 105, 24, 150, 20, title);
        field.setMaxLength(17);
        field.setPlaceholder(Text.literal("Nick"));
        field.setText(typed);
        addDrawableChild(field);
        setInitialFocus(field);
        button("§a[+]§r " + L.t("Dodaj"), width / 2 + 49, 24, 56, this::addTyped);

        button("Media: " + (Store.mediaOn ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ")), width / 2 - 105, 46, 210, () -> {
            Store.toggleMedia();
            clearAndInit();
        });

        String old = time == null ? Store.mediaSeconds + "s" : time.getText();
        time = new TextFieldWidget(textRenderer, width / 2 - 105, 68, 150, 20, Text.literal("30s"));
        time.setMaxLength(10);
        time.setText(old);
        addDrawableChild(time);
        button(L.t("Zapisz"), width / 2 + 49, 68, 56, () -> {
            if (Store.setMediaTime(time.getText())) time.setText(Store.mediaSeconds + "s");
        });

        int perPage = Math.max(1, (height - 130) / 22);
        int pages = Math.max(1, (Store.MEDIA.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        int end = Math.min(Store.MEDIA.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String nick = Store.MEDIA.get(i);
            button("§c[-]§r " + nick, width / 2 - 100, 96 + (i - page * perPage) * 22, 200, () -> {
                Store.removeMedia(nick);
                clearAndInit();
            });
        }

        button(L.t("Następna strona"), width / 2 - 105, height - 30, 100, () -> {
            page = (page + 1) % pages;
            clearAndInit();
        });
        button(L.t("Wróć"), width / 2 + 5, height - 30, 100, this::close);
    }

    private void addTyped() {
        if (Store.addMedia(field.getText())) field.setText("");
        clearAndInit();
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run())
            .dimensions(x, y, w, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 115, 4, 230, height - 8);
        McPanel.slot(context, width / 2 - 107, 92, 214, height - 126);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, width / 2 - 105, 11, 0xFF404040, false);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_ENTER || input.key() == GLFW.GLFW_KEY_KP_ENTER) {
            addTyped();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
