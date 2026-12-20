package com.example.cholo___bangladesh_ghuri.data.ai

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TripAiTest {
    private fun s(time: String, minutes: Int, type: String = "sight", title: String = "Place") =
        AiStop(time, title, type, minutes)

    private fun plan(vararg stops: AiStop) = AiPlan(listOf(AiDay(1, stops.toList())))

    @Test fun validDayAcceptsOrderedStops() {
        assertTrue(TripAi.validDay(listOf(s("09:00", 60), s("11:00", 30))))
    }

    @Test fun validDayAcceptsBackToBackStops() {
        assertTrue(TripAi.validDay(listOf(s("09:00", 60), s("10:00", 30))))
    }

    @Test fun validDayAcceptsEmptyDay() {
        assertTrue(TripAi.validDay(emptyList()))
    }

    @Test fun validDayAcceptsAllFourTypes() {
        val stops = listOf(
            s("08:00", 30, "meal"),
            s("09:00", 60, "sight"),
            s("11:00", 30, "rest"),
            s("12:00", 20, "prayer"),
        )
        assertTrue(TripAi.validDay(stops))
    }

    @Test fun validDayRejectsOverlap() {
        assertFalse(TripAi.validDay(listOf(s("09:00", 90), s("10:00", 30))))
    }

    @Test fun validDayRejectsUnorderedTimes() {
        assertFalse(TripAi.validDay(listOf(s("11:00", 30), s("09:00", 30))))
    }

    @Test fun validDayRejectsUnknownType() {
        assertFalse(TripAi.validDay(listOf(s("09:00", 60, "shopping"))))
    }

    @Test fun validDayRejectsHourOutOfRange() {
        assertFalse(TripAi.validDay(listOf(s("25:00", 60))))
    }

    @Test fun validDayRejectsMinuteOutOfRange() {
        assertFalse(TripAi.validDay(listOf(s("09:75", 60))))
    }

    @Test fun validDayRejectsBadTimeFormat() {
        assertFalse(TripAi.validDay(listOf(s("9am", 60))))
    }

    @Test fun validDayRejectsZeroMinutes() {
        assertFalse(TripAi.validDay(listOf(s("09:00", 0))))
    }

    @Test fun applyRemoveDeletesStop() {
        val p = plan(s("09:00", 60), s("11:00", 60))
        val next = TripAi.apply(p, listOf(AiEdit("remove", 1, 0)))
        assertNotNull(next)
        assertEquals(1, next!!.days[0].stops.size)
        assertEquals("11:00", next.days[0].stops[0].time)
    }

    @Test fun applyRejectsBadIndex() {
        val p = plan(s("09:00", 60))
        assertNull(TripAi.apply(p, listOf(AiEdit("remove", 1, 5))))
    }

    @Test fun applyRejectsUnknownDay() {
        val p = plan(s("09:00", 60))
        assertNull(TripAi.apply(p, listOf(AiEdit("remove", 3, 0))))
    }

    @Test fun applyRejectsUnknownOperation() {
        val p = plan(s("09:00", 60))
        assertNull(TripAi.apply(p, listOf(AiEdit("swap", 1, 0))))
    }

    @Test fun applyAddKeepsTimeOrder() {
        val p = plan(s("11:00", 60))
        val next = TripAi.apply(p, listOf(AiEdit("add", 1, stop = s("09:00", 30))))
        assertNotNull(next)
        assertEquals("09:00", next!!.days[0].stops[0].time)
        assertEquals("11:00", next.days[0].stops[1].time)
    }

    @Test fun applyAddWithoutStopIsRejected() {
        val p = plan(s("09:00", 60))
        assertNull(TripAi.apply(p, listOf(AiEdit("add", 1))))
    }

    @Test fun applyAddThatOverlapsIsRejected() {
        val p = plan(s("09:00", 120))
        assertNull(TripAi.apply(p, listOf(AiEdit("add", 1, stop = s("10:00", 30)))))
    }

    @Test fun applyReplaceChangesTitle() {
        val p = plan(s("09:00", 60, title = "Old"))
        val next = TripAi.apply(p, listOf(AiEdit("replace", 1, 0, s("09:00", 60, title = "New"))))
        assertEquals("New", next!!.days[0].stops[0].title)
    }

    @Test fun applyReplaceWithoutStopIsRejected() {
        val p = plan(s("09:00", 60))
        assertNull(TripAi.apply(p, listOf(AiEdit("replace", 1, 0))))
    }

    @Test fun applyDoesNotChangeOriginalPlan() {
        val p = plan(s("09:00", 60), s("11:00", 60))
        TripAi.apply(p, listOf(AiEdit("remove", 1, 0)))
        assertEquals(2, p.days[0].stops.size)
    }

    @Test fun planJsonDecodesWithDefaultNote() {
        val raw = """{"days":[{"day":1,"stops":[{"time":"09:00","title":"Ratargul","type":"sight","minutes":60}]}]}"""
        val p = Json { ignoreUnknownKeys = true }.decodeFromString<AiPlan>(raw)
        assertEquals(1, p.days.size)
        assertEquals("Ratargul", p.days[0].stops[0].title)
        assertEquals("", p.days[0].stops[0].note)
    }

    @Test fun aiReplyJsonDecodesEdits() {
        val raw = """{"reply":"Done","edits":[{"op":"remove","day":1,"index":0}]}"""
        val r = Json { ignoreUnknownKeys = true }.decodeFromString<AiReply>(raw)
        assertEquals("Done", r.reply)
        assertEquals("remove", r.edits[0].op)
    }
}