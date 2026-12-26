package de.emregk9.tools;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.ui.SchematicScreen;
import de.emregk9.ui.Screens;

public class SchematicPreview extends Feature {
    public SchematicPreview() {
        super("schematic", "3D-Schematic-Vorschau", ".litematic ansehen, drehen, Materialliste · /schem", Category.TOOLS, true);
        action("Vorschau öffnen", () -> Screens.open(SchematicScreen::new));
    }

    @Override public boolean hasToggle() { return false; }
}
