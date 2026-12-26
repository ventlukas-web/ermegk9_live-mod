package de.emregk9.test;

import de.emregk9.C;
import de.emregk9.core.Category;
import de.emregk9.core.Chat;
import de.emregk9.ui.MenuScreen;
import de.emregk9.ui.TutorialScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Startet eine Welt, oeffnet die Fenster der Mod und fuehrt Befehle aus. Laeuft nur in GitHub Actions, nicht in der fertigen Mod. */
public class SelfTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext t) {
        t.takeScreenshot("1-titel");
        try (TestSingleplayerContext w = t.worldBuilder().create()) {
            t.waitTicks(100);
            t.takeScreenshot("2-anleitung");
            t.runOnClient(mc -> C.setScreen(MenuScreen.at(null, Category.CHAT))); t.waitTicks(10); t.takeScreenshot("3-menue");
            t.runOnClient(mc -> C.setScreen(MenuScreen.at(null, Category.COMMANDS))); t.waitTicks(10); t.takeScreenshot("4-commands");
            t.runOnClient(mc -> C.setScreen(null)); t.waitTicks(5);
            for (String c : new String[]{"auction start 500k 2m Elytra", "timer 5m Test", "wp add Base", "laganalyse"}) { t.runOnClient(mc -> Chat.command(c)); t.waitTicks(10); }
            t.waitTicks(20); t.takeScreenshot("5-auktion");
            t.waitTicks(260); t.takeScreenshot("6-lag");
        }
    }
}
