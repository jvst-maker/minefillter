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
    private static final String[] CODES = {"e", "f", "c", "a", "b", "9", "d", "6"};
    private static final String[] NAMES = {"żółty", "biały", "czerwony", "zielony", "błękitny", "niebieski", "różowy", "pomarańczowy"};
    private int color;

    public NoteScreen(Screen parent, String nick) {
        super(Text.literal(L.t("Notatka: ") + nick));
        this.parent = parent;
        this.nick = nick;
        this.color = Math.max(0, java.util.Arrays.asList(CODES).indexOf(Store.noteColor(nick)));
    }

    @Override
    protected void init() {
        TextFieldWidget field = new TextFieldWidget(textRenderer, width / 2 - 130, height / 2 - 10, 260, 20, title);
        field.setMaxLength(120);
        field.setText(Store.note(nick));
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(colorLabel(), b -> {
            color = (color + 1) % CODES.length;
            b.setMessage(colorLabel());
        }).dimensions(width / 2 - 102, height / 2 + 18, 204, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Zapisz")), b -> {
            Store.setNoteColor(nick, CODES[color]);
            Store.setNote(nick, field.getText());
            close();
        }).dimensions(width / 2 - 102, height / 2 + 42, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(L.t("Anuluj")), b -> close())
            .dimensions(width / 2 + 2, height / 2 + 42, 100, 20).build());
    }

    private Text colorLabel() {
        return Text.literal(L.t("Kolor: ") + "§" + CODES[color] + L.t(NAMES[color]));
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
