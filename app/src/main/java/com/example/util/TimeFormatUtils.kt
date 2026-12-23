package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class CityTimeSnapshot(
    val hour24: Int,
    val minute: Int,
    val second: Int,
    val formattedTime: String,
    val amPm: String,
    val dayRelation: String,
    val offsetLabel: String,
    val isDaytime: Boolean
)

object TimeFormatUtils {
    fun getCityTimeSnapshot(nowMillis: Long, zoneId: String): CityTimeSnapshot {
        val targetZone = TimeZone.getTimeZone(zoneId)
        val localZone = TimeZone.getDefault()

        val targetCal = Calendar.getInstance(targetZone).apply { timeInMillis = nowMillis }
        val localCal = Calendar.getInstance(localZone).apply { timeInMillis = nowMillis }

        val timeFmt = SimpleDateFormat("h:mm", Locale.US).apply { timeZone = targetZone }
        val amPmFmt = SimpleDateFormat("a", Locale.US).apply { timeZone = targetZone }

        val hour24 = targetCal.get(Calendar.HOUR_OF_DAY)
        val minute = targetCal.get(Calendar.MINUTE)
        val second = targetCal.get(Calendar.SECOND)

        // Compare calendar dates for Today / Tomorrow / Yesterday
        val targetDay = targetCal.get(Calendar.YEAR) * 1000 + targetCal.get(Calendar.DAY_OF_YEAR)
        val localDay = localCal.get(Calendar.YEAR) * 1000 + localCal.get(Calendar.DAY_OF_YEAR)
        val dayRelation = when {
            targetDay > localDay -> "Tomorrow"
            targetDay < localDay -> "Yesterday"
            else -> "Today"
        }

        // Offset difference from device timezone
        val diffMillis = targetZone.getOffset(nowMillis) - localZone.getOffset(nowMillis)
        val diffMinutesTotal = diffMillis / 60_000
        val sign = if (diffMinutesTotal >= 0) "+" else "-"
        val absMinutes = abs(diffMinutesTotal)
        val diffHours = absMinutes / 60
        val diffMins = absMinutes % 60
        val offsetLabel = when {
            diffMinutesTotal == 0 -> "Local time"
            diffMins == 0 -> "${sign}${diffHours}h"
            else -> "${sign}${diffHours}h ${diffMins}m"
        }

        return CityTimeSnapshot(
            hour24 = hour24,
            minute = minute,
            second = second,
            formattedTime = timeFmt.format(Date(nowMillis)),
            amPm = amPmFmt.format(Date(nowMillis)),
            dayRelation = dayRelation,
            offsetLabel = offsetLabel,
            isDaytime = hour24 in 6..17
        )
    }

    fun formatLocalFullDate(nowMillis: Long): String {
        val fmt = SimpleDateFormat("EEEE, MMM d", Locale.US)
        return fmt.format(Date(nowMillis))
    }

    fun formatStopwatch(elapsedMillis: Long): String {
        val clamped = elapsedMillis.coerceAtLeast(0L)
        val totalSeconds = clamped / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        val hundredths = (clamped % 1000L) / 10L
        return if (minutes >= 60L) {
            val hours = minutes / 60L
            val remMin = minutes % 60L
            String.format(Locale.US, "%d:%02d:%02d.%02d", hours, remMin, seconds, hundredths)
        } else {
            String.format(Locale.US, "%02d:%02d.%02d", minutes, seconds, hundredths)
        }
    }

    fun formatCountdown(totalSeconds: Int): String {
        val clamped = totalSeconds.coerceAtLeast(0)
        val hours = clamped / 3600
        val minutes = (clamped % 3600) / 60
        val seconds = clamped % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    fun formatNextAlarmEta(nowMillis: Long, hour: Int, minute: Int, repeatDaysMask: Int): String {
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        var bestDiffMillis: Long? = null

        for (dayOffset in 0..7) {
            val candidate = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (candidate.timeInMillis <= nowMillis) continue

            if (repeatDaysMask != 0) {
                val calDay = candidate.get(Calendar.DAY_OF_WEEK)
                val bitIndex = when (calDay) {
                    Calendar.MONDAY -> 0
                    Calendar.TUESDAY -> 1
                    Calendar.WEDNESDAY -> 2
                    Calendar.THURSDAY -> 3
                    Calendar.FRIDAY -> 4
                    Calendar.SATURDAY -> 5
                    Calendar.SUNDAY -> 6
                    else -> 0
                }
                if ((repeatDaysMask and (1 shl bitIndex)) == 0) continue
            }

            bestDiffMillis = candidate.timeInMillis - nowMillis
            break
        }

        val diff = bestDiffMillis ?: return ""
        val totalMinutes = (diff + 59_999L) / 60_000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val mins = totalMinutes % 60
        return buildString {
            append("In ")
            when {
                days > 0 -> {
                    append("${days}d")
                    if (hours > 0) append(" ${hours}h")
                }
                hours > 0 -> {
                    append("${hours}h")
                    if (mins > 0) append(" ${mins}m")
                }
                else -> append("${mins.coerceAtLeast(1)}m")
            }
        }
    }
}
