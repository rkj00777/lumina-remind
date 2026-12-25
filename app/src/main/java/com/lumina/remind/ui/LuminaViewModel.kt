package com.lumina.remind.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.remind.LuminaApplication
import com.lumina.remind.data.CompletionOutcome
import com.lumina.remind.data.RecurrenceCalculator
import com.lumina.remind.data.RecurrenceType
import com.lumina.remind.data.ReminderCategory
import com.lumina.remind.data.ReminderEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HorizonFilter(val label: String) {
    ALL("Horizon"),
    SOON("Next 7d"),
    BILLS("Bills"),
    CELEBRATIONS("Moments"),
    TASKS("Tasks"),
    COMPLETED("Done")
}

data class LuminaUiState(
    val reminders: List<ReminderEntity> = emptyList(),
    val activeFilter: HorizonFilter = HorizonFilter.ALL,
    val searchQuery: String = "",
    val nextBill: ReminderEntity? = null,
    val activeBillsCount: Int = 0,
    val nextCelebration: ReminderEntity? = null,
    val dueTodayCount: Int = 0,
    val showGuide: Boolean = false
)

sealed class UiEvent {
    data class ShowUndoMessage(
        val message: String,
        val previousState: ReminderEntity
    ) : UiEvent()
}

class LuminaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as LuminaApplication).repository

    private val activeFilter = MutableStateFlow(HorizonFilter.ALL)
    private val searchQuery = MutableStateFlow("")
    private val showGuide = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialSamplesIfEmpty()
        }
    }

    val uiState: StateFlow<LuminaUiState> = combine(
        repository.observeAll(),
        activeFilter,
        searchQuery,
        showGuide
    ) { allReminders, filter, query, guide ->
        val now = System.currentTimeMillis()
        val active = allReminders.filter { !it.isCompleted }

        val billsSoon = active.filter {
            it.category == ReminderCategory.BILL &&
                RecurrenceCalculator.daysUntil(it.dueDateMillis, now) <= 30
        }
        val nextBill = active
            .filter { it.category == ReminderCategory.BILL }
            .minByOrNull { it.dueDateMillis }

        val nextMoment = active
            .filter { it.category == ReminderCategory.BIRTHDAY || it.category == ReminderCategory.ANNIVERSARY }
            .minByOrNull { it.dueDateMillis }

        val dueToday = active.count { RecurrenceCalculator.daysUntil(it.dueDateMillis, now) <= 0 }

        val filtered = allReminders
            .filter { item ->
                when (filter) {
                    HorizonFilter.ALL -> !item.isCompleted
                    HorizonFilter.SOON -> !item.isCompleted && RecurrenceCalculator.daysUntil(item.dueDateMillis, now) <= 7
                    HorizonFilter.BILLS -> !item.isCompleted && item.category == ReminderCategory.BILL
                    HorizonFilter.CELEBRATIONS -> !item.isCompleted && (
                        item.category == ReminderCategory.BIRTHDAY ||
                            item.category == ReminderCategory.ANNIVERSARY
                        )
                    HorizonFilter.TASKS -> !item.isCompleted && (
                        item.category == ReminderCategory.TASK ||
                            item.category == ReminderCategory.FUTURE_ACTIVITY
                        )
                    HorizonFilter.COMPLETED -> item.isCompleted
                }
            }
            .filter { item ->
                if (query.isBlank()) true
                else item.title.contains(query, ignoreCase = true) ||
                    item.notes.contains(query, ignoreCase = true) ||
                    item.category.displayName.contains(query, ignoreCase = true)
            }

        LuminaUiState(
            reminders = filtered,
            activeFilter = filter,
            searchQuery = query,
            nextBill = nextBill,
            activeBillsCount = billsSoon.size,
            nextCelebration = nextMoment,
            dueTodayCount = dueToday,
            showGuide = guide
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LuminaUiState()
    )

    fun setFilter(filter: HorizonFilter) {
        activeFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setGuideVisible(visible: Boolean) {
        showGuide.value = visible
    }

    fun saveReminder(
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
    ) {
        viewModelScope.launch {
            val entity = ReminderEntity(
                id = editingId ?: 0L,
                title = title.trim(),
                category = category,
                dueDateMillis = dueDateMillis,
                recurrence = recurrence,
                amount = if (category == ReminderCategory.BILL) amount else null,
                currencySymbol = currencySymbol,
                isAutoPay = if (category == ReminderCategory.BILL) isAutoPay else false,
                leadMinutes = leadMinutes,
                milestoneYear = milestoneYear,
                notes = notes.trim(),
                isCompleted = false
            )
            repository.upsert(entity)
        }
    }

    fun completeOrAdvance(reminder: ReminderEntity) {
        viewModelScope.launch {
            when (val outcome = repository.completeOrAdvance(reminder)) {
                is CompletionOutcome.CompletedOneTime -> {
                    _events.emit(
                        UiEvent.ShowUndoMessage(
                            message = "\"${reminder.title}\" completed",
                            previousState = outcome.previous
                        )
                    )
                }
                is CompletionOutcome.AdvancedRecurring -> {
                    val nextCountdown = RecurrenceCalculator.formatCountdown(outcome.updated.dueDateMillis)
                    _events.emit(
                        UiEvent.ShowUndoMessage(
                            message = "${reminder.title} → next cycle ($nextCountdown)",
                            previousState = outcome.previous
                        )
                    )
                }
            }
        }
    }

    fun restore(previous: ReminderEntity) {
        viewModelScope.launch {
            repository.restore(previous)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            repository.delete(reminder)
        }
    }
}
