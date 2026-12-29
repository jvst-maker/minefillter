package pl.example.chatfilter;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.List;

/** Dźwięk, lista czasów i powody kar. */
public class SettingsScreen extends Screen {
    // numer z gradle.properties, więc aktualizuje się sam z każdą wersją
    private static final String VERSION = FabricLoader.getInstance().getModContainer("chatfilter")
        .map(mod -> mod.getMetadata().getVersion().getFriendlyString() + "v").orElse("");
    private int versionX;
    private final Screen parent;
    private String section = ""; // "", "mute" albo "ban"
    private TextFieldWidget shortName, sentence, values;
    private int page = 0;

    public SettingsScreen(Screen parent) {
        super(Text.literal(L.t("Ustawienia")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;

        add(Text.literal(L.t("Dźwięk: ") + (Store.sound ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x, 22, 98, () -> {
            Store.toggleSound();
            clearAndInit();
        });

        add(Text.literal(L.t("Łapanie linków: ") + (Store.links ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))),
                x + 101, 22, 98, () -> {
            Store.toggleLinks();
            clearAndInit();
        });

        add(Text.literal(L.t("Ukryj zakupy: ") + (Store.hideShop ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))),
                x + 202, 22, 98, () -> {
            Store.toggleHideShop();
            clearAndInit();
        });

        add(Text.literal(L.t("Wiadomości prywatne: ")
                + (Store.privateMessages ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x, 44, 184, () -> {
            Store.togglePrivate();
            clearAndInit();
        });

        add(Text.literal(L.t("Filtr prywatnych: ")
                + (Store.privateFilter ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x + 188, 44, 112, () -> {
            Store.togglePrivateFilter();
            clearAndInit();
        });

        add(Text.literal((section.equals("mute") ? "§e" : "") + L.t("Powody mutów")), x, 68, 148, () -> show("mute"));
        add(Text.literal((section.equals("ban") ? "§e" : "") + L.t("Powody bana")), x + 152, 68, 148, () -> show("ban"));
        add(Text.literal(L.t("Blokowane strony")), x, 90, 148,
            () -> client.setScreen(new BlockedScreen(this)));
        add(Text.literal("Auto-mute"), x + 152, 90, 148,
            () -> client.setScreen(new AutoMuteScreen(this)));

        int pages = section.isEmpty() ? 1 : reasonSection(x);

        add(Text.literal(L.t("Komendy")), width / 2 - (pages > 1 ? 155 : 105), height - 28, 100,
            () -> client.setScreen(new CommandsScreen(this)));
        if (pages > 1) {
            add(Text.literal(L.t("Następna strona")), width / 2 - 50, height - 28, 100, () -> {
                page++;
                clearAndInit();
            });
        }
        add(Text.literal(L.t("Wróć")), width / 2 + (pages > 1 ? 55 : 5), height - 28, pages > 1 ? 60 : 100, this::close);
        versionX = width / 2 + (pages > 1 ? 120 : 110);
    }

    // drugie kliknięcie tego samego przycisku chowa sekcję
    private void show(String name) {
        section = section.equals(name) ? "" : name;
        page = 0;
        shortName = sentence = values = null;
        clearAndInit();
    }

    /** Pola i lista powodów pod przyciskami; zwraca liczbę stron. */
    private int reasonSection(int x) {
        boolean ban = section.equals("ban");
        shortName = field(x, 128, 56, "Skrót", 10, shortName);
        sentence = field(x + 60, 128, 176, "Pełne zdanie powodu", 150, sentence);
        add(Text.literal("§a[+]§r " + L.t("Dodaj")), x + 240, 128, 60, () -> {
            if (!shortName.getText().isBlank() && !sentence.getText().isBlank()) {
                if (ban) Store.addBanReason(shortName.getText(), sentence.getText());
                else Store.addReason(shortName.getText(), sentence.getText());
                shortName.setText("");
                sentence.setText("");
            }
            clearAndInit();
        });

        if (!ban) { // czasy mutów do wyboru w pasku
            boolean fresh = values == null;
            values = field(x, 150, 236, "Czasy, np. 1,5,10,30", 100, values);
            if (fresh) values.setText(String.join(",", Store.VALUES));
            add(Text.literal(L.t("Zapisz")), x + 240, 150, 60, () -> {
                Store.setValues(values.getText());
                values = null;
                clearAndInit();
            });
        }

        List<String> reasons = ban ? Store.BAN_REASONS : Store.REASONS;
        int top = ban ? 152 : 174;
        int perPage = Math.max(1, (height - top - 32) / 20);
        int pages = Math.max(1, (reasons.size() + perPage - 1) / perPage);
        page = page % pages;
        int end = Math.min(reasons.size(), (page + 1) * perPage);
        for (int i = page * perPage; i < end; i++) {
            String line = reasons.get(i);
            String label = "§c[-]§r " + Store.word(line) + " §7| §r" + Store.category(line);
            add(Text.literal(label), x, top + (i - page * perPage) * 20, 300, () -> {
                if (ban) Store.removeBanReason(line);
                else Store.removeReason(line);
                clearAndInit();
            });
        }
        return pages;
    }

    // przy przebudowie ekranu zostaje wpisany tekst
    private TextFieldWidget field(int x, int y, int w, String hint, int max, TextFieldWidget old) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, w, 20, Text.literal(L.t(hint)));
        field.setMaxLength(max);
        field.setPlaceholder(Text.literal(L.t(hint)));
        if (old != null) field.setText(old.getText());
        return addDrawableChild(field);
    }

    private void add(Text label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(label, b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        super.renderBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 158, 4, 316, height - 8); // jeden panel, bez przerwy
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawText(textRenderer, title, width / 2 - 150, 10, 0xFF404040, false);
        context.drawText(textRenderer, VERSION, versionX, height - 22, 0xFF707070, false);
        if (!section.isEmpty()) {
            context.drawText(textRenderer, section.equals("ban") ? "Powody bana" : "Powody mutów",
                width / 2 - 150, 118, 0xFF404040, false);
        }
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
