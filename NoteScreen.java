package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** Notatka o graczu. Puste pole usuwa notatkę. */
public class NoteScreen extends Screen {
    private final Screen parent;
    private final String nick;
    private int glow;

    public NoteScreen(Screen parent, String nick) {
        super(Text.literal(L.t("Notatka: ") + nick));
        this.parent = parent;
        this.nick = nick;
        this.glow = Glow.index(nick);
    }

    @Override
    protected void init() {
        TextFieldWidget field = new TextFieldWidget(textRenderer, width / 2 - 130, height / 2 - 10, 260, 20, title);
        field.setMaxLength(120);
        field.setText(Store.note(nick));
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(glowLabel(), b -> {
            glow = (glow + 1) % Glow.COLORS.length;
            b.setMessage(glowLabel());
        }).dimensions(width / 2 - 102, height / 2 + 18, 204, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Zapisz")), b -> {
            Glow.set(nick, glow);
            Store.setNote(nick, field.getText());
            close();
        }).dimensions(width / 2 - 102, height / 2 + 42, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Anuluj")), b -> close())
            .dimensions(width / 2 + 2, height / 2 + 42, 100, 20).build());
    }

    private Text glowLabel() {
        Text color = Text.literal(L.t(Glow.NAMES[glow]))
            .styled(s -> glow == 0 ? s : s.withColor(Glow.COLORS[glow]));
        return Text.literal(L.t("Podświetlenie: ")).append(color);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 140, height / 2 - 36, 280, 106);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, width / 2 - 130, height / 2 - 26, 0xFF404040, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
