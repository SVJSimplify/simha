package com.simha.app

import com.simha.app.care.Refill
import com.simha.app.care.RefillItem
import com.simha.app.data.Medicine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RefillTest {
    @Test
    fun daysLeftFloorsAndNeverNegative() {
        assertEquals(15, Refill.daysLeft(30, 2))
        assertEquals(2, Refill.daysLeft(5, 2))
        assertEquals(0, Refill.daysLeft(1, 2))
        assertEquals(0, Refill.daysLeft(-3, 1))
        assertNull(Refill.daysLeft(null, 2))
        assertNull(Refill.daysLeft(5, 0))
    }

    @Test
    fun consumeAndAdjustNeverBelowZero() {
        assertEquals(8, Refill.consume(10, 2))
        assertEquals(0, Refill.consume(1, 2))
        assertEquals(0, Refill.consume(0, 1))
        assertEquals(25, Refill.adjust(30, -5))
        assertEquals(0, Refill.adjust(3, -9))
    }

    @Test
    fun leadIsClampedToOneToSeven() {
        assertEquals(2, Refill.lead(null))
        assertEquals(1, Refill.lead(0))
        assertEquals(7, Refill.lead(99))
        assertEquals(4, Refill.lead(4))
    }

    @Test
    fun pillsPerDoseReadsTabletCounts() {
        assertEquals(2, Refill.pillsPerDose("2 tablets"))
        assertEquals(2, Refill.pillsPerDose("two tablets"))
        assertEquals(3, Refill.pillsPerDose("3"))
        assertEquals(1, Refill.pillsPerDose("500 mg"))
        assertEquals(1, Refill.pillsPerDose("2 x 500mg"))
        assertEquals(1, Refill.pillsPerDose("1/2 tablet"))
        assertEquals(1, Refill.pillsPerDose(""))
        assertEquals(6, Refill.pillsPerDay("2 tablets", 3))
        assertEquals(5, Refill.daysLeft(30, Refill.pillsPerDay("2 tablets", 3)))
    }

    @Test
    fun lowUsesPerMedicineLead() {
        assertTrue(Refill.state(4, "1 tablet", 2, false, null).low)
        assertTrue(Refill.state(5, "1 tablet", 2, false, null).low)
        assertFalse(Refill.state(6, "1 tablet", 2, false, null).low)
        assertTrue(Refill.state(6, "1 tablet", 2, false, 3).low)
        assertFalse(Refill.state(6, "1 tablet", 2, false, 1).low)
        assertEquals(3, Refill.state(6, "1 tablet", 2, false, null).daysLeft)
    }

    @Test
    fun unknownStockIsOff() {
        val s = Refill.state(null, "1 tablet", 2, false, null)
        assertNull(s.daysLeft)
        assertFalse(s.low)
        assertFalse(s.finished)
    }

    @Test
    fun zeroStockIsFinished() {
        val s = Refill.state(0, "1 tablet", 2, false, null)
        assertTrue(s.finished)
        assertTrue(s.low)
        assertEquals(0, s.daysLeft)
    }

    @Test
    fun noScheduleMeansNoDaysLeft() {
        val s = Refill.state(10, "1 tablet", 0, false, null)
        assertNull(s.daysLeft)
        assertFalse(s.low)
    }

    @Test
    fun asNeededHasNoDaysLeftAndIsLowAtThree() {
        val a = Refill.state(3, "1 tablet", 0, true, null)
        assertNull(a.daysLeft)
        assertTrue(a.low)
        assertTrue(a.asNeeded)
        assertFalse(Refill.state(4, "1 tablet", 0, true, null).low)
        assertTrue(Refill.state(0, "1 tablet", 0, true, null).finished)
    }

    @Test
    fun stateOfMedicineUsesScheduleLength() {
        val m = Medicine("1", "Metformin", "1 tablet", listOf("08:00", "20:00"), 4, true)
        val s = Refill.stateOf(m)
        assertEquals(2, s.daysLeft)
        assertTrue(s.low)
        assertEquals(2, s.perDay)
        assertNull(Refill.stateOf(m.copy(asNeeded = true)).daysLeft)
        assertFalse(Refill.stateOf(m.copy(stock = null)).low)
    }

    private fun item(id: String, stock: Int?, stage: Int, asNeeded: Boolean = false): RefillItem =
        Refill.itemOf(Medicine(id, "M$id", "1 tablet", if (asNeeded) emptyList() else listOf("08:00", "20:00"), stock, true, null, asNeeded, stage))

    @Test
    fun noticesSendOnceEach() {
        val items = listOf(item("a", 4, 0), item("b", 4, 1), item("c", 0, 1), item("d", 0, 2), item("e", 50, 0), item("f", null, 0), item("g", 2, 0, true))
        assertEquals(listOf("a", "g"), Refill.soon(items).map { it.id })
        assertEquals(listOf("c"), Refill.finished(items).map { it.id })
    }

    @Test
    fun staleStageResetsWhenNotLowAnymore() {
        assertTrue(Refill.staleStage(item("a", 50, 1)))
        assertFalse(Refill.staleStage(item("a", 4, 1)))
        assertFalse(Refill.staleStage(item("a", 50, 0)))
    }

    @Test
    fun driftOnlyWhenCountMayBeOff() {
        val d = 86_400_000L
        val now = 100 * d
        assertTrue(Refill.driftDue(12, now - 20 * d, 0, now, true, false))
        assertTrue(Refill.driftDue(12, now - 20 * d, 0, now, false, true))
        assertFalse(Refill.driftDue(12, now - 20 * d, 0, now, false, false))
        assertFalse(Refill.driftDue(12, now - 5 * d, 0, now, true, false))
        assertFalse(Refill.driftDue(12, now - 20 * d, now - 3 * d, now, true, false))
        assertFalse(Refill.driftDue(0, now - 20 * d, 0, now, true, false))
        assertFalse(Refill.driftDue(null, now - 20 * d, 0, now, true, false))
    }
}
