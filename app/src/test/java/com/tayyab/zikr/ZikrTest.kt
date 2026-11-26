package com.tayyab.zikr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class ZikrTest {
    @Test
    fun duroodText_matchesTheVerifiedChecksum() {
        val sha = MessageDigest.getInstance("SHA-256").digest(Durood.ARABIC.toByteArray()).joinToString("") { "%02x".format(it) }
        assertEquals(Durood.ARABIC_SHA256, sha)
    }

    @Test
    fun countLog_roundTrips() {
        val days = mapOf(20000L to 33, 20001L to 100, 20002L to 0)
        assertEquals(mapOf(20000L to 33, 20001L to 100), CountLog.decode(CountLog.encode(days)))
        assertEquals(emptyMap<Long, Int>(), CountLog.decode(null))
        assertEquals(mapOf(5L to 2), CountLog.decode("x:1;5:2;bad"))
    }

    @Test
    fun streak_andWeek() {
        val days = mapOf(10L to 5, 9L to 1, 8L to 3, 6L to 1)
        assertEquals(3, CountLog.streak(days, 10))
        assertEquals(3, CountLog.streak(days, 11))
        assertEquals(0, CountLog.streak(days, 12))
        assertEquals(listOf(4L to 0, 5L to 0, 6L to 1, 7L to 0, 8L to 3, 9L to 1, 10L to 5), CountLog.lastDays(days, 10))
    }

    @Test
    fun milestones() {
        assertTrue(CountLog.isMilestone(32, 33, 33))
        assertTrue(CountLog.isMilestone(199, 200, 1000))
        assertFalse(CountLog.isMilestone(40, 41, 100))
        assertFalse(CountLog.isMilestone(41, 40, 33))
    }
}
