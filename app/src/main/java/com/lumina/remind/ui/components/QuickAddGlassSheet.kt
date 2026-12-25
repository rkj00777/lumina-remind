package com.lumina.remind.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.lumina.remind.data.RecurrenceType
import com.lumina.remind.data.ReminderCategory
import com.lumina.remind.data.ReminderEntity
import com.lumina.remind.ui.theme.LuminaColors
import com.lumina.remind.ui.theme.accentColor
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val chipDateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
private val chipTimeFormatter = DateTimeFormatter.ofPattern("h:mm a")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddGlassSheet(
    editingReminder: ReminderEntity?,
    onDismiss: () -> Unit,
    onSave: (
        editingId: Long?,
        title: String,
        category: ReminderCategory,
        dueDateMillis: Long,
        recurrence: RecurrenceType,
        amount: Double?,
        currencySymbol: String,
        isAutoPay: Boolean,
        leadMinutes: Int,
        milestoneYear: Int?,
        notes: String
    ) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var category by remember(editingReminder) {
        mutableStateOf(editingReminder?.category ?: ReminderCategory.BILL)
    }
    var title by remember(editingReminder) {
        mutableStateOf(editingReminder?.title ?: "")
    }
    var amountText by remember(editingReminder) {
        mutableStateOf(editingReminder?.amount?.toString() ?: "")
    }
    var currencySymbol by remember(editingReminder) {
        mutableStateOf(editingReminder?.currencySymbol ?: "$")
    }
    var isAutoPay by remember(editingReminder) {
        mutableStateOf(editingReminder?.isAutoPay ?: false)
    }
    var recurrence by remember(editingReminder) {
        mutableStateOf(editingReminder?.recurrence ?: RecurrenceType.MONTHLY)
    }
    var milestoneYearText by remember(editingReminder) {
        mutableStateOf(editingReminder?.milestoneYear?.toString() ?: "")
    }
    var leadMinutes by remember(editingReminder) {
        mutableIntStateOf(editingReminder?.leadMinutes ?: 60)
    }
    var notes by remember(editingReminder) {
        mutableStateOf(editingReminder?.notes ?: "")
    }

    val initialZdt = remember(editingReminder) {
        if (editingReminder != null) {
            Instant.ofEpochMilli(editingReminder.dueDateMillis).atZone(ZoneId.systemDefault())
        } else {
            ZonedDateTime.now().plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0)
        }
    }
    var dueMillis by remember(editingReminder) {
        mutableLongStateOf(initialZdt.toInstant().toEpochMilli())
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val accent by animateColorAsState(targetValue = category.accentColor(), label = "sheet_accent")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E1326),
        contentColor = LuminaColors.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x4DFFFFFF))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (editingReminder == null) "New Reminder" else "Edit Reminder",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = category.displayName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accent
                )
            }

            // 1-Tap Category Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReminderCategory.entries.forEach { cat ->
                    val catAccent = cat.accentColor()
                    GlassChip(
                        selected = category == cat,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            category = cat
                            if (editingReminder == null) {
                                recurrence = when (cat) {
                                    ReminderCategory.BILL -> RecurrenceType.MONTHLY
                                    ReminderCategory.BIRTHDAY, ReminderCategory.ANNIVERSARY -> RecurrenceType.YEARLY
                                    ReminderCategory.TASK, ReminderCategory.FUTURE_ACTIVITY -> RecurrenceType.NONE
                                }
                                if (cat == ReminderCategory.FUTURE_ACTIVITY) {
                                    dueMillis = ZonedDateTime.now().plusDays(14)
                                        .withHour(10).withMinute(0).withSecond(0).withNano(0)
                                        .toInstant().toEpochMilli()
                                    leadMinutes = 1440
                                }
                            }
                        },
                        accentColor = catAccent
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = cat.icon(),
                                contentDescription = null,
                                tint = if (category == cat) catAccent else LuminaColors.TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = cat.shortLabel,
                                fontSize = 13.sp,
                                fontWeight = if (category == cat) FontWeight.SemiBold else FontWeight.Normal,
                                color = LuminaColors.TextPrimary
                            )
                        }
                    }
                }
            }

            Text(
                text = category.helperHint,
                fontSize = 12.sp,
                color = LuminaColors.TextMuted
            )

            // Title input
            val titlePlaceholder = when (category) {
                ReminderCategory.BILL -> "e.g., Internet, Rent, Electricity..."
                ReminderCategory.BIRTHDAY -> "e.g., Alex's Birthday"
                ReminderCategory.ANNIVERSARY -> "e.g., Wedding Anniversary"
                ReminderCategory.TASK -> "e.g., Call dentist, Submit form"
                ReminderCategory.FUTURE_ACTIVITY -> "e.g., Passport renewal, Flight check-in"
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                placeholder = { Text(titlePlaceholder, color = LuminaColors.TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = glassFieldColors(accent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Bill-specific section
            AnimatedVisibility(
                visible = category == ReminderCategory.BILL,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { input ->
                                if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    amountText = input
                                }
                            },
                            label = { Text("Amount") },
                            placeholder = { Text("0.00", color = LuminaColors.TextMuted) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = glassFieldColors(accent),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("$", "₹", "€", "£").forEach { sym ->
                                GlassChip(
                                    selected = currencySymbol == sym,
                                    onClick = { currencySymbol = sym },
                                    accentColor = accent
                                ) {
                                    Text(
                                        text = sym,
                                        fontWeight = FontWeight.Bold,
                                        color = LuminaColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x14FFFFFF))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Column {
                            Text("Auto-Pay Enabled", fontSize = 14.sp, color = LuminaColors.TextPrimary)
                            Text("Shows Auto-Pay badge on card", fontSize = 11.sp, color = LuminaColors.TextMuted)
                        }
                        Switch(
                            checked = isAutoPay,
                            onCheckedChange = { isAutoPay = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = LuminaColors.BillEmerald.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }

            // Birthday / Anniversary milestone year
            AnimatedVisibility(
                visible = category == ReminderCategory.BIRTHDAY || category == ReminderCategory.ANNIVERSARY,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                OutlinedTextField(
                    value = milestoneYearText,
                    onValueChange = { if (it.length <= 4 && it.all { ch -> ch.isDigit() }) milestoneYearText = it },
                    label = {
                        Text(if (category == ReminderCategory.BIRTHDAY) "Birth Year (optional)" else "Start Year (optional)")
                    },
                    placeholder = { Text("e.g., 1995", color = LuminaColors.TextMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = glassFieldColors(accent),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Date & Time Presets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("When", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = LuminaColors.TextSecondary)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DatePresetChip("Today") {
                        dueMillis = applyDatePreset(dueMillis, LocalDate.now())
                    }
                    DatePresetChip("Tomorrow") {
                        dueMillis = applyDatePreset(dueMillis, LocalDate.now().plusDays(1))
                    }
                    DatePresetChip("+7 Days") {
                        dueMillis = applyDatePreset(dueMillis, LocalDate.now().plusDays(7))
                    }
                    DatePresetChip("+1 Month") {
                        dueMillis = applyDatePreset(dueMillis, LocalDate.now().plusMonths(1))
                    }
                }

                val currentZdt = remember(dueMillis) {
                    Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault())
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x18FFFFFF))
                            .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentZdt.format(chipDateFormatter),
                                fontSize = 13.sp,
                                color = LuminaColors.TextPrimary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.9f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x18FFFFFF))
                            .border(1.dp, Color(0x2EFFFFFF), RoundedCornerShape(14.dp))
                            .clickable { showTimePicker = true }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentZdt.format(chipTimeFormatter),
                                fontSize = 13.sp,
                                color = LuminaColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // Recurrence selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Repeat", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = LuminaColors.TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RecurrenceType.entries.forEach { rec ->
                        GlassChip(
                            selected = recurrence == rec,
                            onClick = { recurrence = rec },
                            accentColor = accent
                        ) {
                            Text(
                                text = rec.label,
                                fontSize = 12.sp,
                                color = LuminaColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // Lead time selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Notify Me", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = LuminaColors.TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        0 to "At time",
                        60 to "1h before",
                        1440 to "1d before",
                        4320 to "3d before",
                        10080 to "1w before"
                    )
                    options.forEach { (mins, label) ->
                        GlassChip(
                            selected = leadMinutes == mins,
                            onClick = { leadMinutes = mins },
                            accentColor = accent
                        ) {
                            Text(label, fontSize = 12.sp, color = LuminaColors.TextPrimary)
                        }
                    }
                }
            }

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                placeholder = { Text("Account #, gift idea, location...", color = LuminaColors.TextMuted) },
                maxLines = 3,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = glassFieldColors(accent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Save button
            val canSave = title.isNotBlank()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (canSave) {
                                listOf(accent.copy(alpha = 0.78f), LuminaColors.FutureViolet.copy(alpha = 0.78f))
                            } else {
                                listOf(Color(0x22FFFFFF), Color(0x18FFFFFF))
                            }
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (canSave) Color(0x88FFFFFF) else Color(0x22FFFFFF),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable(enabled = canSave) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave(
                            editingReminder?.id,
                            title,
                            category,
                            dueMillis,
                            recurrence,
                            amountText.toDoubleOrNull(),
                            currencySymbol,
                            isAutoPay,
                            leadMinutes,
                            milestoneYearText.toIntOrNull(),
                            notes
                        )
                        onDismiss()
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (editingReminder == null) "Add to Horizon" else "Save Changes",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (canSave) Color.White else LuminaColors.TextMuted
                )
            }
        }
    }

    if (showDatePicker) {
        val currentLocalDate = Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val initialUtcMillis = currentLocalDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { selectedUtc ->
                        val pickedDate = Instant.ofEpochMilli(selectedUtc).atZone(ZoneOffset.UTC).toLocalDate()
                        dueMillis = applyDatePreset(dueMillis, pickedDate)
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val currentTime = Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault()).toLocalTime()
        val timeState = rememberTimePickerState(
            initialHour = currentTime.hour,
            initialMinute = currentTime.minute
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            GlassCard(
                strong = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TimePicker(state = timeState)
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                        TextButton(onClick = {
                            val zdt = Instant.ofEpochMilli(dueMillis).atZone(ZoneId.systemDefault())
                            dueMillis = zdt.withHour(timeState.hour).withMinute(timeState.minute)
                                .withSecond(0).withNano(0).toInstant().toEpochMilli()
                            showTimePicker = false
                        }) { Text("OK") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DatePresetChip(label: String, onClick: () -> Unit) {
    GlassChip(
        selected = false,
        onClick = onClick,
        accentColor = LuminaColors.TaskCyan
    ) {
        Text(text = label, fontSize = 12.sp, color = LuminaColors.TextPrimary)
    }
}

private fun applyDatePreset(currentMillis: Long, targetDate: LocalDate): Long {
    val zone = ZoneId.systemDefault()
    val currentTime: LocalTime = Instant.ofEpochMilli(currentMillis).atZone(zone).toLocalTime()
    return targetDate.atTime(currentTime).atZone(zone).toInstant().toEpochMilli()
}

@Composable
private fun glassFieldColors(accent: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accent.copy(alpha = 0.85f),
    unfocusedBorderColor = Color(0x33FFFFFF),
    focusedLabelColor = accent,
    unfocusedLabelColor = LuminaColors.TextSecondary,
    focusedTextColor = LuminaColors.TextPrimary,
    unfocusedTextColor = LuminaColors.TextPrimary,
    cursorColor = accent,
    focusedContainerColor = Color(0x14FFFFFF),
    unfocusedContainerColor = Color(0x0DFFFFFF)
)
