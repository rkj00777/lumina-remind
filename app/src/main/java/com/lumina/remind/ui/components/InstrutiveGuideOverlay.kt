package com.lumina.remind.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.remind.ui.theme.LuminaColors

@Composable
fun InstrutiveGuideOverlay(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xB8060812))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            shape = RoundedCornerShape(28.dp),
            strong = true,
            accentGlow = LuminaColors.FutureViolet,
            contentPadding = PaddingValues(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Welcome to Lumina",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "A living horizon for bills, celebrations, and future plans — without cluttered calendar grids.",
                    style = MaterialTheme.typography.bodyMedium
                )

                GuideRow(
                    icon = Icons.Rounded.ReceiptLong,
                    color = LuminaColors.BillAmber,
                    title = "Auto-Advancing Bills",
                    subtitle = "Tap \"Mark Paid\" on any recurring bill or birthday. Lumina logs it and automatically schedules the next cycle."
                )

                GuideRow(
                    icon = Icons.Rounded.Bolt,
                    color = LuminaColors.TaskCyan,
                    title = "2-Second Quick Add",
                    subtitle = "Tap the glowing + orb. Pick a category chip and a 1-tap date preset like Tomorrow or +1 Month."
                )

                GuideRow(
                    icon = Icons.Rounded.AutoAwesome,
                    color = LuminaColors.FutureViolet,
                    title = "Tap Any Card to Expand",
                    subtitle = "Reveal notes, lead-time alerts, and quick Edit or Delete controls with smooth spring motion."
                )

                Spacer(modifier = Modifier.height(4.dp))

                GlassChip(
                    selected = true,
                    onClick = onDismiss,
                    accentColor = LuminaColors.TaskCyan,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Got it — Let's go",
                        fontWeight = FontWeight.SemiBold,
                        color = LuminaColors.TextPrimary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideRow(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = LuminaColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = LuminaColors.TextSecondary
            )
        }
    }
}
