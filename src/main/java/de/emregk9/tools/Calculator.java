package de.emregk9.tools;

import de.emregk9.core.Category;
import de.emregk9.core.Feature;
import de.emregk9.ui.CalculatorScreen;
import de.emregk9.ui.Screens;

public class Calculator extends Feature {
    public Calculator() {
        super("calc", "Rechner", "Rechner mit Verlauf · /calc oder /calc 5k*3", Category.TOOLS, true);
        action("Rechner öffnen", () -> Screens.open(p -> new CalculatorScreen(p)));
    }

    @Override public boolean hasToggle() { return false; }
}
