package pl.example.chatfilter;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/** Podświetlanie wybranych graczy. Widoczne tylko u Ciebie. */
public final class Glow {
    static final String[] NAMES = {"BRAK", "biały", "czerwony", "żółty", "zielony", "niebieski", "różowy"};
    static final int[] COLORS = {0, 0xFFFFFF, 0xFF5555, 0xFFFF55, 0x55FF55, 0x5555FF, 0xFF55FF};
    private static final List<String> SAVED = new ArrayList<>(); // nick|numer koloru

    static void load() {
        Store.read("glow", SAVED, List.of());
    }

    static int index(String nick) {
        for (String line : SAVED) {
            if (Store.word(line).equalsIgnoreCase(nick)) {
                try {
                    return Math.floorMod(Integer.parseInt(Store.category(line)), COLORS.length);
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        }
        return 0;
    }

    static void set(String nick, int index) {
        SAVED.removeIf(line -> Store.word(line).equalsIgnoreCase(nick));
        if (index > 0) SAVED.add(nick + "|" + index);
        Store.write("glow", SAVED);
    }

    /** Kolor obwódki dla tej postaci albo null, gdy nie ma być podświetlona. */
    public static Integer color(Entity entity) {
        if (!(entity instanceof PlayerEntity player) || entity == MinecraftClient.getInstance().player) return null;
        int index = index(player.getGameProfile().name());
        return index == 0 ? null : COLORS[index];
    }
}
