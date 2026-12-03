package com.example.mycycle.data

/** Сколько приложение может побыть свёрнутым, прежде чем снова попросит вход. */
const val LOCK_GRACE_MS = 60_000L

/**
 * Нужно ли заблокировать приложение при показе на экран.
 * [backgroundSince] — когда приложение свернули; null — холодный запуск (или ещё не сворачивали).
 */
fun shouldLock(enabled: Boolean, backgroundSince: Long?, now: Long, graceMs: Long = LOCK_GRACE_MS): Boolean = when {
    !enabled -> false
    backgroundSince == null -> true
    else -> now - backgroundSince >= graceMs
}
