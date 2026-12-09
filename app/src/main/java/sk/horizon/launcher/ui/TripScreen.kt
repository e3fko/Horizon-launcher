package sk.horizon.launcher.ui

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import sk.horizon.launcher.LauncherViewModel
import sk.horizon.launcher.Screen
import sk.horizon.launcher.location.SpeedRepository
import sk.horizon.launcher.ui.theme.Palette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val SK_LOCALE = Locale.forLanguageTag("sk-SK")
private val TileBg = Color(0xFF16181D)
private val DIRS = listOf("S", "SV", "V", "JV", "J", "JZ", "Z", "SZ")

private fun km(m: Double) = String.format(SK_LOCALE, "%.1f km", m / 1000.0)
private fun kmBig(m: Double) = String.format(SK_LOCALE, "%,.0f km", m / 1000.0)

/** Celá obrazovka palubného počítača. */
@Composable
fun TripScreen(vm: LauncherViewModel) {
    val now by rememberNow()
    val gps by vm.speed.state.collectAsState()
    val trip by vm.speed.trip.collectAsState()
    val accent = MaterialTheme.colorScheme.primary
    val hasFix = gps.fixElapsedMs > 0 && SystemClock.elapsedRealtime() - gps.fixElapsedMs < 5000
    val timeFmt = SimpleDateFormat("HH:mm", SK_LOCALE)

    // všetky údaje ako jednotné dlaždice – na širokom nízkom displeji ich je viac vedľa seba
    val b = gps.bearing
    val tiles: List<TileData> = listOf(
        TileData("Vzdialenosť", km(trip.distanceM), big = true),
        TileData("Čas jazdy", SpeedRepository.formatDuration(trip.movingMs)),
        TileData("Celkový čas", SpeedRepository.formatDuration(trip.totalMs(now))),
        TileData("Státie", SpeedRepository.formatDuration(trip.stoppedMs(now))),
        TileData("Priemer v pohybe", "${trip.avgKmh.roundToInt()} km/h"),
        TileData("Priemer celkovo", "${trip.avgTotalKmh(now).roundToInt()} km/h"),
        TileData("Max. rýchlosť", "${trip.maxKmh.roundToInt()} km/h"),
        TileData("Začiatok jazdy", if (trip.startWall > 0) timeFmt.format(Date(trip.startWall)) else "–"),
        TileData("Nadmorská výška", gps.altitude?.let { "${it.roundToInt()} m" } ?: "–"),
        TileData("Stúpanie ↑", "${trip.ascentM.roundToInt()} m"),
        TileData("Klesanie ↓", "${trip.descentM.roundToInt()} m"),
        TileData("Smer jazdy", if (b != null) "${DIRS[((b + 22.5f) / 45f).toInt() % 8]} · ${b.roundToInt()}°" else "–"),
        TileData("Satelity", "${gps.satsUsed} / ${gps.satsVisible}", sub = "použité / viditeľné"),
        TileData("Presnosť GPS", gps.accuracyM?.let { "± ${it.roundToInt()} m" } ?: "–"),
        TileData("0–100 posledné", SpeedRepository.formatSeconds(trip.last0100Ms), sub = "rozbeh zo stoja"),
        TileData("0–100 najlepšie", SpeedRepository.formatSeconds(trip.best0100Ms)),
        TileData("Od tankovania", km(trip.refuelM), sub = "podrž = vynulovať", onLongClick = { vm.resetRefuel() }),
        TileData("Celkovo najazdené", kmBig(trip.totalM), sub = "od inštalácie"),
        TileData(
            "Poloha",
            if (gps.lat != null && gps.lon != null) String.format(Locale.US, "%.5f, %.5f", gps.lat, gps.lon) else "–",
            weight = 2f,
        ),
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg0.copy(alpha = 0.98f))
            .blockTouches()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        // ---------- hlavička ----------
        ScreenHeader("Palubný počítač", onBack = { vm.screen = Screen.HOME }) {
            Spacer(Modifier.width(16.dp))
            Row(
                Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionChip(Icons.Rounded.RestartAlt, "Nová jazda") { vm.resetTrip() }
                ActionChip(Icons.Rounded.LocalGasStation, "Natankoval som") { vm.resetRefuel() }
                ActionChip(Icons.Rounded.Timer, "Vymazať 0–100") { vm.reset0100() }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                if (hasFix) gps.speedKmh.roundToInt().toString() else "--",
                fontSize = 30.sp, fontWeight = FontWeight.Bold, color = accent,
            )
            Spacer(Modifier.width(4.dp))
            Text("km/h", fontSize = 14.sp, color = Palette.TextSecondary)
        }
        Spacer(Modifier.height(6.dp))

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val cols = (maxWidth / 150.dp).toInt().coerceIn(3, 10)
            // rozdelenie do riadkov s ohľadom na šírku dlaždíc (weight)
            val rows = mutableListOf<MutableList<TileData>>()
            var used = 0f
            tiles.forEach { t ->
                if (rows.isEmpty() || used + t.weight > cols) {
                    rows += mutableListOf<TileData>()
                    used = 0f
                }
                rows.last() += t
                used += t.weight
            }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                rows.forEach { row ->
                    TileRow {
                        row.forEach { Tile(it.label, it.value, it.sub, it.big, it.weight, it.onLongClick) }
                        val rest = cols - row.sumOf { it.weight.toDouble() }.toFloat()
                        if (rest > 0.01f) Spacer(Modifier.weight(rest))
                    }
                }
                Text(
                    "Údaje sa počítajú z GPS rádia. Spotreba, otáčky a teplota motora by potrebovali OBD adaptér.",
                    fontSize = 12.sp, color = Palette.TextMuted,
                )
            }
        }
    }
}

private class TileData(
    val label: String,
    val value: String,
    val sub: String? = null,
    val big: Boolean = false,
    val weight: Float = 1f,
    val onLongClick: (() -> Unit)? = null,
)

@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun RowScope.Tile(
    label: String,
    value: String,
    sub: String? = null,
    big: Boolean = false,
    weight: Float = 1f,
    onLongClick: (() -> Unit)? = null,
) {
    Column(
        Modifier
            .weight(weight)
            .height(70.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(TileBg)
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(onClick = {}, onLongClick = onLongClick)
                } else Modifier
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label, fontSize = 12.sp, color = Palette.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.weight(1f))
        Text(
            value,
            fontSize = if (big) 22.sp else 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (big) MaterialTheme.colorScheme.primary else Color.White,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        if (sub != null) Text(sub, fontSize = 11.sp, color = Palette.TextMuted, maxLines = 1)
    }
}

@Composable
private fun ActionChip(icon: ImageVector, text: String, onClick: () -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.15f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 14.sp, maxLines = 1)
    }
}
