package com.personal.peritafield.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.personal.peritafield.ui.theme.PFColors

enum class PFTone(val fg: Color, val bg: Color) {
    Success(PFColors.Success, PFColors.SuccessBg),
    Warning(PFColors.Warning, PFColors.WarningBg),
    Info(PFColors.Info, PFColors.InfoBg),
    Danger(PFColors.Danger, PFColors.DangerBg),
    Neutral(PFColors.InkMuted, PFColors.SurfaceMuted),
}

/** Etiqueta redondeada: "Abierto", "Sincronizado", "Error"... */
@Composable
fun PFChip(text: String, tone: PFTone, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier = modifier
            .background(tone.bg, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = tone.fg, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, color = tone.fg, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
    }
}