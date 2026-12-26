package de.emregk9.hud;

import de.emregk9.core.RowsHud;
import de.emregk9.tools.Notes;
import net.minecraft.client.MinecraftClient;

import java.util.List;

public class NotesHud extends RowsHud {
    public NotesHud() {
        super("notes", "Notizen", "Deine Notizen als HUD. /note add <Text>", false, 0.80f, 0.30f);
        action("Notizen-Fenster öffnen", () -> de.emregk9.ui.Screens.open(de.emregk9.ui.NotesScreen::new));
        custom(de.emregk9.core.Setting.text("Neue Notiz", () -> draft, v -> draft = v));
        action("Notiz hinzufügen", () -> { if (!draft.isBlank()) { Notes.add(draft); draft = ""; } });
        action("Letzte löschen", () -> Notes.remove(Notes.all().size() - 1));
        action("Alle löschen", Notes::clear);
    }

    private static String draft = "";

    @Override
    protected void rows(MinecraftClient mc, List<Row> out, boolean preview) {
        List<String> n = Notes.all();
        for (int k = 0; k < Math.min(10, n.size()); k++) {
            String t = n.get(k);
            if (t.length() > 40) t = t.substring(0, 39) + "…";
            out.add(new Row((k + 1) + ". " + t, ""));
        }
        if (n.size() > 10) out.add(new Row("+" + (n.size() - 10) + " weitere", ""));
        if (out.isEmpty()) out.add(new Row("/note add <Text>", ""));
    }
}
