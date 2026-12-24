package pl.example.chatfilter;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Wysyła komendy moderatorskie po potwierdzeniu. Uprawnienia sprawdza serwer. */
final class Moderation {
    static void mute(Screen parent, String nick) {
        Minecraft.getInstance().gui.setScreen(new MuteScreen(parent, nick));
    }

    static void ban(Screen parent, String nick) {
        MuteScreen screen = new MuteScreen(parent, nick);
        screen.startWithBan();
        Minecraft.getInstance().gui.setScreen(screen);
    }

    static void confirm(Screen parent, String nick, String command) {
        // tylko poprawny nick, żeby do komendy nie trafiły dodatkowe argumenty
        if (!nick.matches("\\.?[A-Za-z0-9_]{1,16}")) return;
        Minecraft client = Minecraft.getInstance();
        client.gui.setScreen(new ConfirmScreen(yes -> {
            if (yes && client.getConnection() != null) {
                client.getConnection().sendCommand(command);
                Store.addHistory(nick, command);
            }
            client.gui.setScreen(parent);
        }, Component.literal(L.t("Na pewno?")), Component.literal("/" + command)));
    }
}
