package com.lumina.remind.data

enum class RecurrenceType(val label: String, val badgeText: String) {
    NONE("One-time", "Once"),
    WEEKLY("Weekly", "Weekly"),
    MONTHLY("Monthly", "Monthly"),
    QUARTERLY("Quarterly", "Every 3 mo"),
    YEARLY("Yearly", "Yearly")
}
