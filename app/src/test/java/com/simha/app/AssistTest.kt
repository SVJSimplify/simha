package com.simha.app

import com.simha.app.agenda.AgendaItem
import com.simha.app.agenda.Rule
import com.simha.app.care.Appointments
import com.simha.app.care.Briefing
import com.simha.app.care.Repeat
import com.simha.app.care.Routines
import com.simha.app.care.TaskStore
import com.simha.app.care.Tasks
import com.simha.app.care.Triggers
import com.simha.app.data.DoseLog
import com.simha.app.data.Medicine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

private class Mem : TaskStore {
    val rows = LinkedHashMap<String, AgendaItem>()
    override suspend fun active() = rows.values.filter { it.active }.sortedBy { it.nextAt }
    override suspend fun get(id: String) = rows[id]
    override suspend fun put(a: AgendaItem) { rows[a.id] = a }
}

class AssistTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = ZonedDateTime.of(2026, 12, 1, 7, 0, 0, 0, zone)
    private fun ms(d: Int, h: Int, m: Int = 0) = ZonedDateTime.of(2026, 12, d, h, m, 0, 0, zone).toInstant().toEpochMilli()
    private val met = Medicine("m1", "Metformin", "500 mg", listOf("08:00", "20:00"))
    private val bp = Medicine("m2", "Amlodipine", "5 mg", listOf("09:00"))

    @Test
    fun triggerRules() {
        assertEquals("event:med:metformin:30", Triggers.rule("taking Metformin", 30, listOf("Metformin", "Amlodipine")))
        assertEquals("event:med:amlodipine:0", Triggers.rule("my BP tablet amlodipine", 0, listOf("Metformin", "Amlodipine")))
        assertEquals("event:meal:lunch:15", Triggers.rule("lunch", 15, emptyList()))
        assertEquals("event:meal:breakfast:0", Triggers.rule("breakfast", 0, emptyList()))
        assertEquals("event:meal:any:10", Triggers.rule("a meal", 10, emptyList()))
        assertNull(Triggers.rule("the cricket match", 0, listOf("Metformin")))
        assertEquals("event:meal:lunch:720", Triggers.rule("lunch", 9999, emptyList()))
        val p = Triggers.parse("event:med:metformin:30")!!
        assertEquals("med", p.type)
        assertEquals("metformin", p.key)
        assertEquals(30, p.minutes)
        assertTrue(Triggers.matches("event:med:metformin:30", "med", "Metformin"))
        assertTrue(Triggers.matches("event:meal:any:0", "meal", "dinner"))
        assertTrue(!Triggers.matches("event:meal:lunch:0", "meal", "dinner"))
        assertEquals("lunch", Triggers.mealOf("dal rice for lunch", 13))
        assertNull(Triggers.mealOf("breakfast idli", 20))
        assertEquals("dinner", Triggers.mealOf("breakfast idli, lunch rice, dinner roti", 20))
        assertEquals("breakfast", Triggers.mealOf("had idli", 8))
        assertTrue(!Triggers.matches("event:meal:breakfast:0", "meal", "any"))
        assertEquals("event:meal:lunch:0", Triggers.rule("दोपहर का खाना", 0, emptyList()))
        assertEquals("after taking metformin (+30 min)", Repeat.spoken("event:med:metformin:30", ""))
    }

    @Test
    fun triggerFiresAReminderEachTime() = runBlocking {
        val s = Mem()
        s.put(AgendaItem("t1", "reminder", "check sugar", "00:00", "event:med:metformin:30", "", Triggers.FAR, true, 0))
        s.put(AgendaItem("t2", "reminder", "walk", "00:00", "event:meal:lunch:15", "", Triggers.FAR, true, 0))
        val a = Triggers.fire(s, "med", "Metformin", ms(1, 8))
        assertEquals(1, a.size)
        assertEquals("check sugar", a[0].what)
        assertEquals(ms(1, 8, 30), a[0].nextAt)
        assertEquals(0, Triggers.fire(s, "meal", "dinner", ms(1, 20)).size)
        assertEquals(ms(1, 13, 15), Triggers.fire(s, "meal", "lunch", ms(1, 13))[0].nextAt)
        assertTrue(s.rows.getValue("t1").active)
        val t = Tasks(s, { zone }, { ms(1, 7) })
        assertTrue(t.line(s.rows.getValue("t1")).contains("after taking metformin"))
        assertEquals("check sugar", t.update(s.rows.getValue("t1"), null, "00:00", null)!!.what)
    }

    @Test
    fun routineDrift() {
        val logs = (1..5).map { d ->
            val at = ZonedDateTime.of(2026, 11, 25 + d, 8, 0, 0, 0, zone).toInstant().toEpochMilli()
            DoseLog("m1@$at", "m1", at, "taken", at + 70 * 60_000L)
        } + (1..5).map { d ->
            val at = ZonedDateTime.of(2026, 11, 25 + d, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
            DoseLog("m2@$at", "m2", at, "taken", at + 10 * 60_000L)
        }
        val d = Routines.drift(listOf(met, bp), logs, zone)
        assertEquals(1, d.size)
        assertEquals("Metformin", d[0].medicine)
        assertEquals("08:00", d[0].time)
        assertEquals(70, d[0].lateMinutes)
        assertTrue(Routines.drift(listOf(met), logs.take(3), zone).isEmpty())
    }

    @Test
    fun briefings() {
        val appt = Appointments.item("eye check-up at Apollo", LocalDate.of(2026, 12, 1), LocalTime.of(11, 0), 60, zone, now.toInstant().toEpochMilli())!!
        assertEquals(ms(1, 10), appt.nextAt)
        assertEquals("appointment", appt.kind)
        val rem = AgendaItem("r", "reminder", "call Ravi", "18:00", Rule.ONCE, "2026-12-01", ms(1, 18), true, 0)
        val trig = AgendaItem("t", "reminder", "check sugar", "00:00", "event:med:metformin:30", "", Triggers.FAR, true, 0)
        val m = Briefing.morning(listOf(appt, rem, trig), listOf(met), now)!!
        assertTrue(m.contains("eye check-up at Apollo at 11:00"))
        assertTrue(m.contains("call Ravi at 18:00"))
        assertTrue(m.contains("Metformin at 08:00"))
        assertTrue(!m.contains("check sugar"))
        assertNull(Briefing.morning(emptyList(), emptyList(), now))
        val eve = ZonedDateTime.of(2026, 12, 1, 21, 0, 0, 0, zone)
        val tomorrow = Appointments.item("blood test", LocalDate.of(2026, 12, 2), LocalTime.of(9, 0), 120, zone, eve.toInstant().toEpochMilli())!!
        val e = Briefing.evening(listOf(tomorrow), listOf(met), listOf(DoseLog("x", "m1", ms(1, 8), "taken", ms(1, 8))), eve)!!
        assertTrue(e.contains("Metformin at 20:00"))
        assertTrue(!e.contains("Metformin at 08:00"))
        assertTrue(e.contains("blood test at 09:00"))
        assertNull(Appointments.item("old", LocalDate.of(2026, 11, 30), LocalTime.of(9, 0), 60, zone, now.toInstant().toEpochMilli()))
        assertNotNull(Appointments.item("soon", LocalDate.of(2026, 12, 1), LocalTime.of(7, 30), 60, zone, now.toInstant().toEpochMilli()))
    }
}
