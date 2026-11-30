package com.simha.app

import com.simha.app.care.Refill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class RefillTimingTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val ws = LocalTime.of(8, 0)
    private val we = LocalTime.of(20, 0)

    private fun ms(h: Int, m: Int = 0, day: Int = 30): Long =
        (if (day > 30) LocalDateTime.of(2026, 12, day - 30, h, m) else LocalDateTime.of(2026, 11, day, h, m)).atZone(zone).toInstant().toEpochMilli()

    private fun local(ms: Long): LocalDateTime = java.time.Instant.ofEpochMilli(ms).atZone(zone).toLocalDateTime()

    @Test
    fun picksNextNormalMedicineTimePlusTen() {
        val times = listOf("08:00", "13:00", "21:00")
        assertEquals(ms(8, 10), Refill.reminderAt(ms(6), zone, times, ws, we))
        assertEquals(ms(13, 10), Refill.reminderAt(ms(9), zone, times, ws, we))
        assertEquals(ms(8, 10, 31), Refill.reminderAt(ms(14), zone, times, ws, we))
    }

    @Test
    fun skipsNightMedicineTimes() {
        val times = listOf("22:00", "02:00")
        assertEquals(ms(8, 0, 31), Refill.reminderAt(ms(23), zone, times, ws, we))
        assertEquals(ms(8, 0), Refill.reminderAt(ms(5), zone, times, ws, we))
    }

    @Test
    fun noMedicineTimesFallsBackToMorning() {
        assertEquals(ms(8, 0, 31), Refill.reminderAt(ms(10), zone, emptyList(), ws, we))
    }

    @Test
    fun neverAtNightAcrossTheDay() {
        val sets = listOf(listOf("08:00", "20:00"), listOf("06:30", "22:30"), listOf("19:55"), emptyList())
        for (times in sets) {
            var t = ms(0)
            val stop = ms(0, 0, 31) + 86_400_000L
            while (t < stop) {
                val at = Refill.reminderAt(t, zone, times, ws, we)
                val l = local(at).toLocalTime()
                assertTrue("night reminder $l for $times", !l.isBefore(ws) && !l.isAfter(we))
                assertTrue(at > t)
                t += 37 * 60_000L
            }
        }
    }

    @Test
    fun leavesRoomAfterDoseTime() {
        assertEquals(ms(8, 10), Refill.reminderAt(ms(7, 55), zone, listOf("08:00"), ws, we))
    }

    @Test
    fun askedTomorrowMorningMeansNextDayAfterStart() {
        assertEquals(ms(8, 30, 31), Refill.tomorrowMorning(ms(15), zone, ws))
        assertEquals(ms(8, 30, 31), Refill.tomorrowMorning(ms(1), zone, ws))
    }

    @Test
    fun windowRespectsQuietHours() {
        assertEquals(LocalTime.of(8, 0) to LocalTime.of(20, 0), Refill.window(null, null))
        assertEquals(LocalTime.of(6, 0) to LocalTime.of(21, 0), Refill.window(LocalTime.of(5, 0), LocalTime.of(23, 0)))
        assertEquals(LocalTime.of(10, 0) to LocalTime.of(21, 0), Refill.window(LocalTime.of(10, 0), LocalTime.of(9, 0)))
    }
}
