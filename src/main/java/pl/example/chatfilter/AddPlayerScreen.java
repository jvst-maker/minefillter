package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Ręczne wpisanie nicku, gdy mod go nie rozpoznał. */
public class AddPlayerScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget field;

    public AddPlayerScreen(Screen parent) {
        super(Text.literal("Wpisz nick gracza"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        field = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2 - 10, 200, 20, title);
        field.setMaxLength(32);
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("§a[+]§r Dodaj"), b -> {
            String nick = field.getText().trim();
            if (!nick.isEmpty()) ChatFilter.savePlayer(nick);
            close();
        }).dimensions(width / 2 - 100, height / 2 + 18, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Anuluj"), b -> close())
            .dimensions(width / 2 + 2, height / 2 + 18, 98, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 110, height / 2 - 36, 220, 82);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, width / 2 - 100, height / 2 - 26, 0xFF404040, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
