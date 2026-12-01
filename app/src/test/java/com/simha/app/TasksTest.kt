package com.simha.app

import com.simha.app.agenda.AgendaItem
import com.simha.app.agenda.AgendaStore
import com.simha.app.agenda.Rule
import com.simha.app.care.FormStack
import com.simha.app.care.Pick
import com.simha.app.care.Repeat
import com.simha.app.care.TaskResolver
import com.simha.app.care.TaskStore
import com.simha.app.care.TaskType
import com.simha.app.care.Tasks
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

private class MemStore : TaskStore {
    val rows = LinkedHashMap<String, AgendaItem>()
    override suspend fun active() = rows.values.filter { it.active }.sortedBy { it.nextAt }
    override suspend fun get(id: String) = rows[id]
    override suspend fun put(a: AgendaItem) { rows[a.id] = a }
}

class TasksTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = ZonedDateTime.of(2026, 12, 1, 10, 0, 0, 0, zone)
    private fun ms(d: Int, h: Int, m: Int = 0) = ZonedDateTime.of(2026, 12, d, h, m, 0, 0, zone).toInstant().toEpochMilli()
    private fun item(id: String, what: String, time: String, kind: String = "reminder") =
        AgendaItem(id, kind, what, time, Rule.ONCE, "2026-12-01", 0L, true, 0L)

    private val a = item("aaaa1111-0000-0000-0000-000000000001", "take sugar tablet", "17:00")
    private val b = item("bbbb2222-0000-0000-0000-000000000002", "call Ravi", "09:00")
    private val c = item("cccc3333-0000-0000-0000-000000000003", "drink water", "17:00")
    private val d = item("dddd4444-0000-0000-0000-000000000004", "दवा लेना", "20:00")
    private val all = listOf(a, b, c, d)
    private val t10 = LocalTime.of(10, 0)

    private fun one(p: Pick): AgendaItem = (p as Pick.One).item

    @Test
    fun pronounUsesLastTouched() {
        assertEquals(b, one(TaskResolver.resolve("it", all, listOf(b.id), t10)))
        assertEquals(b, one(TaskResolver.resolve("that reminder", all, listOf(b.id), t10)))
        assertEquals(d, one(TaskResolver.resolve("అది", all, listOf(d.id), t10)))
        assertTrue(TaskResolver.resolve("it", all, emptyList(), t10) is Pick.Many)
        assertEquals(a, one(TaskResolver.resolve("it", listOf(a), emptyList(), t10)))
    }

    @Test
    fun timeAndWordsNarrow() {
        val five = TaskResolver.resolve("the 5 pm one", all, emptyList(), t10)
        assertEquals(setOf(a, c), (five as Pick.Many).items.toSet())
        assertEquals(setOf(a, c), (TaskResolver.resolve("5", all, emptyList(), t10) as Pick.Many).items.toSet())
        assertEquals(a, one(TaskResolver.resolve("sugar tablet", all, emptyList(), t10)))
        assertEquals(a, one(TaskResolver.resolve("the 5 pm sugar one", all, emptyList(), t10)))
        assertEquals(c, one(TaskResolver.resolve("water reminder", all, emptyList(), t10)))
        assertEquals(b, one(TaskResolver.resolve("9", all, emptyList(), t10)))
        assertEquals(d, one(TaskResolver.resolve("दवा वाला", all, emptyList(), t10)))
        assertEquals(a, one(TaskResolver.resolve("tablets", all, emptyList(), t10)))
    }

    @Test
    fun refAndMisses() {
        assertEquals("aaaa11", TaskResolver.ref(a.id))
        assertEquals(a, one(TaskResolver.resolve("aaaa11", all, emptyList(), t10)))
        assertEquals(b, one(TaskResolver.resolve(b.id, all, emptyList(), t10)))
        assertEquals(Pick.None, TaskResolver.resolve("dentist", all, emptyList(), t10))
        assertEquals(Pick.None, TaskResolver.resolve("the 3 am one", all, emptyList(), t10))
        assertEquals(Pick.None, TaskResolver.resolve("it", emptyList(), listOf(a.id), t10))
        assertEquals(Pick.None, TaskResolver.resolve("3fa8c1", all, emptyList(), t10))
        assertEquals(a, one(TaskResolver.resolve("ref aaaa11", all, emptyList(), t10)))
        assertEquals(a, one(TaskResolver.resolve("ref: aaaa11", all, emptyList(), t10)))
        assertEquals(setOf(a, c), (TaskResolver.resolve("17:00", all, emptyList(), t10) as Pick.Many).items.toSet())
        val lunch = item("ffff6666-0000-0000-0000-000000000006", "eat lunch", "13:00")
        assertFalse(TaskResolver.resolve("the morning one", all + lunch, emptyList(), t10) == Pick.One(lunch))
        val refill = item("abcd7777-0000-0000-0000-000000000007", "refill tablets", "11:00")
        assertEquals(refill, one(TaskResolver.resolve("refill", all + refill, emptyList(), t10)))
        assertEquals(b, one(TaskResolver.resolve("the one I just set", all, listOf(b.id), t10)))
        assertEquals(b, one(TaskResolver.resolve("cancel it, please", all, listOf(b.id), t10)))
        val walk = item("eeee5555-0000-0000-0000-000000000005", "go for a walk", "18:00")
        val mixed = TaskResolver.resolve("the 5 pm walk reminder", all + walk, emptyList(), t10)
        assertTrue((mixed as Pick.Many).items.containsAll(listOf(walk)))
    }

    @Test
    fun followUpsHiddenFromPeople() = runBlocking {
        val s = MemStore()
        val t = Tasks(s, { zone }, { now.toInstant().toEpochMilli() })
        t.createAt("followup", "How is your knee now?", ms(1, 13))
        t.create("reminder", "walk", "19:00")
        assertEquals(listOf("walk"), t.visible().map { it.what })
    }

    @Test
    fun repeatParse() {
        assertEquals(Rule.DAILY to "", Repeat.parse("every day", now))
        assertEquals(Rule.DAILY to "", Repeat.parse("రోజూ", now))
        assertEquals(Rule.WEEKDAYS to "", Repeat.parse("weekdays", now))
        assertEquals(Rule.hours(4) to "", Repeat.parse("every 4 hours", now))
        assertEquals(Rule.ONCE to "2026-12-02", Repeat.parse("tomorrow", now))
        assertEquals(Rule.ONCE to "", Repeat.parse("once", now))
        assertTrue(Repeat.parse("every Monday", now)!!.first.startsWith("days:"))
        assertNull(Repeat.parse("17:00", now))
        assertNull(Repeat.parse(null, now))
        assertNull(Repeat.parse("every other day", now))
        assertNull(Repeat.parse("once a week", now))
        assertNull(Repeat.parse("दिन में 2 बजे", now))
        assertEquals(Rule.WEEKDAYS to "", Repeat.parse("weekdays only", now))
        assertEquals(Rule.DAILY to "", Repeat.parse("once a day", now))
        assertEquals(Rule.DAILY to "", Repeat.parse("दिन में एक बार सुबह 8 बजे", now))
        assertEquals(Rule.DAILY to "", Repeat.parse("రోజుకు ఒక్కసారి", now))
        assertEquals(Rule.ONCE to "2026-12-02", Repeat.parse("once tomorrow 8 am", now))
        assertEquals(Rule.ONCE to "2026-12-01", Repeat.parse("today", now))
        assertEquals(LocalTime.MIDNIGHT, Repeat.timeRef("2026-12-02", now))
        assertEquals(t10, Repeat.timeRef("", now))
        assertEquals("every day", Repeat.spoken(Rule.DAILY, ""))
    }

    @Test
    fun createChangeCancelRoundTrip() = runBlocking {
        val s = MemStore()
        val t = Tasks(s, { zone }, { now.toInstant().toEpochMilli() })
        val r = t.create("reminder", "take sugar tablet", "17:00")!!
        assertEquals(ms(1, 17), r.nextAt)
        assertEquals("2026-12-01", r.date)
        assertEquals(listOf(r.id), t.recent)

        val later = t.update(r, null, "18:00", null)!!
        assertEquals(r.id, later.id)
        assertEquals(ms(1, 18), later.nextAt)
        assertEquals(1, s.active().size)

        val morning = t.update(later, null, "08:00", null)!!
        assertEquals(ms(2, 8), morning.nextAt)

        val daily = t.update(morning, "take BP tablet", null, Rule.DAILY to "")!!
        assertEquals(Rule.DAILY, daily.rule)
        assertEquals("take BP tablet", daily.what)
        assertEquals(ms(2, 8), daily.nextAt)

        val one = t.pick("it")
        assertEquals(daily.id, (one as Pick.One).item.id)

        t.cancel(daily)
        assertTrue(s.active().isEmpty())
        assertFalse(daily.id in t.recent)
        t.restore(daily)
        assertEquals(1, s.active().size)
    }

    @Test
    fun pastTimeGoesToTomorrowAndBadTimeFails() = runBlocking {
        val t = Tasks(MemStore(), { zone }, { now.toInstant().toEpochMilli() })
        assertEquals(ms(2, 9), t.create("reminder", "walk", "09:00")!!.nextAt)
        assertNull(t.create("reminder", "walk", "25:00"))
        assertEquals(ms(1, 19), t.create("reminder", "walk", "19:00", Rule.DAILY)!!.nextAt)
        assertEquals(ms(2, 7, 30), t.create("reminder", "walk", "07:30", Rule.ONCE, "2026-12-02")!!.nextAt)
    }

    @Test
    fun followUpsDeduplicate() = runBlocking {
        val s = MemStore()
        val t = Tasks(s, { zone }, { now.toInstant().toEpochMilli() })
        t.createAt("followup", "How is your knee now?", ms(1, 13))
        t.createAt("followup", "How is your knee now?", ms(1, 13, 10))
        t.createAt("followup", "Did you drink water?", ms(1, 13, 10))
        assertEquals(2, s.active().size)
        assertEquals(ms(1, 13, 10), s.active().first { it.what.startsWith("How") }.nextAt)
        assertTrue(t.line(s.active().first()).startsWith("ref "))
    }

    @Test
    fun alarmCodesNeverClash() {
        val ids = (1..900).map { "id-$it" } + listOf("Aa", "BB")
        val m = AgendaStore.assign(ids)
        assertEquals(ids.size, m.size)
        assertEquals(m.size, m.values.toSet().size)
        assertTrue(m.values.all { it in AgendaStore.BASE until AgendaStore.BASE + AgendaStore.SPAN })
        assertEquals(m, AgendaStore.assign(ids.reversed()))
        assertEquals(AgendaStore.SPAN, AgendaStore.assign((1..1200).map { "x$it" }).size)
    }

    @Test
    fun formsSurviveExportImport() {
        var clock = 1_000_000L
        val f = FormStack(clock = { clock })
        f.offer(TaskType.Reminder, mapOf("what" to "call \"Ravi\""))
        val json = f.export()
        val g = FormStack(clock = { clock })
        g.import(json)
        assertEquals(TaskType.Reminder to "time", g.pending())
        assertEquals("call \"Ravi\"", g.forms.first().slots["what"])
        clock += 21 * 60_000L
        val h = FormStack(clock = { clock })
        h.import(json)
        assertNull(h.pending())
        h.import("not json")
        assertTrue(h.forms.isEmpty())
        assertNotNull(f.export())
    }
}
