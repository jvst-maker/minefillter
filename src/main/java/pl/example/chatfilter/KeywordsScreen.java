package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class KeywordsScreen extends Screen {
    private final Screen parent;
    private EditBox field;
    private int page = 0;
    private int category = 0;

    public KeywordsScreen(Screen parent) {
        super(Component.literal(L.t("Słowa filtra")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        field = new EditBox(font, width / 2 - 105, 24, 150, 20, title);
        field.setMaxLength(512);
        field.setWidth(92);
        addRenderableWidget(field);
        setInitialFocus(field);

        addRenderableWidget(Button.builder(Component.literal("§a[+]§r " + L.t("Dodaj")), b -> {
            Store.addKeywords(field.getValue(), Store.CATEGORIES[category]);
            rebuildWidgets();
        }).bounds(width / 2 + 49, 24, 56, 20).build());

        addRenderableWidget(Button.builder(Component.literal(Store.CATEGORIES[category]), b -> {
            category = (category + 1) % Store.CATEGORIES.length;
            b.setMessage(Component.literal(Store.CATEGORIES[category]));
        }).bounds(width / 2 - 10, 24, 56, 20).build());

        int perPage = Math.max(1, (height - 86) / 22);
        int pages = Math.max(1, (Store.KEYWORDS.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        int end = Math.min(Store.KEYWORDS.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String word = Store.KEYWORDS.get(i);
            addRenderableWidget(Button.builder(Component.literal("§c[-]§r " + Store.word(word) + " §7" + Store.category(word)), b -> {
                Store.removeKeyword(word);
                rebuildWidgets();
            }).bounds(width / 2 - 100, 52 + (i - page * perPage) * 22, 200, 20).build());
        }

        addRenderableWidget(Button.builder(Component.literal(L.t("Następna strona")), b -> {
            page = (page + 1) % pages;
            rebuildWidgets();
        }).bounds(width / 2 - 105, height - 30, 100, 20).build());

        addRenderableWidget(Button.builder(Component.literal(L.t("Wróć")), b -> onClose())
            .bounds(width / 2 + 5, height - 30, 100, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 115, 4, 230, height - 8);
        McPanel.slot(context, width / 2 - 107, 48, 214, height - 82);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.text(font, title, width / 2 - 105, 11, 0xFF404040, false);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        if (input.key() == GLFW.GLFW_KEY_ENTER || input.key() == GLFW.GLFW_KEY_KP_ENTER) {
            Store.addKeywords(field.getValue(), Store.CATEGORIES[category]);
            field.setValue("");
            rebuildWidgets();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void onClose() {
        Store.addKeywords(field.getValue(), Store.CATEGORIES[category]);
        minecraft.gui.setScreen(parent);
    }
}
