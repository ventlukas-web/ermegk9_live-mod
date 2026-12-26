package de.emregk9;

import com.mojang.blaze3d.platform.InputConstants;
import de.emregk9.core.Chat;
import de.emregk9.core.Features;
import de.emregk9.core.HudSettings;
import de.emregk9.core.Layout;
import de.emregk9.core.Notify;
import de.emregk9.core.Profiler;
import de.emregk9.hud.ArmorHud;
import de.emregk9.hud.ClockHud;
import de.emregk9.hud.CompassHud;
import de.emregk9.hud.FpsHud;
import de.emregk9.hud.ItemCounterHud;
import de.emregk9.hud.KeystrokesHud;
import de.emregk9.hud.ModuleListHud;
import de.emregk9.hud.NotesHud;
import de.emregk9.hud.RamHud;
import de.emregk9.hud.ScoreboardHud;
import de.emregk9.hud.TimerHud;
import de.emregk9.hud.WaypointsHud;
import de.emregk9.music.MusicFeature;
import de.emregk9.streaming.Advertising;
import de.emregk9.streaming.Auction;
import de.emregk9.streaming.Giveaway;
import de.emregk9.streaming.TwitchFeature;
import de.emregk9.tools.Calculator;
import de.emregk9.tools.FpsBoost;
import de.emregk9.tools.JoinButton;
import de.emregk9.tools.LagAnalysis;
import de.emregk9.tools.SchematicPreview;
import de.emregk9.tools.Screenshot;
import de.emregk9.ui.HudEditorScreen;
import de.emregk9.ui.MenuScreen;
import de.emregk9.ui.Screens;
import de.emregk9.visual.AirParticles;
import de.emregk9.visual.AntiLeak;
import de.emregk9.visual.Fullbright;
import de.emregk9.visual.JumpRings;
import de.emregk9.visual.LowHpWarning;
import de.emregk9.visual.NoFog;
import de.emregk9.visual.ShinyRain;
import de.emregk9.visual.Watermark;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** EmreGK9 – die Mod von emregk9_live fuer HugoSMP. Kein Gambling. */
public class EmreClient implements ClientModInitializer {
    public static final String ID = "emregk9";

    public static KeyMapping menuKey, chatKey, hudKey, fullbrightKey, shotKey, calcKey, notesKey, timerKey, zoomKey;
    /** Twitch-Chat per Taste ausgeblendet (Verbindung bleibt). */
    public static boolean hidden;

    /** /emre light: alle HUDs der Mod aus, bis man es wieder ausschaltet. */
    public static boolean light() { return de.emregk9.core.Store.bool("_light", "on", false); }

    @Override
    public void onInitializeClient() {
        EmreConfig.get();

        // Features (Reihenfolge = Reihenfolge im Menue)
        Features.add(new TwitchFeature());
        Features.add(new de.emregk9.chat.SecondChat());
        Features.add(new de.emregk9.chat.AdBlocker());
        Features.add(new de.emregk9.chat.PayGuard());
        de.emregk9.chat.CommandKeys cmdKeys = Features.add(new de.emregk9.chat.CommandKeys());
        Features.add(new HudSettings());
        Features.add(new ClockHud());
        Features.add(new FpsHud());
        Features.add(new KeystrokesHud());
        Features.add(new ModuleListHud());
        Features.add(new RamHud());
        Features.add(new CompassHud());
        Features.add(new ArmorHud());
        Features.add(new ItemCounterHud());
        Features.add(new de.emregk9.hud.PvpHud());
        Features.add(new de.emregk9.hud.PvpItemsHud());
        Features.add(new de.emregk9.hud.TotemPops());
        Features.add(new de.emregk9.hud.KitHud());
        Features.add(new WaypointsHud());
        Features.add(new NotesHud());
        Features.add(new ScoreboardHud());
        Features.add(new Fullbright());
        Features.add(new NoFog());
        Features.add(new AntiLeak());
        Features.add(new AirParticles());
        Features.add(new JumpRings());
        Features.add(new ShinyRain());
        Features.add(new LowHpWarning());
        Features.add(new de.emregk9.visual.Zoom());
        Features.add(new de.emregk9.visual.Crosshair());
        Features.add(new de.emregk9.visual.HitEffects());
        Features.add(new de.emregk9.visual.CursorGlow());
        Features.add(new de.emregk9.visual.ParticleFilter());
        Features.add(new Watermark());
        Features.add(new de.emregk9.visual.MenuDesign());
        Features.add(new Auction());
        Features.add(new Giveaway());
        Features.add(new de.emregk9.streaming.MoneyHud());
        Features.add(new Advertising());
        Features.add(new Calculator());
        Features.add(new TimerHud());
        Features.add(new Screenshot());
        Features.add(new SchematicPreview());
        Features.add(new LagAnalysis());
        Features.add(new FpsBoost());
        Features.add(new de.emregk9.tools.AutoSprint());
        Features.add(new de.emregk9.tools.ToolGuard());
        Features.add(new de.emregk9.tools.RealName());
        Features.add(new MusicFeature());
        Features.add(new JoinButton());
        Features.init();

        TwitchChat.start();

        // HUD in fester Reihenfolge: Platz verteilen -> Twitch-Chat -> Features -> Hinweise (nichts ueberdeckt sich)
        C.hudAfter(VanillaHudElements.MISC_OVERLAYS, Identifier.fromNamespaceAndPath(ID, "hud"), ctx -> {
            Minecraft mc = Minecraft.getInstance();
            Profiler.frame();
            if (C.hudHidden(mc) || C.screen(mc) instanceof de.emregk9.ui.JScreen) return; // im Menue nicht durchscheinen
            Layout.begin(ctx, mc, false);
            if (light()) { de.emregk9.streaming.Wheel.render(ctx, mc); return; }
            TwitchHud.render(ctx);
            if (EmreConfig.get().enabled && !hidden && TwitchHud.visibleRecently())
                Layout.occupied().add(new float[]{TwitchHud.bx, TwitchHud.by, TwitchHud.bw, TwitchHud.bh});
            Features.renderHud(ctx, mc, false);
            de.emregk9.streaming.Wheel.render(ctx, mc);
            Notify.render(ctx, mc);
        });
        net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.GAME.register((m, overlay) -> { if (!overlay) Layout.chatActivity(); });
        net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents.CHAT.register((m, sm, snd, pr, ts) -> Layout.chatActivity());
        // Eigenes Scoreboard ersetzt das Vanilla-Scoreboard, wenn eingeschaltet
        C.hudReplace(VanillaHudElements.SCOREBOARD, (ctx, orig) -> {
            ScoreboardHud sb = Features.get(ScoreboardHud.class);
            Minecraft mc = Minecraft.getInstance();
            if (sb != null && sb.isOn() && !light()) { if (!(C.screen(mc) instanceof de.emregk9.ui.JScreen)) sb.render(ctx, mc, false); }
            else orig.run();
        });

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.menu", C.KEY_J, cat));
        chatKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.toggle", C.KEY_H, cat));
        hudKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.hud", C.NONE, cat));
        fullbrightKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.fullbright", C.NONE, cat));
        shotKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.shot", C.KEY_F9, cat));
        calcKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.calc", C.NONE, cat));
        notesKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.notes", C.NONE, cat));
        timerKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.timer", C.NONE, cat));

        cmdKeys.bind(cat);
        zoomKey = KeyMappingHelper.registerKeyMapping(C.mapping("key.emregk9.zoom", C.KEY_C, cat));

        ClientLifecycleEvents.CLIENT_STARTED.register(mc -> {
            SkinView.load();
            de.emregk9.visual.OldTotem.remove();
            Features.started();
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.consumeClick()) if (C.screen(mc) == null) C.setScreen(new MenuScreen(null));
            while (hudKey.consumeClick()) if (C.screen(mc) == null) C.setScreen(new HudEditorScreen(null));
            while (chatKey.consumeClick()) {
                hidden = !hidden;
                Chat.bar("Twitch-Chat " + (hidden ? "ausgeblendet" : "eingeblendet"));
            }
            while (fullbrightKey.consumeClick()) {
                Fullbright f = Features.get(Fullbright.class);
                if (f != null) { f.toggle(); Chat.bar("Fullbright " + (f.isOn() ? "an" : "aus")); }
            }
            while (shotKey.consumeClick()) Screenshot.take(true);
            while (calcKey.consumeClick()) if (C.screen(mc) == null) C.setScreen(new de.emregk9.ui.CalculatorScreen(null));
            while (notesKey.consumeClick()) if (C.screen(mc) == null) C.setScreen(new de.emregk9.ui.NotesScreen(null));
            while (timerKey.consumeClick()) if (C.screen(mc) == null) C.setScreen(new de.emregk9.ui.TimerScreen(null));
            Screens.tick(mc);
            de.emregk9.ui.TutorialScreen.firstTime(mc);
            de.emregk9.core.FeatureKeys.tick(mc);
            Features.tick(mc);
        });

        ClientCommandRegistrationCallback.EVENT.register((d, reg) -> Commands.register(d));
    }
}
