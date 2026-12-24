package pl.example.chatfilter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Dźwięk, lista czasów i powody kar. */
public class SettingsScreen extends Screen {
    private final Screen parent;
    private String section = ""; // "", "mute" albo "ban"
    private EditBox shortName, sentence, values;
    private int page = 0;

    public SettingsScreen(Screen parent) {
        super(Component.literal(L.t("Ustawienia")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;

        add(Component.literal(L.t("Dźwięk: ") + (Store.sound ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x, 22, 98, () -> {
            Store.toggleSound();
            rebuildWidgets();
        });

        add(Component.literal(L.t("Łapanie linków: ") + (Store.links ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))),
                x + 101, 22, 98, () -> {
            Store.toggleLinks();
            rebuildWidgets();
        });

        add(Component.literal(L.t("Ukryj zakupy: ") + (Store.hideShop ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))),
                x + 202, 22, 98, () -> {
            Store.toggleHideShop();
            rebuildWidgets();
        });

        add(Component.literal(L.t("Wiadomości prywatne: ")
                + (Store.privateMessages ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x, 44, 184, () -> {
            Store.togglePrivate();
            rebuildWidgets();
        });

        add(Component.literal(L.t("Filtr prywatnych: ")
                + (Store.privateFilter ? "§a" + L.t("WŁ") : "§c" + L.t("WYŁ"))), x + 188, 44, 112, () -> {
            Store.togglePrivateFilter();
            rebuildWidgets();
        });

        add(Component.literal((section.equals("mute") ? "§e" : "") + "Powody mutów"), x, 68, 148, () -> show("mute"));
        add(Component.literal((section.equals("ban") ? "§e" : "") + "Powody bana"), x + 152, 68, 148, () -> show("ban"));
        add(Component.literal(L.t("Blokowane strony")), x, 90, 148,
            () -> minecraft.gui.setScreen(new BlockedScreen(this)));
        add(Component.literal("Auto-mute"), x + 152, 90, 148,
            () -> minecraft.gui.setScreen(new AutoMuteScreen(this)));

        int pages = section.isEmpty() ? 1 : reasonSection(x);

        add(Component.literal(L.t("Komendy")), width / 2 - (pages > 1 ? 155 : 105), height - 28, 100,
            () -> minecraft.gui.setScreen(new CommandsScreen(this)));
        if (pages > 1) {
            add(Component.literal(L.t("Następna strona")), width / 2 - 50, height - 28, 100, () -> {
                page++;
                rebuildWidgets();
            });
        }
        add(Component.literal(L.t("Wróć")), width / 2 + (pages > 1 ? 55 : 5), height - 28, 100, this::onClose);
    }

    // drugie kliknięcie tego samego przycisku chowa sekcję
    private void show(String name) {
        section = section.equals(name) ? "" : name;
        page = 0;
        shortName = sentence = values = null;
        rebuildWidgets();
    }

    /** Pola i lista powodów pod przyciskami; zwraca liczbę stron. */
    private int reasonSection(int x) {
        boolean ban = section.equals("ban");
        shortName = field(x, 128, 56, "Skrót", 10, shortName);
        sentence = field(x + 60, 128, 176, "Pełne zdanie powodu", 150, sentence);
        add(Component.literal("§a[+]§r " + L.t("Dodaj")), x + 240, 128, 60, () -> {
            if (!shortName.getValue().isBlank() && !sentence.getValue().isBlank()) {
                if (ban) Store.addBanReason(shortName.getValue(), sentence.getValue());
                else Store.addReason(shortName.getValue(), sentence.getValue());
                shortName.setValue("");
                sentence.setValue("");
            }
            rebuildWidgets();
        });

        if (!ban) { // czasy mutów do wyboru w pasku
            boolean fresh = values == null;
            values = field(x, 150, 236, "Czasy, np. 1,5,10,30", 100, values);
            if (fresh) values.setValue(String.join(",", Store.VALUES));
            add(Component.literal(L.t("Zapisz")), x + 240, 150, 60, () -> {
                Store.setValues(values.getValue());
                values = null;
                rebuildWidgets();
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
            add(Component.literal(label), x, top + (i - page * perPage) * 20, 300, () -> {
                if (ban) Store.removeBanReason(line);
                else Store.removeReason(line);
                rebuildWidgets();
            });
        }
        return pages;
    }

    // przy przebudowie ekranu zostaje wpisany tekst
    private EditBox field(int x, int y, int w, String hint, int max, EditBox old) {
        EditBox field = new EditBox(font, x, y, w, 20, Component.literal(L.t(hint)));
        field.setMaxLength(max);
        field.setHint(Component.literal(L.t(hint)));
        if (old != null) field.setValue(old.getValue());
        return addRenderableWidget(field);
    }

    private void add(Component label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(label, b -> action.run()).bounds(x, y, w, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        McPanel.panel(context, width / 2 - 158, 4, 316, height - 8); // jeden panel, bez przerwy
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.text(font, title, width / 2 - 150, 10, 0xFF404040, false);
        if (!section.isEmpty()) {
            context.text(font, section.equals("ban") ? "Powody bana" : "Powody mutów",
                width / 2 - 150, 118, 0xFF404040, false);
        }
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
