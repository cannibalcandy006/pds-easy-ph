package ph.pdseasy

import org.junit.Assert.*
import org.junit.Test
import ph.pdseasy.model.*

class ValidationTest {
    @Test fun dates() {
        assertNotNull(Validation.date("29/02/2024"))
        assertNull(Validation.date("29/02/2023"))
        assertNull(Validation.date("31/04/2020"))
        assertNull(Validation.date("2020-01-01"))
        assertEquals("05/11/1990", Validation.formatDate("05111990"))
        assertEquals("N/A", Validation.formatDate("N/A"))
    }

    @Test fun unansweredAndNotApplicableNeverWarn() {
        Kind.entries.forEach {
            assertNull(Validation.problem(it, null))
            assertNull(Validation.problem(it, NOT_APPLICABLE))
        }
    }

    @Test fun kinds() {
        assertNull(Validation.problem(Kind.DATE_OR_PRESENT, "Present"))
        assertNotNull(Validation.problem(Kind.DATE, "Present"))
        assertNull(Validation.problem(Kind.SALARY_GRADE, "24-2"))
        assertNotNull(Validation.problem(Kind.SALARY_GRADE, "24"))
        assertNotNull(Validation.problem(Kind.NUMBER, "abc"))
        assertNotNull(Validation.problem(Kind.EMAIL, "a@b"))
    }

    @Test fun educationCapacityCountsExtraRowsPerLevel() {
        val full = Level.entries.map { Education(it) } + List(37) { Education(Level.COLLEGE) }
        assertEquals(42, full.size)
        assertFalse(Capacity.canAddEducation(full, Level.COLLEGE))
        assertTrue(Capacity.canAddEducation(full.filter { it.level != Level.ELEMENTARY }, Level.ELEMENTARY))
    }
}
