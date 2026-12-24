package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** Notatka o graczu. Puste pole usuwa notatkę. */
public class NoteScreen extends Screen {
    private final Screen parent;
    private final String nick;

    public NoteScreen(Screen parent, String nick) {
        super(Component.literal(L.t("Notatka: ") + nick));
        this.parent = parent;
        this.nick = nick;
    }

    @Override
    protected void init() {
        EditBox field = new EditBox(font, width / 2 - 130, height / 2 - 10, 260, 20, title);
        field.setMaxLength(120);
        field.setValue(Store.note(nick));
        addRenderableWidget(field);
        setInitialFocus(field);

        addRenderableWidget(Button.builder(Component.literal(L.t("Zapisz")), b -> {
            Store.setNote(nick, field.getValue());
            onClose();
        }).bounds(width / 2 - 102, height / 2 + 18, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal(L.t("Anuluj")), b -> onClose())
            .bounds(width / 2 + 2, height / 2 + 18, 100, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 140, height / 2 - 36, 280, 82);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.text(font, title, width / 2 - 130, height / 2 - 26, 0xFF404040, false);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
