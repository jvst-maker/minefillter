package pl.example.chatfilter;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public class SavedPlayersScreen extends Screen {
    private final Screen parent;
    private int page = 0;

    public SavedPlayersScreen(Screen parent) {
        super(Text.literal("Zapisani gracze (kliknij nick, aby usunąć)"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int perPage = Math.max(1, (height - 64) / 22);
        int pages = Math.max(1, (ChatFilter.SAVED.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);

        int end = Math.min(ChatFilter.SAVED.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String nick = ChatFilter.SAVED.get(i);
            addDrawableChild(ButtonWidget.builder(Text.literal(nick + "  §c✖"), b -> {
                ChatFilter.removePlayer(nick);
                clearAndInit();
            }).dimensions(width / 2 - 100, 28 + (i - page * perPage) * 22, 200, 20).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Następna strona"), b -> {
            page = (page + 1) % pages;
            clearAndInit();
        }).dimensions(width / 2 - 105, height - 28, 100, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Wróć"), b -> close())
            .dimensions(width / 2 + 5, height - 28, 100, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 10, 0xFFFFFF55);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
