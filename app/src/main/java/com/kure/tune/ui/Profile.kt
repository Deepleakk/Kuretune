package com.kure.tune.ui

import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

// Tombol profil dipakai di dua tempat: masthead beranda dan kepala layar user.
// Ikonnya sama dan sama-sama membuka panel yang sama.
@Composable
fun ProfileButton(iconSize: Dp = 22.dp) {
    var open by remember { mutableStateOf(false) }
    var buttonSize by remember { mutableStateOf(0) }

    Box {
        Box(
            Modifier
                .size(44.dp)
                .onGloballyPositioned { buttonSize = it.size.height }
                .clip(CircleShape)
                .background(Palette.Card)
                .border(1.dp, Palette.Edge, CircleShape)
                .clickable { open = true },
            contentAlignment = Alignment.Center,
        ) {
            UserGlyph(Palette.Ink, size = iconSize)
        }

        if (open) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(0, buttonSize + 8),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                ProfilePanel()
            }
        }
    }
}

// Baris profil paling atas sengaja lebih besar dari baris lainnya.
@Composable
private fun ProfilePanel() {
    val context = LocalContext.current

    Column(
        Modifier
            .width(252.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Palette.CardHigh)
            .border(1.dp, Palette.Edge, RoundedCornerShape(18.dp)),
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Palette.Accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                UserGlyph(Palette.Accent, size = 26.dp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "azén",
                    color = Palette.Ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = Type.Display,
                )
                Text("Not signed in", color = Palette.InkDim, fontSize = 11.sp, fontFamily = Type.Ui)
            }
        }

        Line()
        PanelRow("Settings") { SettingsGlyph(Palette.InkDim, size = 18.dp) }
        Line()
        PanelRow("History") { HistoryGlyph(Palette.InkDim, size = 18.dp) }
        Line()
        PanelRow(
            label = "Updates",
            // Versi ditaruh di kanan tulisan Updates, bukan di baris terpisah.
            trailing = {
                Text(
                    "release ${appVersion(context)} • build ${appBuild(context)}",
                    color = Palette.InkDim,
                    fontSize = 10.sp,
                    fontFamily = Type.Ui,
                )
            },
        ) { UpdatesGlyph(Palette.InkDim, size = 18.dp) }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun PanelRow(
    label: String,
    trailing: (@Composable () -> Unit)? = null,
    glyph: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        glyph()
        Spacer(Modifier.width(12.dp))
        Text(label, color = Palette.Ink, fontSize = 13.sp, fontFamily = Type.Ui)
        if (trailing != null) {
            Spacer(Modifier.weight(1f))
            trailing()
        }
    }
}

@Composable
private fun Line() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
}

private fun appVersion(context: Context): String = runCatching {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "-"
}.getOrDefault("-")

@Suppress("DEPRECATION")
private fun appBuild(context: Context): String = runCatching {
    val info = context.packageManager.getPackageInfo(context.packageName, 0)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()
}.getOrDefault(0L).toString()
