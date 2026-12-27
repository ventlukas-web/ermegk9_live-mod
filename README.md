# EmreGK9 – Minecraft-Mod für emregk9_live

Fabric-Mod für Minecraft **1.21.4 bis 26.4.1** mit Twitch-Chat im Spiel, Auktion, Giveaway-Glücksrad, HUDs, PvP-Anzeigen und vielen Tools. Design in Gold und Hellrosa mit Emres Skin.

**[⬇ Mod herunterladen](https://github.com/ventlukas-web/ermegk9_live-mod/releases/tag/latest)**

- Läuft nur bei dir im Client, auf dem Server muss nichts installiert sein
- Kein Gambling, keine Spawnerpreise
- Kein Auto-Update: Die Mod lädt keine neuen Versionen von selbst

## Welche Datei?

| Deine Minecraft-Version | Datei endet auf |
|---|---|
| 1.21.4 bis 1.21.11 | `mc` + genau deine Version, z. B. `mc1.21.8.jar` |
| 26.1 bis 26.1.2 | `mc26.1.2.jar` |
| 26.2 | `mc26.2.jar` |
| 26.3 | `mc26.3.jar` |
| 26.4 und 26.4.1 | `mc26.4.1.jar` |

## Installieren (Windows)

1. [Fabric Loader](https://fabricmc.net/use/installer/) für deine Minecraft-Version installieren (0.17.0 oder neuer).
2. [Fabric API](https://modrinth.com/mod/fabric-api) für dieselbe Version herunterladen.
3. `Windows + R` drücken, `%appdata%\.minecraft\mods` eingeben und Enter drücken.
4. Alte EmreGK9-Dateien dort löschen, dann die Fabric API und die EmreGK9-Datei hineinlegen.
5. Im Launcher das Fabric-Profil starten.

Beim ersten Betreten einer Welt öffnet sich eine kurze Anleitung. Später findest du sie im Menü oder mit `/emre anleitung`.

## Tasten

| Taste | Funktion |
|---|---|
| J | Menü öffnen |
| C (halten) | Zoom |
| H | Twitch-Chat ein- und ausblenden |
| F9 | Screenshot ohne HUD |

Alle Tasten lassen sich mit `/emre tasten` ändern. Rechner, Notizen, Timer, Fullbright und eigene Befehle können dort auch eine Taste bekommen.

## Das Menü

- **Zwei Schalter oben:** Vanilla oder Emre Style
- **Suchleiste:** durchsucht die ganze Mod
- **HUD-Editor:** alle Anzeigen mit der Maus verschieben
- **Themes:** 30 Farbschemas und eigene Farben

Von den HUD-Anzeigen ist am Anfang nur der Twitch-Chat an. Den Rest schaltest du im Menü ein. `/emre light` blendet alle HUDs auf einmal aus und wieder ein.

## Funktionen

### Stream
- **Twitch-Chat:** live im Spiel, Kanal und Prüfzeit einstellbar (Standard: alle 5 Sekunden)
- **Auktion:** Zahlungen an dich zählen als Gebote, mit großer Anzeige, Warteschlange, Verlängerung bei späten Geboten, Statistik und Verlauf
- **Giveaway:** Teilnahme per Stichwort im Chat, `/msg` oder Twitch, gezogen wird mit einem Glücksrad
- **Spenden & Top-Spender:** Meldung bei `/pay` an dich, Summe und Rangliste
- **Werbung:** schickt deinen Werbetext mit `/werbung` in den Chat
- **Anti-Leak:** versteckt Erze und Bedrock-Muster (oder alle Blöcke), F3-Koordinaten, Kompass und Wegpunkte. Hält eigene Nachrichten mit deinen Koordinaten, einer IP oder gesperrten Wörtern zurück

### Chat
- **Second Chat:** wichtige Zeilen in einem eigenen Fenster, mit Ton
- **Adblocker:** versteckt Chatzeilen mit deinen Wörtern
- **Pay- & TPA-Schutz:** fragt bei großen `/pay`-Beträgen und gesperrten Spielern nach
- **Autotext:** Text oder Befehl per Taste senden

### HUD
Uhrzeit, FPS und Ping, RAM, Keystrokes, Kompass, Rüstung, Item-Zähler, Scoreboard, Notizen, Wegpunkte, Modul-Liste, PvP-Anzeige (CPS, Combo, Reichweite), PvP-Items, Totem-Pops, Kampf-Kit

### Visuals
Zoom, Fullbright, NoFog, eigenes Fadenkreuz, Treffer-Effekte, Low-HP-Warnung, Luft-Partikel, Jump-Ringe, glänzender Regen, Partikel ausblenden, Cursor-Licht, Menü-Design, Wasserzeichen

### Tools
Lag-Analyse über alle installierten Mods, FPS-Optimierung, Rechner, Timer und Stoppuhr, Screenshot-Tool, 3D-Schematic-Vorschau mit Materialliste, Auto-Sprint, Werkzeug-Schutz, echter Item-Name

### Musik und Server
- **Spotify:** Playlists und Steuerung im Spiel, braucht Spotify Premium und eine eigene Spotify-App-ID
- **Apple Music:** zeigt unter Windows das laufende Lied und steuert es, ohne Login
- **Beitreten-Button:** im Hauptmenü direkt auf den Server

## Commands

Im Menü unter **Commands** stehen alle Befehle, dort kannst du sie anpassen und direkt ausführen. Die wichtigsten:

| Command | Funktion |
|---|---|
| `/emre` | Menü öffnen |
| `/emre light` | Alle HUDs aus- oder einblenden |
| `/emre hud` | Anzeigen verschieben |
| `/emre kanal <Name>` | Twitch-Kanal wechseln |
| `/laganalyse` | Alle Mods auf Lag durchsuchen |
| `/auction start 500k 2m Elytra` | Auktion starten: Startgebot, Dauer, Item |
| `/auction pause`, `resume`, `end`, `cancel` | Auktion steuern |
| `/auction queue add 500k 2m Elytra` | Auktion in die Warteschlange |
| `/giveaway start 5m 64 Diamanten` | Giveaway starten: Dauer, Gewinn |
| `/giveaway end`, `reroll`, `cancel` | Ziehen, neu ziehen, abbrechen |
| `/werbung` | Werbetext senden |
| `/wp add <Name>` | Wegpunkt setzen |
| `/note add <Text>` | Notiz speichern |
| `/timer 5m <Name>`, `/stopwatch start` | Timer und Stoppuhr |
| `/calc 5k*3` | Rechnen |
| `/schem` | Schematic-Vorschau |
| `/musik` | Musik-Fenster |

## Gut zu wissen

- Nicht jeder Server erlaubt Zoom, Fullbright oder PvP-Anzeigen. Schau vorher in die Regeln.
- Wenn es ruckelt: `/laganalyse` zeigt, welche Mod viel Rechenzeit braucht. [Sodium](https://modrinth.com/mod/sodium) bringt meistens am meisten FPS.
- Überdeckt der Minecraft-Chat eine Anzeige, verschiebst du sie mit `/emre hud`.

## Für Entwickler

`src` ist für 1.21.4 bis 1.21.11, `mc26` für 26.1 bis 26.4. Jeder Push auf `main` baut alle Dateien mit GitHub Actions und ersetzt das Release `latest`.
