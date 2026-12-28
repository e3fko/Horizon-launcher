# Horizon Launcher – kontext pre Claude Code

Android launcher (domovská obrazovka) pre čínske Android rádio v aute **Seat Altea** – **1 DIN rádio s pevným
pásovým displejom** (napr. 1280×320). Repozitár github.com/e3fko/horizon-launcher. Vznikol kópiou Altea Launchera
v2.12 (2 DIN), z ktorého je dnes **Polaris** (`../polaris/Polarislauncher`, github.com/e3fko/Polaris-launcher). Od v2.0
má Horizon všetky funkcie Polarisu 3.1 (pozri „Funkcie z Polarisu“); ďalšie zmeny treba prenášať ručne. Logo: `res/drawable/ic_launcher.xml` (slnko nad obzorom, meď #E0703A), kópia `docs/logo.svg`.
Majiteľ komunikuje po **slovensky** – odpovedaj po slovensky, UI texty sú po slovensky.
Chce kompletné, funkčné riešenia (nie útržky) a vždy otestované pred odovzdaním.

## Technológie
- Kotlin 2.0.21, Jetpack Compose (BOM 2024.10.01), Material 3, AGP 8.7.3, Gradle 8.9, JDK 17
- minSdk 24, targetSdk 35, balík `sk.horizon.launcher` (dá sa mať nainštalovaný popri Altea Launcheri `sk.altea.launcher`)
- Offline mapy: **Mapsforge 0.25.0** (`mapsforge-map-android`, `mapsforge-themes`, `androidsvg 1.4`)
- Žiadne Google Play Services, rádio **nemá SIM ani internet** – všetko musí fungovať offline.
- Cieľové rozlíšenie: pásový displej 1280×320 / 1024×300 (pomer ~4:1). Rozloženie je navrhnuté pre výšku
  236–320 dp; `ui/theme/Theme.kt` `StripDensity` zníži hustotu, ak by výška bola < `MIN_HEIGHT_DP` (236),
  a násobí ju voľbou „Veľkosť rozhrania“ (Prefs `uiScale`, 100 = auto). Celá obrazovka je predvolene zapnutá.

## Build
- `./gradlew :app:assembleDebug` (ak chýba wrapper: `gradle wrapper --gradle-version 8.9`)
- CI: `.github/workflows/build.yml` → testy + `:app:assembleRelease`, artefakt `HorizonLauncher-<verzia>.apk`
- **Podpis:** rovnaký stály kľúč ako Polaris, zo Secrets `POLARIS_KEYSTORE_BASE64`, `POLARIS_KEYSTORE_PASSWORD`,
  `POLARIS_KEY_ALIAS`, `POLARIS_KEY_PASSWORD`. Kým v repozitári nie sú, CI iba varuje a APK má **náhodný podpis** (nedá sa
  ním aktualizovať). Lokálny release podpisuje `~/.android/debug.keystore` = ten istý stály kľúč.
- **GitHub Release:** tag `v<verzia>`, názov iba číslo verzie, poznámky po slovensky (hore upozornenie „Starú verziu neodinštaluj“),
  APK `HorizonLauncher-<verzia>.apk`. Pred priložením vždy over podpis: `apksigner verify --print-certs` musí dať `823f4fd9…f19e1484`.
  **Stav 2026-12-28: Secrets v repozitári Horizonu chýbajú**, APK z CI (aj z tagu `v2.1`) má náhodný podpis – do Release ho nedávať.
  Release 2.1 má preto APK zostavené lokálne z tagu `v2.1` (`:app:assembleRelease`). Po doplnení Secrets túto poznámku zmazať.
- Unit testy: `./gradlew :app:testDebugUnitTest`

## Štruktúra (`app/src/main/java/sk/horizon/launcher/`)
- `MainActivity.kt` – HOME aktivita, povolenia, výber .map súboru (SAF), CSV export, USB/BT prijímače (Android Auto)
- `LauncherViewModel.kt` – celý stav launchera (obrazovky `Screen`: HOME, APPS, SETTINGS, TRIP, SLEEP, CAR, NOTIFS)
- `CrashLog.kt` – zachytí pád do `files/crash.txt`, pri ďalšom štarte sa zobrazí dialóg s kopírovaním
- `data/` – `Prefs` (SharedPreferences), `AppRepository` (zoznam aplikácií, predvolené pre panel),
  `CarData.kt` (tankovanie, pripomienky, história jázd v `files/cardata.json`, `SunCalc` východ/západ slnka)
- `location/SpeedRepository.kt` – GPS (LocationManager), palubný počítač, 0–100, satelity, archív jázd
- `media/` – `MediaRepository` (MediaSession – čo hrá), `MediaListenerService` (NotificationListener,
  zároveň číta pokyny navigácie z notifikácií Google Máp / Mapy.com / Waze → `NavInfo`)
- `ui/` – `HomeScreen` (jeden rad: dlaždice 2×4 | mapa | hudba | hodiny + palubný počítač; tlačidlá mapy
  vodorovne dole vpravo, pripomienka vpravo hore), `OfflineMap` (Mapsforge v AndroidView),
  `SleepScreen` (hodiny + obrysová mapa, téma `assets/outline_theme.xml`), `TripScreen`, `CarScreen`,
  `SettingsScreen`, `AppDrawer` (+ `AppPickerDialog`, vodorovne posúvaná mriežka), `LauncherRoot`, `theme/Theme.kt`
- 1 DIN UI pravidlá: podstránky majú kompaktnú hlavičku `ScreenHeader` (44 dp, `Components.kt`), `SearchField`
  je vlastné 44 dp pole (OutlinedTextField má min. 56 dp); formuláre (`FormDialog` v CarScreen) pri otvorenej
  klávesnici skryjú nadpis a zmenšia sa nad ňu (`imePadding`), inak by klávesnica prekryla všetko.

## Funkcie z Polarisu (v2.0, 2026-12-22)
Prenesené trojcestným zlúčením (predok `95ce878` = v2.12) z Polarisu 3.1 (`d5ce16e`). **Podrobnosti a pasce sú v CLAUDE.md
Polarisu** (v2.14 – v3.1) – platia aj tu, súbory majú rovnaké mená, iba balík `sk.horizon.launcher`.
- `media/PhoneLink.kt`, `PhoneHttp.kt` (skladba z mobilu), `notif/` (upozornenia, párovanie, zvuk), `SystemBars.kt`,
  `HorizonApp.kt` (v Polarise `PolarisApp`), `data/DirectBackup.kt`, `UsbStorage.kt`, `location/AutoZoom.kt`, `tools/GenSounds.java`.
- **Addon je spoločný** (od 2026-12-22 „Android Addon 2.0“, novší ako „Polaris Addon 3.0“). Protokol musí ostať: `"t":"polaris"`, `"PolarisAddon"` v `/ping`, `polaris-notif|` v `PairCrypto`.
  Nepremenovať! Zmeny protokolu robiť naraz v addone, Polarise aj tu. Addon sa páruje iba s jedným rádiom.
- Mená: prefs `horizon_launcher` / `horizon_trip` / `horizon_backup` / `horizon_phone`, logy `HorizonLink`, `HorizonMedia`, `HorizonNotif`,
  `HorizonSound`, `HorizonZoom`, `HorizonBars`, `HorizonBackup`. Obnova prijme aj zálohu Polarisu (`altea_…zip`), ale iba cez systémový
  výber súboru – zoznam v priamom režime ukazuje iba `horizon_…zip`.
- Vzhľad ostal Horizonu: dlaždice sa nemenili (Polaris ich na domove nemá), pribudol iba `NotifBell` pri hodinách; podržanie hodín =
  nastavenia. `NotifScreen`, `PairDialog`, `PhoneDiagDialog`, `PhoneMediaCard`, `NotifPopup` sú zmenšené pre 1 DIN.
- Nový dialóg: `KeepBarsHidden()` + obsah do `StripDialogContent` (dialóg inak nemá zmenšenú hustotu zo `StripDensity`).
- Overené v emulátore Android 10, 1280×320, s Addonom 3.0: skladba, ovládanie, párovanie, upozornenia, okienko cez inú aplikáciu, zvuk,
  štart cez BOOT, výpadok mobilu, priblíženie, záloha/obnova bez DocumentsUI. **V aute neoverené.**

## Dôležité detaily / pasce
- **Mapy krajín (v2.1):** `data/MapStore.kt` – každá krajina je `files/maps/<slovakia|czech-republic|poland|…>.map`, výber viacerých
  naraz (`OpenMultipleDocuments`), starý `current.map` sa pri štarte premenuje podľa Prefs `mapName`. `OfflineMap` ich spája cez
  `MultiMapDataStore(RETURN_ALL)`; poškodený súbor sa preskočí.
- **Otáčanie mapy (v2.1):** `location/MapHeading.kt` (zmeny < 3° sa ignorujú), VM `mapHeading`, Prefs `rotateMap`. Počas ručného
  posunu, státia a bez signálu otočenie ostáva. Pri otáčaní kreslí popisy samostatná `LabelLayer` (inak by boli hore nohami) a
  cache dlaždíc je väčšia. Značky sú „billboard“ – uhol šípky = smer jazdy + otočenie mapy. Otáča sa aj spánková mapa (`goSleep` obnoví sledovanie polohy).
- **Plynulý pohyb mapy (v2.2):** `location/MapGlide.kt` – medzi polohami z GPS (1×/s) sa poloha aj otočenie lineárne dopočítavajú (mapa je
  najviac asi 1 s pozadu, nikdy nepredbieha). `showPosition` v `OfflineMap` kreslí najviac 30×/s a iba pri zmene ≥ 1 px / 0,4°.
  Poloha sa zarovnáva na pixel + 0,25: Mapsforge stred zaokrúhľuje, ale značku odsekáva, inak sa šípka trasie.
- **Priblíženie nad 120 km/h (v2.1):** piate pásmo `AutoZoom`, Prefs `autoZoom_4` (kým nie je uložené: najviac stupeň pod `autoZoom_3`).
- Jazda na skutočnom tablete: poloha s rýchlosťou a smerom sa dá podstrčiť iba testovacou appkou (`addTestProvider`), `cmd location` smer nevie.
  Mapa Slovenska: https://download.mapsforge.org/maps/v5/europe/slovakia.map
- Tmavá mapa = ColorMatrix filter (inverzia jasu + otočenie odtieňa) na hardware vrstve MapView;
  šípka polohy (Mapsforge `Marker`) je preto vopred „od-invertovaná“ (`inversePaint`).
- Bitmapy šípky sú v cache → pri `marker.bitmap = …` treba `incrementRefCount()`, inak ich Mapsforge recykluje (pád).
- **Nikdy** nevolať `AndroidGraphicFactory.clearResourceMemoryCache()` pri zničení jednej mapy – zdieľa ju druhá mapa.
- **Miešanie dlaždíc (opravené v2.8):** Mapsforge má JEDEN statický pool recyklovaných bitmáp dlaždíc
  (`AndroidTileBitmap`, kľúč = veľkosť + priehľadnosť). Nepriehľadné bitmapy sa pri recyklácii nemažú a obrysová
  téma nekreslí plné pozadie → obrysová mapa kreslila čiary na staré farebné dlaždice. Riešenie:
  1. obrysová vrstva je `isTransparent = true` → vlastný pool (mazaný na priehľadno), hlavná `false`;
  2. `MapOwner` (VM) + `LaunchedEffect` v `LauncherRoot`: stará mapa sa zničí, 500 ms pauza (NONE), až potom
     vznikne nová – nikdy nebežia dve mapy naraz (ani počas fade-outu spánku).
  Tile cache je iba `InMemoryTileCache` (žiadna disková úroveň).
- **Detaily na mape (v2.9):** `ui/MapLayers.kt` – `MAP_LAYERS` (kategórie `cat="…"` témy MOTORIDER) a `HorizonMapTheme`
  (MOTORIDER + `XmlRenderThemeMenuCallback` vracia zapnuté kategórie). Popisy bez kategórie (miestne názvy,
  názvy lesov/vôd) dostanú pri načítaní vlastnú `x_…` kategóriu náhradou reťazcov v XML (téma je pevne 0.25.0;
  pri aktualizácii Mapsforge skontrolovať, že sa náhrady stále nájdu). UI je podstránka Nastavení (`MapLayersPage` v SettingsScreen). Výber v Prefs `mapLayers`, zmena sa
  aplikuje na existujúcej vrstve (`setXmlRenderTheme` + `purge`), mapa sa nevytvára nanovo. Obrysová mapa sa nemení.
- `LocationListener.onStatusChanged` musí byť implementovaný (Android < 11 inak padá).
- Kotlin: funkcia `setX()` koliduje so setterom property `x` (Platform declaration clash) – pomenúvať inak.
- GPS beží aj keď je launcher na pozadí (palubný počítač), MediaSession sa zastaví v onStop.

- **Jas podľa slnka (v2.10):** `SunCalc.dayFactor` (plynulý prechod ±40 min pri súmraku), slučka v `MainActivity`
  (každú minútu, beží aj na pozadí). S povolením WRITE_SETTINGS mení systémový jas, inak iba jas okna launchera.
- **Domov (v2.10):** Prefs `homeLat/homeLon` (Long bity), `vm.homeEstimate` (vzdušne × 1,4/1,25, rýchlosť z jázd),
  `HomeChip` na mape (ťuk = navigácia cez aplikáciu z modrej dlaždice), domček = Marker v `OfflineMap`.
- **Štatistiky (v2.10):** záložka v `CarScreen` – km po mesiacoch z histórie jázd + prebiehajúcej jazdy, palivo z tankovaní.

- **Hudba po naštartovaní (v2.11):** prvý `onStart` do 5 min od bootu alebo rozsvietenie displeja po ≥ 60 s tme
  (ACC) -> po 5 s `media.resume(lastMediaPkg)` (MEDIA_BUTTON priamo prehrávaču), potom `systemPlayKey()`
  (AudioManager.dispatchMediaKeyEvent). Log tag `HorizonMusic`. Posledný prehrávač v Prefs `lastMediaPkg`.
- **Záloha na USB (v2.12):** `data/Backup.kt` (`BackupManager`, nastavenia v samostatných prefs `horizon_backup` –
  obnova ich neprepíše). Priečinok na kľúči sa vyberá cez SAF `OpenDocumentTree` (trvalé povolenie); Android 11+
  nedovolí vybrať koreň kľúča → používateľ vytvorí/vyberie priečinok `HorizonZaloha` (ak sa vybraný priečinok tak volá,
  zálohy idú priamo doň, inak do podpriečinka). Raz denne `horizon_RRRR-MM-DD.zip` (cardata.json, prefs.json z
  `horizon_launcher` + `horizon_trip`, kniha_jazd.csv), zapisuje sa cez `.tmp` + premenovanie, ponechá 5 najnovších.
  Spúšťa sa 20 s po štarte + každých 10 min, pri `onStart` a pri `MEDIA_MOUNTED`. Obnova zo ZIP → reštart procesu. Obnova prijme aj zálohu Altea Launchera (info.json `app`, prefs pod `altea_…`).
  Log tag `HorizonBackup`. Emulátor: USB kľúč simuluje `adb shell sm set-virtual-disk true` + `sm partition disk:X public`;
  prehliadač dokumentov v emulátore ignoruje ťuknutia na položky → ovládať klávesmi (TAB/šípky/ENTER).
- **Strata GPS:** `SpeedRepository` po 5,5 s bez polohy nastaví `fixLost` + rýchlosť 0 (každá obrazovka sa prekreslí).
- Emulátor: GNSS HAL opakuje posledný `geo fix` každú sekundu – stratu signálu simuluj
  `adb shell cmd location set-location-enabled false`. Rýchlosť: `geo fix lon lat alt sats uzly`.

## Overené / otvorené
- v2.2 (2026-12-28): plynulý pohyb mapy, otáčanie v spánku – overené na tablete (Horizon) so simulovanou jazdou 60 km/h v zákrutách, hlavná aj spánková mapa. **V aute neoverené.**
- v2.1 (2026-12-28): overené na tablete Lenovo TB336FU (Android 16) so simulovanou jazdou – 3 mapy naraz (trojmedzie pri Čiernom), hranica na D2,
  otáčanie, posun, prepínač, 110/130 km/h, spánok. **V aute neoverené** (výkon rádia pri otáčaní).
- Funguje: základný launcher, mapa, palubný počítač, spánok, tankovanie, pripomienky, história jázd (na tablete).
- Hlásené: občasné pády (v2.5) – opravy v2.6–2.7 (refcount šípky, cache), treba overiť cez `adb logcat`.
- Nápady na ďalej: „kde som zaparkoval“, upozornenie na rýchlosť,
  rýchle prepínače (jas/hlasitosť/Wi-Fi/BT), OBD-II cez ELM327 (spotreba, teplota, napätie, chybové kódy),
  napätie batérie z MCU rádia (FYT/SYU – závisí od modelu).

## Testovanie
- Lokálne prostredie (Windows): JDK 17 v `~/.jdks/jdk-17.*` (JBR Android Studia je Java 25 – Gradle 8.9 na nej nebeží),
  SDK v `%LOCALAPPDATA%\Android\Sdk`, `local.properties` (negitovaný) so `sdk.dir`.
- Emulátor: AVD `Altea_Tablet_1280x720` (API 30 google_apis, na šírku). Obraz API 37 na tomto PC padá (system_server).
  **1 DIN pás simuluj:** `adb shell wm size 1280x320` + `adb shell wm density 160` (alebo 240 = test zmenšenia hustoty);
  späť `wm size reset` / `wm density reset`. Prvé `wm size` po štarte emulátora niekedy neprejde – zopakovať.
- Mapu do aplikácie bez importu: `adb push slovakia.map /data/local/tmp/` +
  `adb shell run-as sk.horizon.launcher sh -c 'mkdir -p files/maps && cp /data/local/tmp/slovakia.map files/maps/current.map'`.
  Z 2 DIN verzie v tom istom emulátore: `adb shell "run-as sk.altea.launcher cat files/maps/current.map | run-as sk.horizon.launcher sh -c 'mkdir -p files/maps && cat > files/maps/current.map'"`.
- Poloha / jazda: `adb emu geo fix <lon> <lat>` alebo GPX trasa v Extended controls emulátora.
- Screenshot: `adb exec-out screencap -p > screen.png`, pády: `adb logcat -b crash`.
