package com.lumina.remind.data

enum class ReminderCategory(
    val displayName: String,
    val shortLabel: String,
    val actionVerb: String,
    val helperHint: String
) {
    BILL(
        displayName = "Recurring Bill",
        shortLabel = "Bill",
        actionVerb = "Mark Paid",
        helperHint = "Auto-advances to next billing cycle when paid"
    ),
    BIRTHDAY(
        displayName = "Birthday",
        shortLabel = "Birthday",
        actionVerb = "Wished",
        helperHint = "Repeats every year with age milestone"
    ),
    ANNIVERSARY(
        displayName = "Anniversary",
        shortLabel = "Anniversary",
        actionVerb = "Celebrated",
        helperHint = "Repeats yearly with milestone year count"
    ),
    TASK(
        displayName = "One-Time Task",
        shortLabel = "Task",
        actionVerb = "Done",
        helperHint = "Quick one-off reminder with effortless check-off"
    ),
    FUTURE_ACTIVITY(
        displayName = "Future Activity",
        shortLabel = "Future",
        actionVerb = "Complete",
        helperHint = "Plan ahead with countdown & early-bird alerts"
    )
}
