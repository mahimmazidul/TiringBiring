package com.mahimmazidul.tiringbiring.core.domain.routine

import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The routines this was written against, and the traps each one set.
 *
 * These are the fixtures that matter more than the code: a parser is only as good as the shapes
 * somebody thought to write down, and every case here came from a real line that broke a draft.
 */
class ExamRoutineParserTest {

    private val parser = ExamRoutineParser()
    private val january2027 = LocalDate.of(2027, Month.JANUARY, 1)

    @Test
    fun `reads a numbered English routine`() {
        val rows = parser.parse(SCHOOL_ROUTINE, today = january2027)

        assertEquals(6, rows.size)
        assertEquals(
            listOf(
                "Physics 1st Paper",
                "Mathematics 1st Paper",
                "Chemistry 1st Paper",
                "Higher Math 2nd Paper",
                "English 1st Paper",
                "ICT",
            ),
            rows.map { it.subject },
        )
        assertEquals(LocalDate.of(2027, 1, 12), rows[0].day)
        assertEquals(LocalTime.of(10, 0), rows[0].time)
    }

    @Test
    fun `headers, page numbers and breaks are not rows`() {
        val rows = parser.parse(SCHOOL_ROUTINE, today = january2027)
        val raw = rows.map { it.raw }
        assertTrue(raw.none { it.contains("Education Board") })
        assertTrue(raw.none { it.contains("Page 1 of 2") })
        assertTrue(raw.none { it.contains("break") })
        assertTrue(raw.none { it.startsWith("Date") })
    }

    @Test
    fun `reads every date shape a routine uses`() {
        val rows = parser.parse(
            """
            12/01/2027 Physics
            20-01-2027 Chemistry
            12.1.27 Botany
            18 Jan 2027 Zoology
            22 January 2027 English
            January 24, 2027 ICT
            """.trimIndent(),
            today = january2027,
        )

        assertEquals(
            listOf(12, 12, 18, 20, 22, 24),
            rows.map { it.day.dayOfMonth },
        )
        assertTrue(rows.all { it.day.month == Month.JANUARY && it.day.year == 2027 })
    }

    @Test
    fun `reads a Bengali routine, and keeps Bengali numerals in the subject`() {
        val rows = parser.parse(BENGALI_ROUTINE, today = january2027)

        assertEquals(3, rows.size)
        assertEquals("পদার্থবিজ্ঞান ১ম পত্র", rows[0].subject)
        assertEquals(LocalDate.of(2027, 1, 12), rows[0].day)
        assertEquals(LocalTime.of(10, 0), rows[0].time)
        assertEquals("রসায়ন ১ম পত্র", rows[2].subject)
        assertEquals(LocalTime.of(14, 0), rows[2].time)
    }

    @Test
    fun `a bare early hour is the afternoon`() {
        val rows = parser.parse(
            """
            12/01/2027 Physics 10:00
            13/01/2027 Chemistry 2:00
            """.trimIndent(),
            today = january2027,
        )

        assertEquals(LocalTime.of(10, 0), rows[0].time)
        assertEquals(LocalTime.of(14, 0), rows[1].time)
    }

    @Test
    fun `am and pm are honoured when written`() {
        val rows = parser.parse(
            """
            12/01/2027 Physics 10:00 AM
            13/01/2027 Chemistry 02:00 PM
            14/01/2027 Botany 9:30 a.m.
            """.trimIndent(),
            today = january2027,
        )

        assertEquals(listOf(LocalTime.of(10, 0), LocalTime.of(14, 0), LocalTime.of(9, 30)), rows.map { it.time })
    }

    @Test
    fun `rows come back in the order they happen`() {
        val rows = parser.parse(
            """
            20/01/2027 Chemistry 10:00
            12/01/2027 Physics 2:00
            12/01/2027 Botany 10:00
            """.trimIndent(),
            today = january2027,
        )

        assertEquals(listOf("Botany", "Physics", "Chemistry"), rows.map { it.subject })
    }

    @Test
    fun `a routine with no year is read as the coming year in December`() {
        val rows = parser.parse("12 Jan Physics", today = LocalDate.of(2026, Month.DECEMBER, 20))
        assertEquals(LocalDate.of(2027, 1, 12), rows.single().day)
    }

    @Test
    fun `a line without a date is not a row, even if it looks like one`() {
        val rows = parser.parse(
            """
            Total marks: 100
            Time: 3 hours
            Instructions: write your roll number
            """.trimIndent(),
            today = january2027,
        )

        assertTrue(rows.isEmpty())
    }

    @Test
    fun `text with nothing in it yields nothing`() {
        assertTrue(parser.parse("").isEmpty())
        assertTrue(parser.parse("   \n\n  ").isEmpty())
    }

    private companion object {
        val SCHOOL_ROUTINE = """
            Dhaka Education Board — HSC Examination 2027
            Exam Centre: 1234, Narayanganj  Page 1 of 2
            Date        Day       Subject                       Time
            12/01/2027  Tuesday   Physics 1st Paper             10:00 AM
            14/01/2027  Thursday  Mathematics 1st Paper         10:00 AM
            18 Jan 2027 Monday    Chemistry 1st Paper            2:00 PM
            20-01-2027  Wednesday Higher Math 2nd Paper         10:30 AM
            22 January 2027 Friday  English 1st Paper           2:00 PM
            — break —
            24/01/2027  Sunday    ICT                             10:00 AM
        """.trimIndent()

        val BENGALI_ROUTINE = """
            ঢাকা শিক্ষা বোর্ড — এইচএসসি পরীক্ষা ২০২৭
            তারিখ         বার          বিষয়                    সময়
            ১২/০১/২০২৭   মঙ্গলবার     পদার্থবিজ্ঞান ১ম পত্র    সকাল ১০টা
            ১৪/০১/২০২৭   বৃহস্পতিবার   উচ্চতর গণিত ১ম পত্র      সকাল ১০টা
            ১৮ জানুয়ারি ২০২৭ সোমবার   রসায়ন ১ম পত্র          দুপুর ২টা
        """.trimIndent()
    }
}
