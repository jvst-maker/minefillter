package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class KeywordsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;
    private int page = 0;
    private int category = 0;

    public KeywordsScreen(Screen parent) {
        super(Text.literal(L.t("Słowa filtra")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        field = new TextFieldWidget(textRenderer, width / 2 - 105, 24, 150, 20, title);
        field.setMaxLength(512);
        field.setWidth(92);
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("§a[+]§r " + L.t("Dodaj")), b -> {
            Store.addKeywords(field.getText(), Store.CATEGORIES[category]);
            clearAndInit();
        }).dimensions(width / 2 + 49, 24, 56, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(Store.CATEGORIES[category]), b -> {
            category = (category + 1) % Store.CATEGORIES.length;
            b.setMessage(Text.literal(Store.CATEGORIES[category]));
        }).dimensions(width / 2 - 10, 24, 56, 20).build());

        int perPage = Math.max(1, (height - 86) / 22);
        int pages = Math.max(1, (Store.KEYWORDS.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        int end = Math.min(Store.KEYWORDS.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String word = Store.KEYWORDS.get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal("§c[-]§r " + Store.word(word) + " §7" + Store.category(word)), b -> {
                Store.removeKeyword(word);
                clearAndInit();
            }).dimensions(width / 2 - 100, 52 + (i - page * perPage) * 22, 200, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Następna strona")), b -> {
            page = (page + 1) % pages;
            clearAndInit();
        }).dimensions(width / 2 - 105, height - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Wróć")), b -> close())
            .dimensions(width / 2 + 5, height - 30, 100, 20).build());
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
            Store.addKeywords(field.getText(), Store.CATEGORIES[category]);
            field.setText("");
            clearAndInit();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        Store.addKeywords(field.getText(), Store.CATEGORIES[category]);
        client.setScreen(parent);
    }
}
