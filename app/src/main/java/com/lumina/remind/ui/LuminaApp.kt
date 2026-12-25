package com.lumina.remind.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.remind.data.RecurrenceCalculator
import com.lumina.remind.data.ReminderEntity
import com.lumina.remind.ui.components.AuroraMeshBackground
import com.lumina.remind.ui.components.GlassCard
import com.lumina.remind.ui.components.GlassChip
import com.lumina.remind.ui.components.GlowingOrbFab
import com.lumina.remind.ui.components.InstrutiveGuideOverlay
import com.lumina.remind.ui.components.QuickAddGlassSheet
import com.lumina.remind.ui.components.ReminderGlassCard
import com.lumina.remind.ui.theme.LuminaColors
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LuminaApp(viewModel: LuminaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSheet by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<ReminderEntity?>(null) }
    var searchExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is UiEvent.ShowUndoMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restore(event.previousState)
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AuroraMeshBackground()

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 86.dp)
                )
            },
            floatingActionButton = {
                GlowingOrbFab(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Add Reminder",
                    onClick = {
                        editingReminder = null
                        showSheet = true
                    },
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Column {
                        Text(
                            text = "Lumina",
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            text = if (state.dueTodayCount > 0) {
                                "${state.dueTodayCount} item${if (state.dueTodayCount > 1) "s" else ""} on today's pulse"
                            } else {
                                "Your living horizon"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = LuminaColors.TextSecondary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HeaderIconOrb(
                            icon = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Search",
                            onClick = {
                                searchExpanded = !searchExpanded
                                if (!searchExpanded) viewModel.setSearchQuery("")
                            }
                        )
                        HeaderIconOrb(
                            icon = Icons.Rounded.HelpOutline,
                            contentDescription = "How Lumina works",
                            onClick = { viewModel.setGuideVisible(true) }
                        )
                    }
                }

                // Expandable Glass Search Bar
                AnimatedVisibility(visible = searchExpanded) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("Search bills, birthdays, tasks...", color = LuminaColors.TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminaColors.TaskCyan.copy(alpha = 0.7f),
                            unfocusedBorderColor = Color(0x2EFFFFFF),
                            focusedContainerColor = Color(0x18FFFFFF),
                            unfocusedContainerColor = Color(0x12FFFFFF),
                            focusedTextColor = LuminaColors.TextPrimary,
                            unfocusedTextColor = LuminaColors.TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 12.dp)
                    )
                }

                // Horizon Pulse Summary Deck
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setFilter(HorizonFilter.BILLS) },
                        shape = RoundedCornerShape(22.dp),
                        accentGlow = LuminaColors.BillAmber,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = LuminaColors.BillAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Next Bill",
                                    fontSize = 12.sp,
                                    color = LuminaColors.TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val nextBill = state.nextBill
                            if (nextBill != null) {
                                Text(
                                    text = nextBill.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LuminaColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${RecurrenceCalculator.formatCountdown(nextBill.dueDateMillis)} • ${state.activeBillsCount} due soon",
                                    fontSize = 11.sp,
                                    color = LuminaColors.BillAmber,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = "All paid",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LuminaColors.TextMuted
                                )
                                Text(
                                    text = "No bills due",
                                    fontSize = 11.sp,
                                    color = LuminaColors.TextMuted
                                )
                            }
                        }
                    }

                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setFilter(HorizonFilter.CELEBRATIONS) },
                        shape = RoundedCornerShape(22.dp),
                        accentGlow = LuminaColors.BirthdayRose,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    tint = LuminaColors.BirthdayRose,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Next Moment",
                                    fontSize = 12.sp,
                                    color = LuminaColors.TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val next = state.nextCelebration
                            if (next != null) {
                                Text(
                                    text = next.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LuminaColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = RecurrenceCalculator.formatCountdown(next.dueDateMillis),
                                    fontSize = 11.sp,
                                    color = LuminaColors.BirthdayRose
                                )
                            } else {
                                Text(
                                    text = "None yet",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LuminaColors.TextMuted
                                )
                                Text(
                                    text = "Tap + to add",
                                    fontSize = 11.sp,
                                    color = LuminaColors.TextMuted
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Filter Ribbon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizonFilter.entries.forEach { filter ->
                        GlassChip(
                            selected = state.activeFilter == filter,
                            onClick = { viewModel.setFilter(filter) },
                            accentColor = when (filter) {
                                HorizonFilter.BILLS -> LuminaColors.BillAmber
                                HorizonFilter.CELEBRATIONS -> LuminaColors.BirthdayRose
                                HorizonFilter.COMPLETED -> LuminaColors.BillEmerald
                                else -> LuminaColors.TaskCyan
                            }
                        ) {
                            Text(
                                text = filter.label,
                                fontSize = 13.sp,
                                fontWeight = if (state.activeFilter == filter) FontWeight.SemiBold else FontWeight.Normal,
                                color = LuminaColors.TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Horizon Feed
                AnimatedContent(
                    targetState = state.reminders.isEmpty(),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "feed_empty_transition"
                ) { isEmpty ->
                    if (isEmpty) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassCard(
                                shape = RoundedCornerShape(26.dp),
                                contentPadding = PaddingValues(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = LuminaColors.FutureViolet,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Horizon is clear",
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap the glowing + orb below to add a recurring bill, birthday, anniversary, or future plan.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 4.dp,
                                bottom = 110.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = state.reminders,
                                key = { it.id }
                            ) { reminder ->
                                ReminderGlassCard(
                                    reminder = reminder,
                                    onActionClick = { viewModel.completeOrAdvance(reminder) },
                                    onEditClick = {
                                        editingReminder = reminder
                                        showSheet = true
                                    },
                                    onDeleteClick = { viewModel.deleteReminder(reminder) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        fadeOutSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.showGuide,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f)
        ) {
            InstrutiveGuideOverlay(
                onDismiss = { viewModel.setGuideVisible(false) }
            )
        }
    }

    if (showSheet) {
        QuickAddGlassSheet(
            editingReminder = editingReminder,
            onDismiss = { showSheet = false },
            onSave = { id, title, category, dueMillis, recurrence, amount, currency, autoPay, leadMins, milestoneYear, notes ->
                viewModel.saveReminder(
                    editingId = id,
                    title = title,
                    category = category,
                    dueDateMillis = dueMillis,
                    recurrence = recurrence,
                    amount = amount,
                    currencySymbol = currency,
                    isAutoPay = autoPay,
                    leadMinutes = leadMins,
                    milestoneYear = milestoneYear,
                    notes = notes
                )
            }
        )
    }
}

@Composable
private fun HeaderIconOrb(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color(0x18FFFFFF))
            .border(1.dp, Color(0x2EFFFFFF), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = LuminaColors.TextPrimary,
            modifier = Modifier.size(20.dp)
        )
    }
}
