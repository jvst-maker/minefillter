package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

/** Dwie kolumny: komendy mute i ban. Kliknięcie na liście wybiera aktywną. */
public class CommandsScreen extends Screen {
    private final Screen parent;
    private final TextFieldWidget[] fields = new TextFieldWidget[2];
    private String error = "";

    public CommandsScreen(Screen parent) {
        super(Text.literal(L.t("Komendy")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        column(0, false);
        column(1, true);
        add(Text.literal(L.t("Wróć")), width / 2 - 50, height - 28, 100, this::close);
    }

    private void column(int index, boolean ban) {
        int x = width / 2 - 154 + index * 158;
        String typed = fields[index] == null ? "" : fields[index].getText();
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, 36, 150, 18, title);
        field.setMaxLength(200);
        field.setPlaceholder(Text.literal(ban ? "/tempban" : "/tempmute"));
        field.setText(typed);
        fields[index] = addDrawableChild(field);

        add(Text.literal("§a[+]§r " + L.t("Dodaj")), x, 57, 150, () -> {
            if (Store.addCommand(ban, fields[index].getText())) {
                fields[index].setText("");
                error = "";
            } else {
                error = "Wpisz nazwę komendy, np. /tempmute";
            }
            clearAndInit();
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
            add(Text.literal(label), x, y, 128, () -> {
                Store.selectCommand(ban, command);
                clearAndInit();
            });
            add(Text.literal("§c[-]"), x + 130, y, 20, () -> {
                Store.removeCommand(ban, command);
                clearAndInit();
            });
        }
    }

    private void add(Text label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(label, b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 160, 4, 320, height - 8);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int x = width / 2 - 154;
        context.drawText(textRenderer, title, x, 10, 0xFF404040, false);
        context.drawText(textRenderer, "Mute", x, 25, 0xFF404040, false);
        context.drawText(textRenderer, "Ban", x + 158, 25, 0xFF404040, false);
        context.drawText(textRenderer, error, x, 81, 0xFFAA0000, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
