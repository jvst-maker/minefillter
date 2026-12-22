package pl.example.chatfilter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Wysyła komendy moderatorskie po potwierdzeniu. Uprawnienia sprawdza serwer. */
final class Moderation {
    static void mute(Screen parent, String nick) {
        MinecraftClient.getInstance().setScreen(new MuteScreen(parent, nick));
    }

    static void mute(Screen parent, String nick, String time) {
        confirm(parent, nick, "mute " + nick + " " + time + " test -h");
    }

    static void ban(Screen parent, String nick) {
        confirm(parent, nick, "ban " + nick + " shop");
    }

    private static void confirm(Screen parent, String nick, String command) {
        // tylko poprawny nick, żeby do komendy nie trafiły dodatkowe argumenty
        if (!nick.matches("\\.?[A-Za-z0-9_]{1,16}")) return;
        MinecraftClient client = MinecraftClient.getInstance();
        client.setScreen(new ConfirmScreen(yes -> {
            if (yes && client.getNetworkHandler() != null) {
                client.getNetworkHandler().sendChatCommand(command);
            }
            client.setScreen(parent);
        }, Text.literal("Na pewno?"), Text.literal("/" + command)));
    }
}
