package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Nicki, które nigdy nie dostają auto-muta. */
public class ExemptScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;
    private int page = 0;

    public ExemptScreen(Screen parent) {
        super(Text.literal(L.t("Wyjątki Auto-mute")));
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

        int perPage = Math.max(1, (height - 86) / 22);
        int pages = Math.max(1, (Store.EXEMPT.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        int end = Math.min(Store.EXEMPT.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String nick = Store.EXEMPT.get(i);
            button("§c[-]§r " + nick, width / 2 - 100, 52 + (i - page * perPage) * 22, 200, () -> {
                Store.removeExempt(nick);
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
        if (Store.addExempt(field.getText())) field.setText("");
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
        McPanel.slot(context, width / 2 - 107, 48, 214, height - 82);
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
