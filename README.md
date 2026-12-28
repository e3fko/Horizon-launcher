<img src="docs/logo.svg" width="96" alt="Horizon Launcher logo">

# Horizon Launcher

Launcher pre **1 DIN čínske Android rádio s pevným pásovým displejom** (napr. 1280×320, 1024×300).
Celé rozhranie je v jednom rade: dlaždice | mapa | hudba | hodiny + palubný počítač.
Vychádza z Launchera pre 2 DIN / 9" rádiá (1024×600, 1280×720) –
[Polaris](https://github.com/e3fko/Polaris-launcher). Od verzie 2.0 má **rovnaké funkcie ako Polaris 3.1**, iba s rozložením pre 1 DIN.

- Rozhranie sa samo prispôsobí výške displeja (pri malej výške zmenší hustotu, aby sa všetko zmestilo).
  Ak je na konkrétnom rádiu všetko priveľké/primalé: **Nastavenia → Vzhľad → Veľkosť rozhrania** (80–125 %).
- Celá obrazovka (skryté systémové lišty) je predvolene zapnutá – na nízkom displeji by zaberali veľa miesta.
- Zálohy na USB kľúč idú do priečinka `HorizonZaloha`.

## Čo vie

| Časť | Funkcia |
|---|---|
| Dlaždice (2×4) | Navigácia, Hudba, Telefón, obľúbená aplikácia, Aplikácie, Auto, Nastavenia, Spánok – **podrž ikonu = zmena aplikácie** |
| Offline mapa | Mapsforge mapa s polohou z GPS, tmavý režim, zoom – **bez internetu a bez SIM**; ťuknutie otvorí navigáciu |
| Pokyny navigácie | „↱ 300 m Hlavná“ prečítané z upozornení Google Máp / Mapy.com / Waze / OsmAnd |
| Hudba | čo práve hrá (Spotify, YouTube Music, rádio, BT audio…), obal albumu, priebeh, ◀◀ ▶/❚❚ ▶▶ |
| Skladba z mobilu | cez Wi-Fi z doplnku [Android Addon](https://github.com/e3fko/android_auto_addon) – keď ZLink názov skladby neukáže; ◀◀ ▶/❚❚ ▶▶ ovládajú mobil, podržanie karty = diagnostika |
| Upozornenia z mobilu | šifrovane z Android Addonu: zvonček pri hodinách, okienko aj cez Android Auto, zvuk |
| Priblíženie podľa rýchlosti | v meste bližšie, na diaľnici ďalej (Nastavenia → Offline mapa) |
| Záloha na USB | denne, 5 posledných dní; funguje aj na rádiách bez systémového výberu priečinka |
| Auto → Tankovanie | kniha tankovania, reálna spotreba l/100 km (plná–plná), cena za km, náklady za mesiac |
| Auto → Pripomienky | STK, EK, PZP, diaľničná známka (dátum), olej, rozvody (km) – upozornenie na domovskej obrazovke |
| Auto → História jázd | každá jazda sa uloží, export knihy jázd do CSV (Excel) |
| Deň / noc | mapa sa sama prepne na tmavú po západe slnka (výpočet z GPS, offline) |
| Android Auto | po pripojení mobilu (USB / Bluetooth) sa sama spustí AA aplikácia rádia, po odpojení späť na launcher |
| Palubný počítač | trasa, čas jazdy, priemer, max, nadmorská výška, smer – z GPS; podržaním vynuluješ |
| Aplikácie | mriežka všetkých aplikácií s vyhľadávaním, podržanie = detail aplikácie |
| Nastavenia | 6 farieb zvýraznenia, názov auta, celá obrazovka, povolenia |

Tlačidlo **Späť** launcher nikdy nezavrie, tlačidlo **Domov** zavrie zásuvku / nastavenia.

## 1. Zostavenie APK

### Možnosť A – Android Studio (odporúčané)
1. Nainštaluj Android Studio (Ladybug 2024.2 alebo novšie).
2. **File → Open** → vyber priečinok `HorizonLauncher`.
3. Počkaj na Gradle Sync (prvýkrát stiahne závislosti, chvíľu to trvá).
4. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
5. APK nájdeš v `app/build/outputs/apk/debug/app-debug.apk`.

### Možnosť B – GitHub (bez inštalácie čohokoľvek)
1. Nahraj priečinok do nového GitHub repozitára.
2. Záložka **Actions** → workflow *Build APK* sa spustí sám.
3. Po dobehnutí stiahni artefakt **HorizonLauncher-apk**.

## 2. Inštalácia do rádia
1. Skopíruj APK na USB kľúč → v rádiu otvor cez správcu súborov → Inštalovať
   (povoľ inštaláciu z neznámych zdrojov).
2. Stlač **Domov** → vyber **Horizon Launcher** → **Vždy**.
   Na FYT rádiách: *Nastavenia → Továrenské/Systém → Predvolený launcher* (heslo býva `3368`, `8888` alebo `1617`).
   Alebo v launcheri: Nastavenia → *Predvolený launcher*.
3. Pri prvom spustení povoľ **polohu** (rýchlomer).
4. V karte hudby klepni **Povoliť** → zapni *Horizon Launcher* v *Prístupe k upozorneniam*.

### Ak rádio nemá obrazovku „Prístup k upozorneniam“
Pripoj rádio k PC cez USB/ADB (alebo cez Wi-Fi ADB) a spusti:

```
adb shell cmd notification allow_listener sk.horizon.launcher/sk.horizon.launcher.media.MediaListenerService
```

Na Android 7–8:
```
adb shell settings put secure enabled_notification_listeners sk.horizon.launcher/sk.horizon.launcher.media.MediaListenerService
```

## Spojenie s mobilom (Android Addon)
1. Do **mobilu** nainštaluj [Android Addon](https://github.com/e3fko/android_auto_addon) 2.0 (predtým Polaris Addon; ten istý ako pre Polaris) a povoľ mu prístup k upozorneniam.
2. Pripoj mobil k rádiu (bezdrôtové Android Auto / ZLink alebo rovnaká Wi-Fi). Horizon ho nájde sám.
3. Upozornenia: v mobile *Upozornenia → Spárovať rádio*, v rádiu ťukni na **zvonček → Spárovať s mobilom** a opíš kód.
   Addon môže byť spárovaný iba s jedným rádiom naraz.

## Offline mapa (bez SIM karty)
1. Na PC / mobile stiahni mapy, ktoré chceš (stačí aj jedna):
   - Slovensko (237 MB): **https://download.mapsforge.org/maps/v5/europe/slovakia.map**
   - Česko (606 MB): **https://download.mapsforge.org/maps/v5/europe/czech-republic.map**
   - Poľsko (1,6 GB): **https://download.mapsforge.org/maps/v5/europe/poland.map**
2. Súbory `.map` nahraj na USB kľúč a pripoj k rádiu. V rádiu treba voľné miesto (všetky tri spolu asi 2,5 GB).
3. V launcheri ťukni na **Vybrať mapové súbory** (alebo Nastavenia → Offline mapa) a vyber ich – aj viac naraz (podržaním).
4. Launcher si mapy skopíruje k sebe (USB potom môžeš vytiahnuť) a kreslí ich ako jednu. Novšia mapa tej istej krajiny
   nahradí starú, každá sa dá v Nastaveniach odstrániť zvlášť.

Mapa sa otáča podľa smeru jazdy; vypneš to v Nastaveniach → **Otáčať mapu podľa smeru jazdy** (potom je hore sever).

Na samotnú navigáciu si doma cez Wi-Fi stiahni offline mapy v Google Mapách
(Profil → Offline mapy) alebo v Mapy.com / OsmAnd – navigujú potom aj bez dát.

## Štruktúra projektu

```
app/src/main/java/sk/horizon/launcher/
├── MainActivity.kt          – HOME aktivita, povolenia, celá obrazovka
├── LauncherViewModel.kt     – stav launchera, dock, nastavenia
├── data/AppRepository.kt    – zoznam aplikácií, predvolené aplikácie pre dock
├── data/Prefs.kt            – uložené nastavenia
├── media/MediaRepository.kt – čo hrá + ovládanie (MediaSession)
├── media/MediaListenerService.kt
├── location/SpeedRepository.kt – GPS rýchlosť a smer
└── ui/                      – Compose obrazovky (domov, aplikácie, nastavenia, téma)
```

## Úpravy
- **Farby** – `ui/theme/Theme.kt` → zoznam `Accents`.
- **Maximum rýchlomera** – `ui/HomeScreen.kt` → `MAX_SPEED`.
- **Predvolené aplikácie docku** – `data/AppRepository.kt` → `DEFAULT_CANDIDATES`.
- **Výška docku / rozloženie kariet** – `HomeScreen()` (váhy 1f / 0.85f / 1.35f).
