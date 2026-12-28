package pl.example.chatfilter;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class SavedPlayersScreen extends Screen {
    private final Screen parent;
    private int page = 0;
    private TextFieldWidget field;

    public SavedPlayersScreen(Screen parent) {
        super(Text.literal(L.t("Zapisani gracze (kliknij, aby usunąć)")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        String typed = field == null ? "" : field.getText();
        field = new TextFieldWidget(textRenderer, width / 2 - 105, height - 54, 150, 20, Text.literal("Nick"));
        field.setMaxLength(17);
        field.setPlaceholder(Text.literal("Nick"));
        field.setText(typed);
        addDrawableChild(field);
        setInitialFocus(field);
        addDrawableChild(ButtonWidget.builder(Text.literal("§a[+]§r " + L.t("Dodaj")), b -> addTyped())
            .dimensions(width / 2 + 49, height - 54, 56, 20).build());

        int perPage = perPage();
        int pages = Math.max(1, (Store.SAVED.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        int end = Math.min(Store.SAVED.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String nick = Store.SAVED.get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal("§c[-]§r " + nick + " §7(" + Store.punishments(nick) + ")"), b -> {
                Store.removePlayer(nick);
                clearAndInit();
            }).dimensions(width / 2 - 105, 28 + (i - page * perPage) * 22, 104, 20).build());

            addDrawableChild(ButtonWidget.builder(
                    Text.literal(Store.note(nick).isEmpty() ? "§7N" : "§bN"),
                    b -> client.setScreen(new NoteScreen(this, nick)))
                .dimensions(width / 2 + 1, 28 + (i - page * perPage) * 22, 26, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("§eMute"), b -> Moderation.mute(this, nick))
                .dimensions(width / 2 + 29, 28 + (i - page * perPage) * 22, 36, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("§cBan"), b -> Moderation.ban(this, nick))
                .dimensions(width / 2 + 69, 28 + (i - page * perPage) * 22, 36, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Następna strona")), b -> {
            page = (page + 1) % pages;
            clearAndInit();
        }).dimensions(width / 2 - 105, height - 30, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Wróć")), b -> close())
            .dimensions(width / 2 + 5, height - 30, 100, 20).build());
    }

    private int perPage() {
        return Math.max(1, (height - 84) / 22);
    }

    // zapisuje wpisany nick i pokazuje stronę, na której jest
    private void addTyped() {
        String nick = field.getText().trim();
        if (!nick.matches("\\.?[A-Za-z0-9_]{1,16}")) return;
        String existing = Store.SAVED.stream().filter(n -> n.equalsIgnoreCase(nick)).findFirst().orElse(null);
        if (existing == null) Store.savePlayer(nick);
        page = Store.SAVED.indexOf(existing == null ? nick : existing) / perPage();
        field.setText("");
        clearAndInit();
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
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 115, 4, 230, height - 8);
        McPanel.slot(context, width / 2 - 107, 24, 214, height - 82);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, (width - textRenderer.getWidth(title)) / 2,
            11, 0xFF404040, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
