package com.felix.bestfelix.ui.feed

/** « 1:04 », « 12:07 ». Les vidéos du fil sont courtes : pas d'heures. */
fun formatDuration(durationMs: Long): String? {
    if (durationMs <= 0) return null
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
