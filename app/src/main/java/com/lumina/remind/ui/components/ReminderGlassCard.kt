package com.lumina.remind.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.remind.data.RecurrenceCalculator
import com.lumina.remind.data.RecurrenceType
import com.lumina.remind.data.ReminderCategory
import com.lumina.remind.data.ReminderEntity
import com.lumina.remind.ui.theme.LuminaColors
import com.lumina.remind.ui.theme.accentColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun ReminderCategory.icon(): ImageVector = when (this) {
    ReminderCategory.BILL -> Icons.Rounded.ReceiptLong
    ReminderCategory.BIRTHDAY -> Icons.Rounded.Cake
    ReminderCategory.ANNIVERSARY -> Icons.Rounded.Favorite
    ReminderCategory.TASK -> Icons.Rounded.TaskAlt
    ReminderCategory.FUTURE_ACTIVITY -> Icons.Rounded.RocketLaunch
}

private val dateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d • h:mm a")

@Composable
fun ReminderGlassCard(
    reminder: ReminderEntity,
    onActionClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var expanded by remember { mutableStateOf(false) }

    val accent = reminder.category.accentColor()
    val daysUntil = RecurrenceCalculator.daysUntil(reminder.dueDateMillis)
    val isOverdue = !reminder.isCompleted && daysUntil < 0
    val countdownText = RecurrenceCalculator.formatCountdown(reminder.dueDateMillis)
    val formattedDate = remember(reminder.dueDateMillis) {
        Instant.ofEpochMilli(reminder.dueDateMillis)
            .atZone(ZoneId.systemDefault())
            .format(dateFormatter)
    }
    val milestone = remember(reminder.milestoneYear, reminder.dueDateMillis) {
        RecurrenceCalculator.milestoneCount(reminder.milestoneYear, reminder.dueDateMillis)
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(24.dp),
        accentGlow = if (isOverdue) LuminaColors.OverdueRed else accent,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Glowing category orb
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.35f),
                                    accent.copy(alpha = 0.10f)
                                )
                            )
                        )
                        .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = reminder.category.icon(),
                        contentDescription = reminder.category.displayName,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = reminder.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (reminder.isCompleted) LuminaColors.TextMuted else LuminaColors.TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = LuminaColors.TextSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Countdown / Status Pill
                val pillColor = when {
                    reminder.isCompleted -> LuminaColors.BillEmerald
                    isOverdue -> LuminaColors.OverdueRed
                    daysUntil == 0L -> LuminaColors.TaskCyan
                    else -> accent
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(pillColor.copy(alpha = 0.18f))
                        .border(1.dp, pillColor.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (reminder.isCompleted) "Done" else countdownText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = pillColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Context Metadata Row + 1-Tap Action Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Bill amount badge
                    if (reminder.category == ReminderCategory.BILL && reminder.amount != null) {
                        MetaBadge(
                            text = "${reminder.currencySymbol}${String.format("%.2f", reminder.amount)}",
                            color = LuminaColors.BillAmber
                        )
                    }

                    // Recurrence badge
                    if (reminder.recurrence != RecurrenceType.NONE) {
                        MetaBadge(
                            text = reminder.recurrence.badgeText,
                            color = accent,
                            icon = Icons.Rounded.Repeat
                        )
                    }

                    // Milestone badge for Birthday/Anniversary
                    if (milestone != null) {
                        val milestoneLabel = if (reminder.category == ReminderCategory.BIRTHDAY) {
                            "Turns $milestone"
                        } else {
                            "${milestone}y"
                        }
                        MetaBadge(
                            text = milestoneLabel,
                            color = accent,
                            icon = Icons.Rounded.AutoAwesome
                        )
                    }

                    // AutoPay badge
                    if (reminder.category == ReminderCategory.BILL && reminder.isAutoPay) {
                        MetaBadge(
                            text = "Auto-Pay",
                            color = LuminaColors.BillEmerald
                        )
                    }
                }

                if (!reminder.isCompleted) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.30f),
                                        accent.copy(alpha = 0.16f)
                                    )
                                )
                            )
                            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onActionClick()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = LuminaColors.TextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = reminder.category.actionVerb,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LuminaColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // Expandable details & quick actions
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x1FFFFFFF))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (reminder.notes.isNotBlank()) {
                        Text(
                            text = reminder.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LuminaColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = LuminaColors.TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formatLeadTime(reminder.leadMinutes),
                                fontSize = 12.sp,
                                color = LuminaColors.TextMuted
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassChip(
                                selected = false,
                                onClick = onEditClick,
                                accentColor = LuminaColors.TaskCyan
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit",
                                        tint = LuminaColors.TextPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit", fontSize = 12.sp, color = LuminaColors.TextPrimary)
                                }
                            }
                            GlassChip(
                                selected = false,
                                onClick = onDeleteClick,
                                accentColor = LuminaColors.OverdueRed
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = LuminaColors.OverdueRed,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Delete", fontSize = 12.sp, color = LuminaColors.OverdueRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaBadge(
    text: String,
    color: Color,
    icon: ImageVector? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

fun formatLeadTime(leadMinutes: Int): String = when (leadMinutes) {
    0 -> "Alert at exact time"
    60 -> "Alert 1 hour before"
    1440 -> "Alert 1 day before"
    4320 -> "Alert 3 days before"
    10080 -> "Alert 1 week before"
    else -> "Alert ${leadMinutes}m before"
}
