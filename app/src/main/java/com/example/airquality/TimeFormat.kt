package com.example.airquality

import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatLastUpdated(updatedAt: Long, now: Long = System.currentTimeMillis()): String {
    if (now - updatedAt < DateUtils.MINUTE_IN_MILLIS) return "just now"

    val clock = SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(updatedAt))
    val relative = DateUtils.getRelativeTimeSpanString(
        updatedAt, now, DateUtils.MINUTE_IN_MILLIS
    )
    return "$clock ($relative)"
}