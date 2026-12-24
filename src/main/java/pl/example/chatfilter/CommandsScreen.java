package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Dwie kolumny: komendy mute i ban. Kliknięcie na liście wybiera aktywną. */
public class CommandsScreen extends Screen {
    private final Screen parent;
    private final EditBox[] fields = new EditBox[2];
    private String error = "";

    public CommandsScreen(Screen parent) {
        super(Component.literal(L.t("Komendy")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        column(0, false);
        column(1, true);
        add(Component.literal(L.t("Wróć")), width / 2 - 50, height - 28, 100, this::onClose);
    }

    private void column(int index, boolean ban) {
        int x = width / 2 - 154 + index * 158;
        String typed = fields[index] == null ? "" : fields[index].getValue();
        EditBox field = new EditBox(font, x, 36, 150, 18, title);
        field.setMaxLength(200);
        field.setHint(Component.literal(ban ? "/tempban" : "/tempmute"));
        field.setValue(typed);
        fields[index] = addRenderableWidget(field);

        add(Component.literal("§a[+]§r " + L.t("Dodaj")), x, 57, 150, () -> {
            if (Store.addCommand(ban, fields[index].getValue())) {
                fields[index].setValue("");
                error = "";
            } else {
                error = "Wpisz nazwę komendy, np. /tempmute";
            }
            rebuildWidgets();
        });

        List<String> commands = ban ? Store.BAN_COMMANDS : Store.MUTE_COMMANDS;
        String active = ban ? Store.banCommand : Store.muteCommand;
        int visible = Math.max(1, (height - 134) / 22);
        // na małym ekranie widać najnowsze
        int first = Math.max(0, commands.size() - visible);
        for (int i = first; i < commands.size(); i++) {
            String command = commands.get(i);
            int y = 94 + (i - first) * 22;
            String label = (command.equals(active) ? "§a✔ §r/" : "/") + command.split(" ")[0];
            add(Component.literal(label), x, y, 128, () -> {
                Store.selectCommand(ban, command);
                rebuildWidgets();
            });
            add(Component.literal("§c[-]"), x + 130, y, 20, () -> {
                Store.removeCommand(ban, command);
                rebuildWidgets();
            });
        }
    }

    private void add(Component label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(label, b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 160, 4, 320, height - 8);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        int x = width / 2 - 154;
        context.text(font, title, x, 10, 0xFF404040, false);
        context.text(font, "Mute", x, 25, 0xFF404040, false);
        context.text(font, "Ban", x + 158, 25, 0xFF404040, false);
        context.text(font, error, x, 81, 0xFFAA0000, false);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
