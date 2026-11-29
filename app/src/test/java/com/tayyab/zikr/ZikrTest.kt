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
    fun hashrAyat_matchTheBundledQuranText() {
        val joined = HashrAyat.V22 + HashrAyat.V23 + HashrAyat.V24
        val sha = MessageDigest.getInstance("SHA-256").digest(joined.toByteArray()).joinToString("") { "%02x".format(it) }
        assertEquals(HashrAyat.SHA256, sha)
        assertTrue(HashrAyat.ARABIC.startsWith(HashrAyat.V22))
        assertTrue(HashrAyat.ARABIC.contains(HashrAyat.V24))
    }

    @Test
    fun duha_textHasNineKaaf_andMatchesChecksum() {
        val sha = MessageDigest.getInstance("SHA-256").digest(Duha.VERSES.joinToString("").toByteArray()).joinToString("") { "%02x".format(it) }
        assertEquals(Duha.SHA256, sha)
        assertEquals(11, Duha.VERSES.size)
        assertEquals(9, Duha.VERSES.sumOf { v -> v.count { it == Duha.KAAF } })
        assertEquals(9, Duha.VERSES.flatMap { it.split(' ') }.count { it.contains(Duha.KAAF) })
    }

    @Test
    fun wazifa_positionAndRounds() {
        assertEquals(81, Wazifa.dailyTarget(1))
        assertEquals(162, Wazifa.dailyTarget(2))
        assertEquals(243, Wazifa.dailyTarget(3))
        assertEquals(1 to 0, Wazifa.position(0, 1))
        assertEquals(2 to 0, Wazifa.position(9, 1))
        assertEquals(9 to 8, Wazifa.position(80, 1))
        assertEquals(9 to 9, Wazifa.position(81, 1))
        assertEquals(2 to 1, Wazifa.position(19, 2))
        assertEquals(1, Wazifa.dayOf(100, 100))
        assertEquals(9, Wazifa.dayOf(100, 108))
        assertEquals(0, Wazifa.dayOf(100, 109))
        assertEquals(0, Wazifa.dayOf(0, 5))
    }

    private fun sha(list: List<String>) = MessageDigest.getInstance("SHA-256").digest(list.joinToString("").toByteArray()).joinToString("") { "%02x".format(it) }

    @Test
    fun surahs_matchChecksumsAndCounts() {
        assertEquals(Surahs.YASEEN_SHA256, sha(Surahs.YASEEN))
        assertEquals(Surahs.WAQIAH_SHA256, sha(Surahs.WAQIAH))
        assertEquals(Surahs.MUZZAMMIL_SHA256, sha(Surahs.MUZZAMMIL))
        assertEquals(83, Surahs.YASEEN.size)
        assertEquals(96, Surahs.WAQIAH.size)
        assertEquals(20, Surahs.MUZZAMMIL.size)
    }

    @Test
    fun yaseen_hasSevenMubeen_atTheListedVerses() {
        val bare = Regex("[\u064B-\u065F\u0670]")
        val found = Surahs.YASEEN.withIndex().filter { (_, v) -> bare.replace(v, "").contains("مبين") }.map { it.index + 1 }
        assertEquals(Surahs.MUBEEN_VERSES, found)
    }

    @Test
    fun duas_areNonEmptyArabic() {
        ZikrItem.entries.forEach { assertTrue(it.name, Azkar.arabic(it).isNotBlank()) }
    }

    @Test
    fun allDays_addsEveryZikr() {
        val st = ZikrState(counts = mapOf(ZikrItem.TANJEENA to Counts(days = mapOf(1L to 10)), ZikrItem.HASHR to Counts(days = mapOf(1L to 3, 2L to 1))))
        assertEquals(mapOf(1L to 13, 2L to 1), st.allDays)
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
