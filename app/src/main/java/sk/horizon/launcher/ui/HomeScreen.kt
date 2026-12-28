package sk.horizon.launcher.ui

import android.os.SystemClock
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TurnRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import sk.horizon.launcher.KeepBarsHidden
import sk.horizon.launcher.LauncherViewModel
import sk.horizon.launcher.MapOwner
import sk.horizon.launcher.Screen
import sk.horizon.launcher.location.GpsState
import sk.horizon.launcher.location.SpeedRepository
import sk.horizon.launcher.data.CarDataRepository
import sk.horizon.launcher.data.Severity
import sk.horizon.launcher.data.ReminderStatus
import sk.horizon.launcher.data.ReminderKind
import sk.horizon.launcher.data.Reminder
import sk.horizon.launcher.media.MediaState
import sk.horizon.launcher.media.NavInfo
import sk.horizon.launcher.notif.PhoneNotifs
import sk.horizon.launcher.ui.theme.StripDialogContent
import sk.horizon.launcher.ui.theme.Palette
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

// farby dlaždíc bočného panela
private val NavBlue = Color(0xFF2F7BF5)
private val MusicGreen = Color(0xFF1DB954)
private val PhoneGreen = Color(0xFF34C759)
private val TileGray = Color(0xFF2A2A2E)
private val MapBg = Color(0xFF1B2230)
private val CardBg = Color(0xFF16181D)

private val HEADINGS = listOf("S", "SV", "V", "JV", "J", "JZ", "Z", "SZ")
private val SK = Locale.forLanguageTag("sk-SK")
private val DAYS = listOf("Ne", "Po", "Ut", "St", "Št", "Pi", "So")

private fun headingName(b: Float) = HEADINGS[(((b % 360f + 360f) % 360f + 22.5f) / 45f).toInt() % 8]

/**
 * Domovská obrazovka pre 1 DIN pásový displej (napr. 1280×320): všetko v jednom rade –
 * dlaždice (2 stĺpce × 4) | mapa | hudba | hodiny + palubný počítač.
 */
@Composable
fun HomeScreen(vm: LauncherViewModel, onImportMap: () -> Unit) {
    val now by rememberNow()
    val gps by vm.speed.state.collectAsState()
    // čítanie `now` zaručí prepočet každú sekundu
    val hasFix = now > 0 && gps.fixElapsedMs > 0 && SystemClock.elapsedRealtime() - gps.fixElapsedMs < 5000

    BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp)) {
        // veľkosť dlaždíc podľa výšky pásu (4 riadky)
        val tile = ((maxHeight - GAP * 3) / 4).coerceIn(40.dp, 64.dp)
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(GAP)) {
            Dock(vm, tile, Modifier.fillMaxHeight())
            MapCard(vm, gps, hasFix, onImportMap, Modifier.weight(1f).fillMaxHeight())
            MediaCard(vm, Modifier.weight(0.7f).fillMaxHeight())
            InfoCard(vm, now, gps, hasFix, Modifier.weight(0.42f).widthIn(min = 128.dp).fillMaxHeight())
        }
    }
}

private val GAP = 8.dp

// ================================================================ dlaždice (2 stĺpce × 4 riadky)

@Composable
private fun Dock(vm: LauncherViewModel, tile: Dp, modifier: Modifier) {
    val worst = reminderWorst(vm)
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            RailTile(vm, 0, NavBlue, Icons.Rounded.Navigation, tile)
            RailTile(vm, 1, MusicGreen, Icons.Rounded.MusicNote, tile)
            RailTile(vm, 2, PhoneGreen, Icons.Rounded.Phone, tile)
            RailTile(vm, 3, null, null, tile)
        }
        Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            PlainTile(TileGray, Icons.Rounded.Apps, "Aplikácie", tile) { vm.screen = Screen.APPS }
            // Auto: tankovanie, pripomienky, jazdy – bodka = blíži sa termín
            Box {
                PlainTile(TileGray, Icons.Rounded.DirectionsCar, "Auto", tile) { vm.openCar(if (worst != null) 1 else 0) }
                if (worst != null) {
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(3.dp).size(12.dp).clip(CircleShape)
                            .background(severityColor(worst)).border(2.dp, Palette.Bg0, CircleShape)
                    )
                }
            }
            PlainTile(TileGray, Icons.Rounded.Settings, "Nastavenia", tile) { vm.screen = Screen.SETTINGS }
            PlainTile(TileGray, Icons.Rounded.Bedtime, "Spánkový režim", tile) { vm.goSleep() }
        }
    }
}

// ================================================================ hodiny + palubný počítač

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun InfoCard(vm: LauncherViewModel, now: Long, gps: GpsState, hasFix: Boolean, modifier: Modifier) {
    val trip by vm.speed.trip.collectAsState()
    val cal = Calendar.getInstance().apply { timeInMillis = now }
    val h = cal.get(Calendar.HOUR_OF_DAY)
    val m = cal.get(Calendar.MINUTE)
    val time = if (vm.use24h) "%02d:%02d".format(h, m) else "%d:%02d".format(if (h % 12 == 0) 12 else h % 12, m)
    val date = "${DAYS[cal.get(Calendar.DAY_OF_WEEK) - 1]} ${cal.get(Calendar.DAY_OF_MONTH)}.${cal.get(Calendar.MONTH) + 1}."

    Column(modifier.clip(RoundedCornerShape(20.dp)).background(CardBg)) {
        Box(Modifier.fillMaxWidth()) {
            // ťuknutie na hodiny = spánková obrazovka, podržanie = nastavenia
            Column(
                Modifier
                    .fillMaxWidth()
                    .combinedClickable(onClick = { vm.goSleep() }, onLongClick = { vm.screen = Screen.SETTINGS })
                    .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 4.dp),
            ) {
                Text(time, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, lineHeight = 32.sp)
                Text(date, fontSize = 13.sp, color = Palette.TextSecondary, maxLines = 1)
            }
            NotifBell(vm, Modifier.align(Alignment.BottomEnd).padding(end = 6.dp))
        }
        // zvyšok = palubný počítač (ťuk = detail, podržanie = nová jazda)
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .combinedClickable(onClick = { vm.screen = Screen.TRIP }, onLongClick = { vm.resetTrip() })
                .padding(start = 14.dp, end = 10.dp, bottom = 10.dp),
        ) {
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    String.format(SK, "%.1f", trip.distanceM / 1000.0),
                    fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, maxLines = 1,
                )
                Spacer(Modifier.width(4.dp))
                Text("km", fontSize = 13.sp, color = Palette.TextSecondary, modifier = Modifier.padding(bottom = 3.dp))
            }
            Spacer(Modifier.height(4.dp))
            MiniStat("Čas", SpeedRepository.formatDuration(trip.movingMs))
            MiniStat("Ø", "${trip.avgKmh.roundToInt()} km/h")
            val dir = gps.bearing
            val alt = gps.altitude
            MiniStat(
                "Výška",
                (if (alt != null) "${alt.roundToInt()} m" else "– m") + (if (hasFix && dir != null) " · ${headingName(dir)}" else ""),
            )
        }
    }
}

/** Zvonček pri hodinách: upozornenia z mobilu, bodka = neprečítané. */
@Composable
private fun NotifBell(vm: LauncherViewModel, modifier: Modifier) {
    val notifs by PhoneNotifs.items.collectAsState()
    Box(
        modifier.size(40.dp).clip(CircleShape).clickable { vm.openNotifications() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Notifications, "Upozornenia", tint = Palette.TextSecondary, modifier = Modifier.size(22.dp))
        if (notifs.any { it.unread }) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(6.dp).size(11.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary).border(2.dp, CardBg, CircleShape)
            )
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 12.sp, color = Palette.TextMuted, maxLines = 1, modifier = Modifier.widthIn(min = 40.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Dlaždica s aplikáciou – klik spustí, podržanie = výber inej aplikácie. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RailTile(vm: LauncherViewModel, slot: Int, color: Color?, icon: ImageVector?, size: Dp = 58.dp) {
    val app = vm.appFor(slot)
    val shape = RoundedCornerShape(size * 0.3f)
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .then(
                when {
                    color != null -> Modifier.background(color)
                    app == null -> Modifier.border(1.5.dp, Palette.TextMuted, shape)
                    else -> Modifier
                }
            )
            .combinedClickable(onClick = { vm.launchSlot(slot) }, onLongClick = { vm.pickerSlot = slot }),
        contentAlignment = Alignment.Center,
    ) {
        when {
            icon != null -> Icon(icon, vm.slotName(slot), tint = Color.White, modifier = Modifier.size(size * 0.5f))
            app != null -> Image(app.icon, app.label, modifier = Modifier.fillMaxSize())
            else -> Icon(Icons.Rounded.Add, "Pridať", tint = Palette.TextMuted)
        }
    }
}

@Composable
private fun PlainTile(color: Color, icon: ImageVector, desc: String, size: Dp = 58.dp, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(color).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, desc, tint = Color.White, modifier = Modifier.size(size * 0.46f))
    }
}

// ================================================================ mapa

@Composable
private fun MapCard(vm: LauncherViewModel, gps: GpsState, hasFix: Boolean, onImportMap: () -> Unit, modifier: Modifier) {
    val nav by NavInfo.state.collectAsState()
    Box(modifier.clip(RoundedCornerShape(20.dp)).background(MapBg)) {
        when {
            vm.mapImporting -> MapMessage(
                icon = null,
                title = "Nahrávam mapu ${vm.mapImportStep}… ${(vm.mapImportProgress * 100).roundToInt()} %",
                text = "Môže to trvať aj niekoľko minút. Nevypínaj rádio.",
                button = null, onClick = {},
            )
            !vm.mapAvailable -> MapMessage(
                icon = Icons.Rounded.Map,
                title = "Offline mapa nie je nahratá",
                text = "Stiahni mapy Slovenska, Česka a Poľska (.map) z download.mapsforge.org, " +
                    "nahraj ich na USB kľúč a vyber ich tu (aj naraz). Potom fungujú bez internetu.",
                button = "Vybrať mapové súbory", onClick = onImportMap,
            )
            else -> {
                // počas spánku beží iba obrysová mapa – dve mapy naraz si miešali dlaždice (pozri MapOwner)
                if (vm.mapOwner == MapOwner.MAIN) key(vm.mapVersion) {
                    OfflineMap(
                        files = vm.mapFiles,
                        lat = gps.lat,
                        lon = gps.lon,
                        bearing = gps.bearing,
                        hasFix = hasFix,
                        follow = vm.mapFollow,
                        zoom = vm.shownZoom,
                        dark = vm.isMapDark(System.currentTimeMillis() / 60_000L * 60_000L, gps.lat, gps.lon),
                        onUserMove = vm::onMapUserMove,
                        onZoomChanged = vm::onMapZoomChanged,
                        modifier = Modifier.fillMaxSize(),
                        layers = vm.mapLayers,
                        home = vm.home,
                        heading = if (vm.rotateMap) vm.mapHeading else null,
                    )
                }
                // po 15 s bez dotyku sa mapa vráti na polohu
                LaunchedEffect(vm.mapFollow, vm.mapTouchCount) {
                    if (!vm.mapFollow) {
                        delay(15_000)
                        vm.recenterMap()
                    }
                }
                ZoomButtons(vm, Modifier.align(Alignment.BottomEnd).padding(8.dp))
            }
        }

        Column(
            Modifier.align(Alignment.TopStart).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
        // pokyn z navigácie (Google Mapy, Mapy.com, Waze…)
        nav?.let { n ->
            Row(
                Modifier
                    .widthIn(max = 250.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.82f))
                    .clickable { vm.launchSlot(0) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.TurnRight, null, tint = NavBlue, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(n.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (n.text.isNotBlank()) {
                        Text(n.text, fontSize = 12.sp, color = Palette.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        // cesta domov (ak je nastavený domov a poznáme polohu)
        HomeChip(vm, gps)
        }

        // rýchlosť
        SpeedChip(vm, gps, hasFix, Modifier.align(Alignment.BottomStart).padding(8.dp))

        // najbližšia pripomienka (STK, olej…), ak sa blíži
        ReminderChip(vm, Modifier.align(Alignment.TopEnd).padding(8.dp).widthIn(max = 180.dp))
    }
}

/** Najhorší stav pripomienok (null = nič sa neblíži). */
@Composable
private fun reminderWorst(vm: LauncherViewModel): Severity? {
    val list by vm.car.reminders.collectAsState()
    val trip by vm.speed.trip.collectAsState()
    val now = System.currentTimeMillis()
    return list.map { CarDataRepository.status(it, now, trip.totalM / 1000.0).severity }
        .filter { it != Severity.OK }
        .maxByOrNull { it.ordinal }
}

/** „Domov · 12 km · cca 15 min“ so šípkou smeru; ťuknutie spustí navigáciu domov. */
@Composable
private fun HomeChip(vm: LauncherViewModel, gps: GpsState) {
    val lat = gps.lat ?: return
    val lon = gps.lon ?: return
    val est = vm.homeEstimate(lat, lon) ?: return
    if (est.airKm < 0.15) return // si doma
    val km = if (est.roadKm < 10) String.format(java.util.Locale.forLanguageTag("sk-SK"), "%.1f", est.roadKm)
    else est.roadKm.roundToInt().toString()
    val time = if (est.minutes < 60) "${est.minutes} min" else "${est.minutes / 60} h ${est.minutes % 60} min"
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.82f))
            .clickable { vm.navigateHome() }
            .padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(HomeGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Home, null, tint = Color.White, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text("$time · $km km", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        // smer domov vzhľadom na otočenie mapy
        Icon(
            Icons.Rounded.Navigation, "Smer domov", tint = HomeGreen,
            modifier = Modifier.size(18.dp).rotate(est.bearing - vm.mapHeading),
        )
    }
}

private val HomeGreen = Color(0xFF2E9E5B)

/** Jemný svetlý okraj tlačidiel na mape – aby nezanikli na tmavej (čiernej) mape. */
private val MapButtonEdge = Color.White.copy(alpha = 0.28f)

@Composable
private fun ReminderChip(vm: LauncherViewModel, modifier: Modifier) {
    val list by vm.car.reminders.collectAsState()
    val trip by vm.speed.trip.collectAsState()
    val now = System.currentTimeMillis()
    val top = list.map { it to CarDataRepository.status(it, now, trip.totalM / 1000.0) }
        .filter { it.second.severity != Severity.OK }
        .maxByOrNull { it.second.severity.ordinal }
        ?: return
    val (r, st) = top
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.82f))
            .clickable { vm.openCar(1) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(severityColor(st.severity)))
        Spacer(Modifier.width(6.dp))
        Text("${r.name} ${st.text}", fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PositionMarker(bearing: Float?, hasFix: Boolean, modifier: Modifier) {
    val c = if (hasFix) NavBlue else Palette.TextMuted
    Box(modifier.size(52.dp).clip(CircleShape).background(c.copy(alpha = 0.25f)), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(c).border(3.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.Navigation, null, tint = Color.White,
                modifier = Modifier.size(18.dp).rotate(bearing ?: 0f),
            )
        }
    }
}

@Composable
private fun ZoomButtons(vm: LauncherViewModel, modifier: Modifier) {
    // na nízkom displeji vedľa seba (vodorovne), nie pod sebou
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!vm.mapFollow) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(NavBlue).clickable { vm.recenterMap() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.MyLocation, "Na moju polohu", tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
        listOf(Icons.Rounded.Remove to vm::zoomOut, Icons.Rounded.Add to vm::zoomIn).forEach { (icon, action) ->
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.8f))
                    .border(1.dp, MapButtonEdge, CircleShape).clickable { action() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
private fun SpeedChip(vm: LauncherViewModel, gps: GpsState, hasFix: Boolean, modifier: Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.82f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        when {
            !vm.locationGranted -> Text("Povoľ polohu", fontSize = 13.sp, color = Palette.TextSecondary, modifier = Modifier.padding(vertical = 6.dp))
            !hasFix -> Text(
                if (gps.enabled) "Hľadám GPS…" else "GPS vypnuté",
                fontSize = 14.sp, color = Palette.TextSecondary, modifier = Modifier.padding(vertical = 6.dp),
            )
            else -> {
                Text(gps.speedKmh.roundToInt().toString(), fontSize = 28.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
                Spacer(Modifier.width(4.dp))
                Text("km/h", fontSize = 13.sp, color = Palette.TextSecondary, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
private fun MapMessage(icon: ImageVector?, title: String, text: String, button: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(Modifier.size(52.dp).clip(CircleShape).background(NavBlue.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = NavBlue, modifier = Modifier.size(28.dp))
            }
        } else {
            CircularProgressIndicator(color = NavBlue, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(text, fontSize = 12.sp, color = Palette.TextSecondary, lineHeight = 16.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
            if (button != null) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NavBlue, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) { Text(button, fontSize = 14.sp) }
            }
        }
    }
}

// ================================================================ hudba

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MediaCard(vm: LauncherViewModel, modifier: Modifier) {
    val st by vm.media.state.collectAsState()
    val accent = MaterialTheme.colorScheme.primary
    // podržanie karty = diagnostika spojenia s mobilom (Android Addon)
    var diag by remember { mutableStateOf(false) }
    if (diag) PhoneDiagDialog(vm) { diag = false }
    Box(
        modifier.clip(RoundedCornerShape(20.dp)).background(CardBg)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null,
                onClick = {}, onLongClick = { diag = true },
            ),
    ) {
        when {
            // bez prístupu k upozorneniam alebo keď nič nehrá: pripomienka, súhrn mesiaca, „Pustiť hudbu“
            (!vm.mediaAccess && !st.fromPhone) || !st.hasSession -> IdleMediaCard(vm)
            // hudba cez ZLink / Android Auto: iba názov a obrázok, ovláda sa na mobile alebo v ZLinku
            !st.controllable -> PhoneMediaCard(vm, st) { diag = true }
            else -> {
                val pos by produceState(0L, st) {
                    while (true) {
                        value = vm.media.currentPositionMs()
                        delay(500)
                    }
                }
                st.art?.let {
                    Image(it, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.22f))
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(CardBg.copy(alpha = 0.3f), CardBg))))
                }
                Column(Modifier.fillMaxSize().padding(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .combinedClickable(onClick = { vm.openMusic() }, onLongClick = { diag = true }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.06f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            val art = st.art
                            if (art != null) Image(art, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            else Icon(Icons.Rounded.MusicNote, null, tint = accent, modifier = Modifier.size(26.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                st.title.ifBlank { "Neznámy názov" }, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                                maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 18.sp,
                            )
                            Text(
                                listOf(st.artist, st.appLabel).filter { it.isNotBlank() }.joinToString(" · "),
                                fontSize = 12.sp, color = Palette.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    if (st.durationMs > 0) {
                        val f = (pos.toFloat() / st.durationMs).coerceIn(0f, 1f)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(formatMs(pos), fontSize = 11.sp, color = Palette.TextSecondary)
                            Box(
                                Modifier.weight(1f).padding(horizontal = 8.dp).height(3.dp)
                                    .clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.12f))
                            ) {
                                Box(Modifier.fillMaxWidth(f).fillMaxHeight().background(Color.White))
                            }
                            Text(formatMs(st.durationMs), fontSize = 11.sp, color = Palette.TextSecondary)
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RoundButton(Icons.Rounded.SkipPrevious, "Predchádzajúca", 44.dp, Color.White.copy(alpha = 0.08f)) { vm.media.previous() }
                        RoundButton(
                            if (st.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            if (st.isPlaying) "Pauza" else "Prehrať", 52.dp, accent,
                        ) { vm.media.playPause() }
                        RoundButton(Icons.Rounded.SkipNext, "Ďalšia", 44.dp, Color.White.copy(alpha = 0.08f)) { vm.media.next() }
                    }
                }
            }
        }
    }
}

/** Hudba z mobilu bez ovládania (relácia ZLinku): obrázok, názov, interpret. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PhoneMediaCard(vm: LauncherViewModel, st: MediaState, onLongClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    st.art?.let {
        Image(it, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().alpha(0.22f))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(CardBg.copy(alpha = 0.3f), CardBg))))
    }
    Column(
        Modifier.fillMaxSize().combinedClickable(onClick = { vm.openMusic() }, onLongClick = onLongClick).padding(12.dp),
    ) {
        Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center,
            ) {
                val art = st.art
                if (art != null) Image(art, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                else Icon(Icons.Rounded.MusicNote, null, tint = accent, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    st.title.ifBlank { "Hudba z mobilu" }, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 3, overflow = TextOverflow.Ellipsis, lineHeight = 20.sp,
                )
                if (st.artist.isNotBlank()) {
                    Text(st.artist, fontSize = 13.sp, color = Palette.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.PhoneAndroid, null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "Z mobilu" + (st.appLabel.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""),
                fontSize = 12.sp, color = Palette.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Stav spojenia s mobilom (Android Addon) – číta priamo PhoneLink / PhoneHttp (ten istý stav ako prepínač),
 * IP rádia a mobilu, kandidáti, posledná odpoveď, chyby, štart launchera a posledný pád. Obnovuje sa živo.
 */
@Composable
private fun PhoneDiagDialog(vm: LauncherViewModel, onDismiss: () -> Unit) {
    val link = sk.horizon.launcher.media.PhoneLink
    val enabled by link.enabled.collectAsState()
    val http by sk.horizon.launcher.media.PhoneHttp.status.collectAsState()
    val tcp by link.status.collectAsState()
    val manual by link.manualIp.collectAsState()
    val radio = remember(http.scans, http.phoneIp) { sk.horizon.launcher.media.PhoneHttp.radioAddresses() }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val crash = remember { sk.horizon.launcher.CrashLog.readLast(ctx) }
    val started = remember {
        java.text.SimpleDateFormat("d.M. HH:mm:ss", java.util.Locale.ROOT).format(java.util.Date(link.startedAtWall))
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        KeepBarsHidden()
        val lines = buildList {
        add("Prepínač: " + (if (enabled) "zapnutý" else "VYPNUTÝ (Nastavenia → Hudba)"))
        add(
            "PhoneLink: " + when {
                !enabled -> "vypnutý"
                http.running && tcp.running -> "beží"
                else -> "nebeží (http=${http.running}, tcp=${tcp.running}) – strážca ho reštartuje do 3 s"
            } + (if (link.restarts > 0) " · reštartov: ${link.restarts}" else ""),
        )
        add("Stav: " + http.phase.ifBlank { "-" })
        add("IP rádia: " + radio.joinToString().ifEmpty { "žiadna sieť" })
        add("IP mobilu: " + (http.phoneIp?.let { ip -> ip + (http.device.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: "") } ?: "nenájdený") +
            (if (manual.isNotBlank()) " · ručne: $manual" else ""))
        add("Kandidáti: ${http.candidates}" + (http.sources.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""))
        add("Skenov: ${http.scans}")
        add("Posledná odpoveď: " + http.lastOkTime.ifEmpty { "zatiaľ žiadna" })
        if (http.lastResponse.isNotBlank()) add(http.lastResponse)
        val ph = sk.horizon.launcher.media.PhoneHttp
        if (http.outageSince > 0) {
            add("PRÁVE VÝPADOK: ${ph.secs(android.os.SystemClock.elapsedRealtime() - http.outageSince)}")
        }
        add("Výpadky: ${http.outages} · najdlhší: " +
            (if (http.outages > 0) "${ph.secs(http.longestOutageMs)} (${http.longestOutageAt})" else "-"))
        add("Chyby: ${http.errorsInRow} po sebe, ${http.errorsTotal} spolu")
        add("Posledná chyba: " + http.lastError.ifEmpty { "-" })
        add("Intervaly: POLL_NOW_MS=${ph.POLL_NOW_MS}, RETRY_LAST_IP_MS=${ph.RETRY_LAST_IP_MS}, " +
            "LOST_AFTER_MS=${ph.LOST_AFTER_MS}, SCAN_AFTER_MS=${ph.SCAN_AFTER_MS}, " +
            "SCAN_INTERVAL_MS=${ph.SCAN_INTERVAL_MS}, KEEP_TRACK_MS=${ph.KEEP_TRACK_MS}, " +
            "EMPTY_GRACE_MS=${ph.EMPTY_GRACE_MS}, " +
            "/now timeout ${ph.NOW_CONNECT_TIMEOUT_MS}/${ph.NOW_READ_TIMEOUT_MS} ms")
        add("Záznam chýb (čas, typ, trvanie výpadku):")
        if (http.events.isEmpty()) add("  žiadne") else http.events.forEach { add("  $it") }
        add("Záloha (TCP): " + tcp.clients.joinToString().ifEmpty { "nič pripojené" } + (tcp.error?.let { " · $it" } ?: ""))
        add("Launcher spustený: $started" + (http.startedTime.takeIf { it.isNotBlank() }?.let { " · hľadanie od $it" } ?: ""))
        add("")
        add("Posledný pád: " + (crash?.lineSequence()?.take(14)?.joinToString("\n") ?: "žiadny"))
        }
        StripDialogContent {
            Column(
                Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.94f).clip(RoundedCornerShape(20.dp))
                    .background(Palette.Dialog).padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Spojenie s mobilom", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.weight(1f))
                    TextButton(onClick = { vm.copyMediaDiagnostics() }) { Text("Kopírovať všetko", fontSize = 15.sp) }
                    TextButton(onClick = onDismiss) { Text("Zavrieť", fontSize = 15.sp, color = Palette.TextSecondary) }
                }
                Text(
                    lines.joinToString("\n"), fontSize = 13.sp, lineHeight = 18.sp,
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}

/**
 * Karta hudby, keď nič nehrá: namiesto prázdneho miesta ukáže najbližšiu pripomienku, súhrn mesiaca
 * a tlačidlo na pustenie hudby (pokračuje posledný prehrávač).
 */
@Composable
private fun IdleMediaCard(vm: LauncherViewModel) {
    val accent = MaterialTheme.colorScheme.primary
    val reminders by vm.car.reminders.collectAsState()
    val fuel by vm.car.fuel.collectAsState()
    val trip by vm.speed.trip.collectAsState()
    val now = System.currentTimeMillis()
    val totalKm = trip.totalM / 1000.0
    // najbližšia pripomienka: najhorší stav, potom najskorší termín
    val next = reminders
        .map { it to CarDataRepository.status(it, now, totalKm) }
        .sortedWith(
            compareByDescending<Pair<Reminder, ReminderStatus>> { it.second.severity.ordinal }
                .thenBy { if (it.first.kind == ReminderKind.DATE) it.first.dueDateMs else Long.MAX_VALUE }
        )
        .firstOrNull()
    val monthKm = remember(trip.startWall, (trip.distanceM / 100).toInt()) { vm.monthKm() }
    val monthCost = remember(fuel) { CarDataRepository.fuelStats(fuel, now).monthCost }
    val skl = java.util.Locale.forLanguageTag("sk-SK")

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // hudba
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.MusicNote, null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(8.dp))
            if (vm.mediaAccess) {
                Text("Nič nehrá", fontSize = 14.sp, color = Palette.TextSecondary, maxLines = 1, modifier = Modifier.weight(1f))
            } else {
                Text(
                    "Povoľ prístup k upozorneniam ›", fontSize = 12.sp, color = accent, maxLines = 2, lineHeight = 14.sp,
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).clickable { vm.openNotificationAccess() },
                )
            }
            Spacer(Modifier.width(6.dp))
            Row(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent)
                    .clickable { vm.playMusic() }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(2.dp))
                Text("Pustiť", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.weight(1f))

        // najbližšia pripomienka
        IdleRow(label = "Najbližšie", onClick = { vm.openCar(1) }) {
            if (next == null) {
                Text("Pridaj STK, olej…", fontSize = 14.sp, color = Palette.TextSecondary, maxLines = 1)
            } else {
                Box(Modifier.size(8.dp).clip(CircleShape).background(severityColor(next.second.severity)))
                Spacer(Modifier.width(6.dp))
                Text(
                    "${next.first.name} ${next.second.text}",
                    fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        // tento mesiac
        IdleRow(label = "Tento mesiac", onClick = { vm.openCar(3) }) {
            Text("${monthKm.roundToInt()} km", fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            if (monthCost > 0) {
                Text(
                    " · ${String.format(skl, "%.0f", monthCost)} € palivo",
                    fontSize = 14.sp, color = Palette.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun IdleRow(label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(label, fontSize = 11.sp, color = Palette.TextMuted, lineHeight = 13.sp)
        Row(verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

@Composable
private fun RoundButton(icon: ImageVector, desc: String, size: Dp, bg: Color, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(CircleShape).background(bg).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, desc, tint = Color.White, modifier = Modifier.size(size * 0.52f))
    }
}

