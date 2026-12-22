package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/** Okienko na pełne zdanie z powodem bana. */
public class BanReasonScreen extends Screen {
    private final Screen parent;
    private final String current;
    private final Consumer<String> save;
    private TextFieldWidget field;

    public BanReasonScreen(Screen parent, String current, Consumer<String> save) {
        super(Text.literal("Powód bana"));
        this.parent = parent;
        this.current = current;
        this.save = save;
    }

    @Override
    protected void init() {
        String text = field == null ? current : field.getText();
        field = new TextFieldWidget(textRenderer, width / 2 - 150, height / 2 - 10, 300, 20, title);
        field.setMaxLength(150);
        field.setText(text);
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Zapisz")), b -> {
            save.accept(field.getText().trim());
            close();
        }).dimensions(width / 2 - 102, height / 2 + 18, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Anuluj")), b -> close())
            .dimensions(width / 2 + 2, height / 2 + 18, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 160, height / 2 - 36, 320, 82);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, width / 2 - 150, height / 2 - 26, 0xFF404040, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
