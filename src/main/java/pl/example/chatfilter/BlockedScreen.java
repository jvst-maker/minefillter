package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Lista blokowanych stron wpisywanych przez gracza. */
public class BlockedScreen extends Screen {
    private final Screen parent;
    private EditBox field;
    private int page = 0;

    public BlockedScreen(Screen parent) {
        super(Component.literal(L.t("Blokowane strony")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        String typed = field == null ? "" : field.getValue();
        field = new EditBox(font, width / 2 - 105, 24, 150, 20, title);
        field.setMaxLength(512);
        field.setHint(Component.literal("youtube.com"));
        field.setValue(typed);
        addRenderableWidget(field);
        setInitialFocus(field);
        button("§a[+]§r " + L.t("Dodaj"), width / 2 + 49, 24, 56, this::addTyped);

        button(L.t("Ukrywaj w czacie: ") + (Store.hideBlocked ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ")),
            width / 2 - 105, 46, 210, () -> {
                Store.toggleHideBlocked();
                rebuildWidgets();
            });

        int perPage = Math.max(1, (height - 108) / 22);
        int pages = Math.max(1, (Store.BLOCKED.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        int end = Math.min(Store.BLOCKED.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String site = Store.BLOCKED.get(i);
            button("§c[-]§r " + site, width / 2 - 100, 74 + (i - page * perPage) * 22, 200, () -> {
                Store.removeBlocked(site);
                rebuildWidgets();
            });
        }

        button(L.t("Następna strona"), width / 2 - 105, height - 30, 100, () -> {
            page = (page + 1) % pages;
            rebuildWidgets();
        });
        button(L.t("Wróć"), width / 2 + 5, height - 30, 100, this::onClose);
    }

    private void addTyped() {
        if (Store.addBlocked(field.getValue())) field.setValue("");
        rebuildWidgets();
    }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run())
            .bounds(x, y, w, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 115, 4, 230, height - 8);
        McPanel.slot(context, width / 2 - 107, 70, 214, height - 104);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.text(font, title, width / 2 - 105, 11, 0xFF404040, false);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (input.key() == GLFW.GLFW_KEY_ENTER || input.key() == GLFW.GLFW_KEY_KP_ENTER) {
            addTyped();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
