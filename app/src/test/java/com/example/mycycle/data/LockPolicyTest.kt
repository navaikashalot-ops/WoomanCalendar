package com.example.mycycle.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LockPolicyTest {
    @Test fun disabledNeverLocks() = assertFalse(shouldLock(false, null, 0))
    @Test fun coldStartLocks() = assertTrue(shouldLock(true, null, 1_000))
    @Test fun shortBackgroundKeepsOpen() = assertFalse(shouldLock(true, 10_000, 10_000 + 59_999))
    @Test fun minuteInBackgroundLocks() = assertTrue(shouldLock(true, 10_000, 10_000 + 60_000))
}
