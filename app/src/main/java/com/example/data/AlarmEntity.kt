package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val label: String,
    val isEnabled: Boolean,
    val repeatDaysMask: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val formattedTime12h: String
        get() {
            val h12 = when (val mod = hour % 12) {
                0 -> 12
                else -> mod
            }
            return String.format(Locale.US, "%02d:%02d", h12, minute)
        }

    val amPmLabel: String
        get() = if (hour < 12) "AM" else "PM"

    val repeatSummary: String
        get() = when (repeatDaysMask) {
            0 -> "One-time"
            ALL_DAYS_MASK -> "Every day"
            WEEKDAYS_MASK -> "Weekdays"
            WEEKENDS_MASK -> "Weekends"
            else -> DAY_LABELS.filterIndexed { index, _ ->
                (repeatDaysMask and (1 shl index)) != 0
            }.joinToString(", ")
        }

    companion object {
        const val MONDAY_BIT = 1 shl 0
        const val TUESDAY_BIT = 1 shl 1
        const val WEDNESDAY_BIT = 1 shl 2
        const val THURSDAY_BIT = 1 shl 3
        const val FRIDAY_BIT = 1 shl 4
        const val SATURDAY_BIT = 1 shl 5
        const val SUNDAY_BIT = 1 shl 6

        const val WEEKDAYS_MASK = MONDAY_BIT or TUESDAY_BIT or WEDNESDAY_BIT or THURSDAY_BIT or FRIDAY_BIT
        const val WEEKENDS_MASK = SATURDAY_BIT or SUNDAY_BIT
        const val ALL_DAYS_MASK = WEEKDAYS_MASK or WEEKENDS_MASK

        val DAY_LABELS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val DAY_SHORT_LETTERS = listOf("M", "T", "W", "T", "F", "S", "S")
    }
}
