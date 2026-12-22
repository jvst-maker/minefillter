package pl.example.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Wybór czasu wyciszenia. */
public class MuteScreen extends Screen {
    private static final String[] TIMES = {"10m", "20m", "30m", "1h", "2h", "6h", "12h", "24h"};
    private final Screen parent;
    private final String nick;

    public MuteScreen(Screen parent, String nick) {
        super(Text.literal("Mute: " + nick));
        this.parent = parent;
        this.nick = nick;
    }

    @Override
    protected void init() {
        for (int i = 0; i < TIMES.length; i++) {
            String time = TIMES[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(time),
                    b -> Moderation.mute(parent, nick, time))
                .dimensions(width / 2 - 101 + (i % 4) * 51, height / 2 - 22 + (i / 4) * 24, 49, 20)
                .build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Anuluj"), b -> close())
            .dimensions(width / 2 - 50, height / 2 + 32, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 111, height / 2 - 48, 222, 108);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, width / 2 - 101, height / 2 - 38, 0xFF404040, false);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
