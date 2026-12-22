# Zyk1or's Essential Tweaks (Fabric, Minecraft 1.21.11)

## Bauen mit GitHub
1. github.com -> Account -> GitHub Desktop installieren.
2. ZIP entpacken. In GitHub Desktop: File > Add local repository > Ordner wählen > "create a repository".
3. Commit, dann "Publish repository" und **Keep this code private** angehakt lassen.
4. Auf github.com im Repo: Tab "Actions" -> Lauf "build" -> unten bei Artifacts die ZIP laden. Darin liegt die .jar
   (die ohne "-sources").

## Installieren
Fabric Loader für 1.21.11 (fabricmc.net) + Fabric API 1.21.11 + diese jar in .minecraft/mods.
Menü: Rechte Shift-Taste (änderbar unter Optionen > Steuerung > Tastenbelegung).

## Nur für Tier-3
Namen in src/main/resources/zyk1or_allowed.txt eintragen, neu committen, neue jar verteilen
(z. B. in einem Discord-Kanal, den nur die Tier-3-Rolle sieht). Schützt nicht gegen Weitergabe durch Profis.

## Zahlungen / msg werden nicht erkannt?
config/zyk1or.json -> paymentPatterns / messagePatterns anpassen.

## Schriften
Poppins, Lora (SIL OFL), DejaVu Sans Mono. Eigene: .ttf in assets/zyk1or/font/ ersetzen.
