package com.kure.tune.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

// Satu kontrol sortir untuk tab Playlists dan layar koleksi.
// Seluruh badan chip bisa ditekan untuk membuka panel (dulu hanya teksnya, jadi
// harus dibidik), dan arah urut dipilih di dalam panel, bukan lewat tombol kecil
// terpisah di ujung chip.
@Composable
fun SortChip(
    label: String,
    ascending: Boolean,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDirection: (Boolean) -> Unit,
    optionEnabled: (Int) -> Boolean = { true },
) {
    var open by remember { mutableStateOf(false) }
    var chipHeight by remember { mutableStateOf(0) }

    Box {
        Row(
            Modifier
                .onGloballyPositioned { chipHeight = it.size.height }
                .clip(RoundedCornerShape(50))
                .background(Palette.Card.copy(alpha = 0.92f))
                .border(1.dp, Palette.Edge, RoundedCornerShape(50))
                .clickable { open = true }
                .padding(start = 14.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Sort by · $label", color = Palette.Ink, fontSize = 12.sp, fontFamily = Type.Ui)
            Spacer(Modifier.width(8.dp))
            // Panahnya cuma penanda arah sekarang, ikut terbuka kalau chip ditekan.
            SortArrowGlyph(Palette.Accent, ascending, size = 14.dp)
        }

        if (open) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(0, chipHeight + 6),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    Modifier
                        .width(240.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Palette.CardHigh)
                        .border(1.dp, Palette.Edge, RoundedCornerShape(14.dp))
                        .padding(vertical = 6.dp),
                ) {
                    MenuRow("Ascending", checked = ascending) {
                        onDirection(true)
                        open = false
                    }
                    MenuRow("Descending", checked = !ascending) {
                        onDirection(false)
                        open = false
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Palette.Hair))
                    options.forEachIndexed { index, text ->
                        val enabled = optionEnabled(index)
                        MenuRow(text, checked = enabled && index == selectedIndex, enabled = enabled) {
                            onSelect(index)
                            open = false
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(text: String, checked: Boolean, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text,
            color = when {
                !enabled -> Palette.InkDim.copy(alpha = 0.5f)
                checked -> Palette.Accent
                else -> Palette.Ink
            },
            fontSize = 13.sp,
            fontFamily = Type.Ui,
        )
        if (checked) {
            Spacer(Modifier.weight(1f))
            CheckGlyph(Palette.Accent, size = 14.dp)
        }
    }
}
