package sk.horizon.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import sk.horizon.launcher.KeepBarsHidden
import sk.horizon.launcher.LauncherViewModel
import sk.horizon.launcher.Screen
import sk.horizon.launcher.data.AppInfo
import sk.horizon.launcher.ui.theme.Palette

/** Zásuvka so všetkými aplikáciami. Dlhé podržanie = detail aplikácie. */
@Composable
fun AppDrawer(vm: LauncherViewModel) {
    var query by remember { mutableStateOf("") }
    val list = remember(vm.apps, query) {
        if (query.isBlank()) vm.apps else vm.apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg0.copy(alpha = 0.97f))
            .blockTouches()
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        ScreenHeader("Aplikácie", onBack = { vm.screen = Screen.HOME }) {
            Spacer(Modifier.width(16.dp))
            Text(
                "${list.size} · podrž = detail",
                fontSize = 12.sp, color = Palette.TextMuted, maxLines = 1,
            )
            Spacer(Modifier.width(16.dp))
            SearchField(query, { query = it }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        // 1 DIN: nízky a široký displej -> aplikácie sa posúvajú do strán
        LazyHorizontalGrid(
            rows = GridCells.Adaptive(94.dp),
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(list, key = { it.key }) { app ->
                AppTile(app, onClick = { vm.launch(app) }, onLongClick = { vm.openAppInfo(app) }, iconSize = 50.dp, width = 104.dp)
            }
        }
    }
}

/** Výber aplikácie pre slot v docku. */
@Composable
fun AppPickerDialog(
    title: String,
    apps: List<AppInfo>,
    selectedKey: String?,
    onPick: (AppInfo) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val list = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query.trim(), ignoreCase = true) }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        KeepBarsHidden()
        Column(
            Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(20.dp))
                .background(Palette.Dialog)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            // 1 DIN: názov, hľadanie a tlačidlá v jednom riadku
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, lineHeight = 19.sp,
                    modifier = Modifier.widthIn(max = 260.dp),
                )
                Spacer(Modifier.width(10.dp))
                SearchField(query, { query = it }, Modifier.weight(1f))
                TextButton(onClick = onClear) {
                    Text("Vyprázdniť", color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Zavrieť") }
            }
            Spacer(Modifier.height(4.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                LazyHorizontalGrid(
                    rows = GridCells.Adaptive(90.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(list, key = { it.key }) { app ->
                        AppTile(app, onClick = { onPick(app) }, selected = app.key == selectedKey, iconSize = 46.dp, width = 100.dp)
                    }
                }
            }
        }
    }
}
