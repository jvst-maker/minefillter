package pl.example.chatfilter;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/** Notatka nad nickiem gracza. Długi tekst zawija się i rośnie w górę. Widzisz ją tylko Ty. */
final class NoteTag {
    private static final double HEIGHT = 0.75; // odstęp nad głową, żeby nie zasłonić nicku i kasy
    private static final int MIN_WIDTH = 100;  // szerokość w pikselach tekstu, mniej więcej "VIP Nick"

    static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(NoteTag::render);
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || client.options.hudHidden) return;
        Vec3d camera = context.worldState().cameraRenderState.pos;
        float tick = client.getRenderTickCounter().getTickProgress(false);
        MatrixStack matrices = context.matrices();

        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (player == client.player || player.isInvisible() || player.isSneaking()) continue;
            String note = Store.note(player.getGameProfile().name()).trim();
            if (note.isEmpty()) continue;
            Vec3d pos = player.getLerpedPos(tick);
            double distance = pos.squaredDistanceTo(camera);
            if (distance > 32 * 32) continue;

            int width = Math.max(MIN_WIDTH, client.textRenderer.getWidth(player.getDisplayName()) + 30);
            List<String> lines = wrap(client.textRenderer, note, width);
            lines.add("\\/"); // znaczek wskazujący gracza
            String color = "§" + Store.noteColor(player.getGameProfile().name());
            matrices.push();
            matrices.translate(pos.x - camera.x, pos.y - camera.y, pos.z - camera.z);
            for (int i = 0; i < lines.size(); i++) {
                // ostatnia linia najniżej, wcześniejsze co 10 pikseli wyżej
                int y = -(lines.size() - 1 - i) * 10;
                context.commandQueue().submitLabel(matrices, new Vec3d(0, player.getHeight() + HEIGHT, 0), y,
                    Text.literal(color + lines.get(i)), true, 0xF000F0, distance,
                    context.worldState().cameraRenderState);
            }
            matrices.pop();
        }
    }

    // zawijanie po słowach; słowo dłuższe niż linia jest dzielone
    private static List<String> wrap(TextRenderer font, String text, int width) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split(" +")) {
            String joined = line.isEmpty() ? word : line + " " + word;
            if (font.getWidth(joined) <= width) {
                line = joined;
                continue;
            }
            if (!line.isEmpty()) lines.add(line);
            line = word;
            while (line.length() > 1 && font.getWidth(line) > width) {
                int cut = line.length() - 1;
                while (cut > 1 && font.getWidth(line.substring(0, cut)) > width) cut--;
                lines.add(line.substring(0, cut));
                line = line.substring(cut);
            }
        }
        if (!line.isEmpty()) lines.add(line);
        return lines;
    }
}
